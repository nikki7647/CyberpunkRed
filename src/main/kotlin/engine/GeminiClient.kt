package engine

import engine.tool.ToolRegistry
import world.GameState
import world.character.Stat
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import java.io.File
import java.util.concurrent.TimeUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

object GeminiClient {

    private val client =
            OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build()

    // Load API Key from .env file
    private val API_KEY: String by lazy {
        val envFile = File(".env")
        if (!envFile.exists()) {
            throw IllegalStateException(
                    ".env file not found. Please create it with GEMINI_API_KEY=your_key"
            )
        }
        envFile.readLines()
                .firstOrNull { it.startsWith("GEMINI_API_KEY=") }
                ?.substringAfter("=")
                ?.trim()
                ?: throw IllegalStateException("GEMINI_API_KEY not found in .env file")
    }

    private val API_URL: String
        get() = "https://generativelanguage.googleapis.com/v1beta/models/" +
                "gemini-flash-latest:generateContent?key=$API_KEY"

    private val mapper =
            jacksonObjectMapper()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

    private var bundledFileUri: Map<String, String>? = null
    private val fileLastModified = mutableMapOf<String, Long>()
    private val conversationHistory = mutableListOf<MutableMap<String, Any>>()
    
    var isDebugMode: Boolean = false

    private fun getMimeType(file: File): String {
        return when (file.extension.lowercase()) {
            "txt" -> "text/plain"
            "pdf" -> "application/pdf"
            "md" -> "text/markdown"
            "json" -> "application/json"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            else -> "application/octet-stream"
        }
    }

    fun checkAndUploadUpdates(rulesDir: File) {
        if (!rulesDir.exists() || !rulesDir.isDirectory) return

        var needsUpdate = false
        val currentFiles = rulesDir.listFiles()?.filter { it.isFile } ?: emptyList()

        // Check if file count changed or any file was modified
        if (currentFiles.size != fileLastModified.size) {
            needsUpdate = true
        } else {
            for (file in currentFiles) {
                if (fileLastModified[file.absolutePath] != file.lastModified()) {
                    needsUpdate = true
                    break
                }
            }
        }

        if (needsUpdate) {
            println("[System] Rule files were updated locally. Re-uploading...")
            uploadAllRules(rulesDir)
        }
    }

    private fun bundleRules(rulesDir: File): File {
        val tmpDir = File("tmp")
        if (!tmpDir.exists()) tmpDir.mkdirs()
        val bundleFile = File(tmpDir, "game_rules_bundle.txt")
        val bundleContent = StringBuilder()
        bundleContent.append("SYSTEM RULE BUNDLE - CORE INSTRUCTIONS\n")
        bundleContent.append("========================================\n\n")

        rulesDir.listFiles()?.filter { 
            it.extension == "txt" || it.extension == "md" 
        }?.sortedBy { it.name }?.forEach { file ->
            if (isDebugMode && file.name == "architect_authority_rules.txt") {
                // Skip this file in debug mode
                return@forEach
            }
            bundleContent.append("--- START RULE FILE: ${file.name} ---\n")
            bundleContent.append(file.readText())
            bundleContent.append("\n--- END RULE FILE: ${file.name} ---\n\n")
        }

        bundleFile.writeText(bundleContent.toString())
        return bundleFile
    }

    fun uploadAllRules(rulesDir: File) {
        if (!rulesDir.exists() || !rulesDir.isDirectory) return

        bundledFileUri = null
        fileLastModified.clear()

        val bundleFile = bundleRules(rulesDir)
        
        try {
            val mimeType = "text/plain"
            val fileSize = bundleFile.length()

            // Step 1: Start resumable upload
            val initBody = mapper.writeValueAsString(
                mapOf("file" to mapOf("displayName" to bundleFile.name))
            )
            val initRequest = Request.Builder()
                .url("https://generativelanguage.googleapis.com/upload/v1beta/files?key=$API_KEY")
                .header("X-Goog-Upload-Protocol", "resumable")
                .header("X-Goog-Upload-Command", "start")
                .header("X-Goog-Upload-Header-Content-Length", fileSize.toString())
                .header("X-Goog-Upload-Header-Content-Type", mimeType)
                .header("Content-Type", "application/json")
                .post(initBody.toRequestBody("application/json".toMediaType()))
                .build()

            val initResponse = client.newCall(initRequest).execute()
            if (!initResponse.isSuccessful) return

            val uploadUrl = initResponse.header("x-goog-upload-url") ?: return

            // Step 2: Upload file bytes
            val fileBody = bundleFile.asRequestBody(mimeType.toMediaType())
            val uploadRequest = Request.Builder()
                .url(uploadUrl)
                .header("Content-Length", fileSize.toString())
                .header("X-Goog-Upload-Offset", "0")
                .header("X-Goog-Upload-Command", "upload, finalize")
                .post(fileBody)
                .build()

            val uploadResponse = client.newCall(uploadRequest).execute()
            if (uploadResponse.isSuccessful) {
                val respBody = uploadResponse.body?.string() ?: ""
                val rootNode = mapper.readTree(respBody)
                val fileUri = rootNode.path("file").path("uri").asText()
                val resourceName = rootNode.path("file").path("name").asText()
                
                if (fileUri.isNotEmpty()) {
                    var state = rootNode.path("file").path("state").asText()
                    var attempts = 0
                    while (state == "PROCESSING" && attempts < 10) {
                        println("[System] Processing rules bundle (attempt ${attempts + 1})...")
                        Thread.sleep(2000)
                        val statusRequest = Request.Builder()
                            .url("https://generativelanguage.googleapis.com/v1beta/" +
                                    "$resourceName?key=$API_KEY")
                            .get()
                            .build()
                        client.newCall(statusRequest).execute().use { statusResponse ->
                            if (statusResponse.isSuccessful) {
                                state = mapper.readTree(statusResponse.body?.string() ?: "").path("state").asText()
                            }
                        }
                        attempts++
                    }

                    if (state == "ACTIVE") {
                        bundledFileUri = mapOf("fileUri" to fileUri, "mimeType" to mimeType)
                        // Track modification times for source files
                        rulesDir.listFiles()?.forEach { if (it.isFile) fileLastModified[it.absolutePath] = it.lastModified() }
                        println("Successfully uploaded and processed game rules bundle.")
                    }
                }
            }
        } catch (e: Exception) {
            println("Error uploading rules bundle: ${e.message}")
        } finally {
            if (bundleFile.exists()) {
                bundleFile.delete()
            }
        }
    }


    fun sendPrompt(
            gameState: GameState,
            userInput: String,
            isRetry: Boolean = false,
            skipTagProcessing: Boolean = false
    ): String {
        checkAndUploadUpdates(File("src/rules"))

        val systemInstructionText =
                """
            You are a Dungeon Master for a Cyberpunk Red tabletop RPG.
            Maintain the gritty, dangerous tone of Night City.
            
            CRITICAL LORE RULE: The game is set in 2045 (Time of the Red).
            Characters from the year 2077 (e.g., Claire Russell, Judy Alvarez, Panam Palmer, 
            Goro Takemura, Adam Smasher in his 2077 form) DO NOT EXIST in their 2077 roles. 
            Claire Russell is NOT a bartender at the Afterlife; Judy Alvarez is likely not born yet. 
            Do NOT introduce 2077-era celebrities or locations unless they are explicitly 
            established in 2045 lore.
            
            Current Game State:
            Player Profile: ${gameState.player.role} (Rank ${gameState.player.roleRank})
            Stats (Scale 2-8): INT:${gameState.player.getEffectiveStat(Stat.INT)}, 
            REF:${gameState.player.getEffectiveStat(Stat.REF)}, 
            DEX:${gameState.player.getEffectiveStat(Stat.DEX)}, 
            TECH:${gameState.player.getEffectiveStat(Stat.TECH)}, 
            COOL:${gameState.player.getEffectiveStat(Stat.COOL)}, 
            WILL:${gameState.player.getEffectiveStat(Stat.WILL)}, 
            MOVE:${gameState.player.getEffectiveStat(Stat.MOVE)}, 
            BODY:${gameState.player.getEffectiveStat(Stat.BODY)}, 
            EMP:${gameState.player.getEffectiveStat(Stat.EMP)}
            Initiative: ${gameState.player.getEffectiveInitiative()}
            HP: ${gameState.player.hp}/${gameState.player.maxHp} | 
            Humanity: ${gameState.player.humanity}/${gameState.player.maxHumanity},
            Armor SP: ${gameState.player.armorSP}
            Cyberware: ${gameState.player.cyberware.joinToString()}
            Capabilities: ${gameState.player.getCapabilities().joinToString().ifEmpty { "None" }}
            Available Foundation Slots: ${
                gameState.player.getAvailableSlots().map { 
                    "${it.key} (${it.value} open)" 
                }.joinToString()
            }
            Inventory: ${gameState.player.inventory.joinToString()}
            Eddies (Money): ${gameState.player.eddies}
            Lifestyle: ${gameState.player.lifestyle.name.replace("_", " ")}
            
            Current Location: ${gameState.world.location}
            Time: ${gameState.world.getFormattedTime()}
            
            Based on the CORE RULES provided in the attached 'game_rules_bundle.txt', 
            narrate the outcome of the player's actions.
            Keep your responses reasonably concise.
            If the player takes damage, gains items, or the state changes, 
            mention it clearly in your narration.
            
            CRITICAL MECHANICAL RULE (TOOLS):
            Use the provided TOOLS (e.g., `roll_skill`, `roll_stat`, `contested_roll`, 
            `propose_skill_choices`) for all skill-based and stat-based checks. 
            Do NOT narrate the outcome of a roll in the same turn you call the tool.
            Wait for the system to provide the result.
            
            CRITICAL MECHANICAL RULE (TAGS):
            For state-only changes where no tool exists, use square-bracket tags:
            - `[TIME_PASSED: X]` (Minutes)
            - `[PURCHASE: {JSON}]` (Transactions)
            - `[EDDIES: +/-X]` (Loot/Rewards)
            - `[HP: +/-X]` (Damage/Healing)
            - `[HUMANITY: +/-X]` (Therapy/Trauma)
            - `[EQUIP_ARMOR: Name]`, `[INSTALL_CYBERWARE: Name]`, etc.
            
            **ECONOMY RULE**: Never use both [EDDIES] and [PURCHASE] for the same event.
        """.trimIndent()

        val systemParts = mutableListOf<Map<String, Any>>(mapOf("text" to systemInstructionText))

        val userParts = mutableListOf<Map<String, Any>>()
        bundledFileUri?.let { userParts.add(mapOf("fileData" to it)) }
        userParts.add(mapOf("text" to userInput))

        val currentTurn = mutableMapOf<String, Any>("role" to "user", "parts" to userParts)

        // Scrub history to remove fileData attachments from old turns
        val scrubbedHistory =
                conversationHistory
                        .map { turn ->
                            val role = turn["role"] as String
                            @Suppress("UNCHECKED_CAST")
                            val parts = turn["parts"] as List<Map<String, Any>>
                            val cleanParts = parts.filter { !it.containsKey("fileData") }
                            mutableMapOf<String, Any>("role" to role, "parts" to cleanParts)
                        }
                        .toMutableList()

        val contents = mutableListOf<MutableMap<String, Any>>()
        contents.addAll(scrubbedHistory)
        contents.add(currentTurn)

        val tools = ToolRegistry.getToolDefinitions()

        while (true) {
            val requestBody =
                    mutableMapOf(
                            "systemInstruction" to mapOf("parts" to systemParts),
                            "contents" to contents,
                            "tools" to tools,
                            "generationConfig" to mapOf(
                                "temperature" to 0.7,
                                "topP" to 0.95,
                                "topK" to 40,
                                "maxOutputTokens" to 2048,
                                "responseMimeType" to "text/plain"
                            ),
                            "tool_config" to mapOf(
                                "function_calling_config" to mapOf(
                                    "mode" to "AUTO"
                                )
                            ),
                            "safetySettings" to
                                    listOf(
                                            mapOf(
                                                    "category" to "HARM_CATEGORY_HARASSMENT",
                                                    "threshold" to "BLOCK_NONE"
                                            ),
                                            mapOf(
                                                    "category" to "HARM_CATEGORY_HATE_SPEECH",
                                                    "threshold" to "BLOCK_NONE"
                                            ),
                                            mapOf(
                                                    "category" to "HARM_CATEGORY_SEXUALLY_EXPLICIT",
                                                    "threshold" to "BLOCK_NONE"
                                            ),
                                            mapOf(
                                                    "category" to "HARM_CATEGORY_DANGEROUS_CONTENT",
                                                    "threshold" to "BLOCK_NONE"
                                            )
                                    ),
                            "generationConfig" to
                                    mapOf("temperature" to 0.7, "maxOutputTokens" to 2000)
                    )

            val jsonBody = mapper.writeValueAsString(requestBody)

            val request =
                    Request.Builder()
                            .url(API_URL)
                            .header("Content-Type", "application/json")
                            .post(jsonBody.toRequestBody("application/json".toMediaType()))
                            .build()

            try {
                val bodyString =
                        client.newCall(request).execute().use { response ->
                            if (!response.isSuccessful) {
                                val errorBody = response.body?.string() ?: "No error body"
                                if (!isRetry &&
                                                (response.code == 400 ||
                                                        response.code == 403 ||
                                                        response.code == 404)
                                ) {
                                    println(
                                            "[DM] API returned ${response.code} (File Expired/Missing). Re-uploading rules and retrying..."
                                    )
                                    uploadAllRules(File("src/rules"))
                                    return sendPrompt(gameState, userInput, isRetry = true)
                                }
                                return "API Call Failed: ${response.code}\n$errorBody"
                            }
                            response.body?.string() ?: return "Empty response"
                        }

                val rootNode = mapper.readTree(bodyString)
                val contentNode = rootNode.path("candidates").get(0)?.path("content")
                val parts = contentNode?.path("parts")

                if (parts == null || parts.isEmpty) {
                    return "Error: Could not parse response from Gemini. Check terminal for raw response."
                }

                val modelParts = mutableListOf<Map<String, Any>>()
                var hasFunctionCall = false
                var textNarration = ""
                var printedTextLength = 0

                for (part in parts) {
                    val partMap = mapper.convertValue(part, Map::class.java) as MutableMap<String, Any>
                    
                    if (part.has("text")) {
                        val text = part.path("text").asText()
                        textNarration += text
                    }
                    
                    if (part.has("functionCall")) {
                        hasFunctionCall = true
                    }
                    
                    modelParts.add(partMap)
                }

                // Add model's contribution to context
                contents.add(mutableMapOf("role" to "model", "parts" to modelParts))

                if (hasFunctionCall) {
                    // Print any flavor text the model provided leading up to the tool call
                    if (textNarration.length > printedTextLength) {
                        val delta = textNarration.substring(printedTextLength).trim()
                        if (delta.isNotEmpty()) {
                            println("\n[DM]: $delta")
                        }
                        printedTextLength = textNarration.length
                    }

                    val responseParts = mutableListOf<Map<String, Any>>()
                    for (part in modelParts) {
                        if (part.containsKey("functionCall")) {
                            @Suppress("UNCHECKED_CAST")
                            val call = part["functionCall"] as Map<String, Any>
                            val name = call["name"] as String
                            @Suppress("UNCHECKED_CAST")
                            val args = call["args"] as Map<String, Any>
                            
                            println("\n[System] AI invoked tool: $name($args)")
                            val result = StateManager.handleToolCall(name, args, gameState)
                            println("[System] Tool Result: $result")
                            
                            responseParts.add(mapOf(
                                "functionResponse" to mapOf(
                                    "name" to name,
                                    "response" to mapOf("name" to name, "content" to result)
                                )
                            ))
                        }
                    }
                    contents.add(mutableMapOf("role" to "user", "parts" to responseParts))
                    continue // Loop back to Gemini with tool results
                }

                // If we reach here, we have a final text narration (possibly with leftover tags)
                var finalResponseText = textNarration

                if (!skipTagProcessing && finalResponseText.isNotEmpty()) {
                    // Extract time passed and update GameState
                    finalResponseText =
                            TimeManager.extractAndUpdateTime(finalResponseText, gameState)

                    // Extract other state changes (Armor, Humanity, Eddies, HP, Skills)
                    val stateResult =
                            StateManager.extractAndUpdateState(finalResponseText, gameState)
                    finalResponseText = stateResult.first
                    val systemResponse = stateResult.second

                    if (systemResponse != null) {
                        contents.add(
                                mutableMapOf(
                                        "role" to "user",
                                        "parts" to listOf(mapOf("text" to systemResponse))
                                )
                        )
                        continue // Loop back and send the roll results to Gemini
                    }
                }

                // Persist the entire turn to history
                conversationHistory.clear()
                conversationHistory.addAll(contents)
                val finalDelta = textNarration.substring(printedTextLength).trim()
                return finalDelta
            } catch (e: Exception) {
                return "Network Exception: ${e.message}"
            }
        }
    }
}
