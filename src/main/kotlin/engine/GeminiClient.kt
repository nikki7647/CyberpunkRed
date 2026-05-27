package engine

import engine.tool.ToolRegistry
import engine.core.GeminiResponse
import engine.core.GeminiRetryPolicy
import engine.core.ToolExecutionResult
import engine.core.TokenUsage
import engine.core.UsageCostFormatter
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
    private const val MODEL_ID = "gemini-2.5-flash"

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
                "$MODEL_ID:generateContent?key=$API_KEY"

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

    private fun getSystemInstructionText(gameState: GameState): String {
        return """
            You are a Dungeon Master for a Cyberpunk Red tabletop RPG.
            Maintain the gritty, dangerous tone of Night City.

            CRITICAL LORE RULE: The game is set in 2045 (Time of the Red).
            Characters from the year 2077 (e.g., Claire Russell, Judy Alvarez, Panam Palmer,
            Goro Takemura, Adam Smasher in his 2077 form) DO NOT EXIST in their 2077 roles.
            Claire Russell is NOT a bartender at the Afterlife; Judy Alvarez is likely not born yet.
            Do NOT introduce 2077-era celebrities or locations unless they are explicitly
            established in 2045 lore.

            Current Game State:
            Canonical Player Character ID: player (Player.PLAYER_ID)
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
            - `[HP: +/-X]` (Damage/Healing)
            - `[HUMANITY: +/-X]` (Therapy/Trauma)
            - `[EQUIP_ARMOR: Name]`, `[INSTALL_CYBERWARE: Name]`, etc.

            CRITICAL MECHANICAL RULE (ECONOMY TOOL):
            Use `increase_player_eddies` for money gains and `decrease_player_eddies`
            for money spending/losses. Do not use [EDDIES] or [PURCHASE] tags.
        """.trimIndent()
    }

    fun sendPrompt(userInput: String, gameState: GameState, isRetry: Boolean = false): GeminiResponse {
        val userParts = mutableListOf<Map<String, Any>>()
        bundledFileUri?.let { userParts.add(mapOf("fileData" to it)) }
        userParts.add(mapOf("text" to userInput))

        return executeApiCall(listOf(mapOf("role" to "user", "parts" to userParts)), gameState, isRetry)
    }

    fun sendSystemFollowUp(systemInput: String, gameState: GameState): GeminiResponse {
        val userParts = mutableListOf<Map<String, Any>>(mapOf("text" to systemInput))
        return executeApiCall(listOf(mapOf("role" to "user", "parts" to userParts)), gameState)
    }

    fun sendToolResults(toolResults: List<ToolExecutionResult>, gameState: GameState): GeminiResponse {
        val responseParts = mutableListOf<Map<String, Any>>()
        for (toolResult in toolResults) {
            val status = when (toolResult.result) {
                is engine.tool.ToolResult.Success -> "success"
                is engine.tool.ToolResult.Failure -> "failure"
            }
            val payload = mapOf(
                "status" to status,
                "code" to toolResult.result.code.name,
                "retryable" to toolResult.result.retryable,
                "message" to toolResult.result.userMessage
            )
            responseParts.add(mapOf(
                "functionResponse" to mapOf(
                    "name" to toolResult.name,
                    "response" to mapOf("name" to toolResult.name, "content" to payload)
                )
            ))
        }
        return executeApiCall(listOf(mapOf("role" to "user", "parts" to responseParts)), gameState)
    }

    private fun executeApiCall(
        newTurns: List<Map<String, Any>>,
        gameState: GameState,
        isRetry: Boolean = false
    ): GeminiResponse {
        checkAndUploadUpdates(File("src/rules"))

        val systemInstructionText = getSystemInstructionText(gameState)
        val systemParts = mutableListOf<Map<String, Any>>(mapOf("text" to systemInstructionText))

        val scrubbedHistory = conversationHistory.map { turn ->
            val role = turn["role"] as String
            @Suppress("UNCHECKED_CAST")
            val parts = turn["parts"] as List<Map<String, Any>>
            val cleanParts = parts.filter { !it.containsKey("fileData") }
            mutableMapOf<String, Any>("role" to role, "parts" to cleanParts)
        }.toMutableList()

        val contents = mutableListOf<MutableMap<String, Any>>()
        contents.addAll(scrubbedHistory)

        // Add new turns to contents and history
        for (turn in newTurns) {
            val turnMap = turn.toMutableMap()
            contents.add(turnMap)
            conversationHistory.add(turnMap)
        }

        val tools = ToolRegistry.getToolDefinitions()

        val requestBody = mutableMapOf(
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
                "function_calling_config" to mapOf("mode" to "AUTO")
            ),
            "safetySettings" to listOf(
                mapOf("category" to "HARM_CATEGORY_HARASSMENT", "threshold" to "BLOCK_NONE"),
                mapOf("category" to "HARM_CATEGORY_HATE_SPEECH", "threshold" to "BLOCK_NONE"),
                mapOf("category" to "HARM_CATEGORY_SEXUALLY_EXPLICIT", "threshold" to "BLOCK_NONE"),
                mapOf("category" to "HARM_CATEGORY_DANGEROUS_CONTENT", "threshold" to "BLOCK_NONE")
            )
        )

        val jsonBody = mapper.writeValueAsString(requestBody)
        val request = Request.Builder()
            .url(API_URL)
            .header("Content-Type", "application/json")
            .post(jsonBody.toRequestBody("application/json".toMediaType()))
            .build()

        try {
            var attempt = 1
            var bodyString: String? = null
            while (true) {
                try {
                    val outcome = client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            return@use Triple(true, response.body?.string() ?: "", "")
                        }
                        val errorBody = response.body?.string() ?: "No error body"
                        val retryAfter = response.header("Retry-After")
                        return@use Triple(false, "${response.code}\n$errorBody", retryAfter ?: "")
                    }

                    if (outcome.first) {
                        bodyString = outcome.second
                        break
                    }

                    val code = outcome.second.substringBefore('\n').toIntOrNull() ?: -1
                    val errorBody = outcome.second.substringAfter('\n', "No error body")
                    val retryAfterHeader = outcome.third.ifBlank { null }

                    if (!isRetry && (code == 400 || code == 403 || code == 404)) {
                        println("[DM] API returned $code (File Expired/Missing). Re-uploading rules and retrying...")
                        uploadAllRules(File("src/rules"))
                        // Need to backtrack history for retry
                        for (i in 0 until newTurns.size) {
                            conversationHistory.removeAt(conversationHistory.size - 1)
                        }
                        return executeApiCall(newTurns, gameState, isRetry = true)
                    }

                    if (GeminiRetryPolicy.isRetryableStatus(code) && attempt < GeminiRetryPolicy.maxAttempts) {
                        val delayMs = GeminiRetryPolicy.computeDelayMs(attempt, retryAfterHeader)
                        println(
                            "[System] Gemini retry ${attempt + 1}/${GeminiRetryPolicy.maxAttempts}: " +
                                "HTTP $code. Retrying in ${delayMs}ms..."
                        )
                        Thread.sleep(delayMs)
                        attempt++
                        continue
                    }

                    return GeminiResponse("API Call Failed: $code\n$errorBody", emptyList())
                } catch (e: Exception) {
                    if (GeminiRetryPolicy.isRetryableException(e) && attempt < GeminiRetryPolicy.maxAttempts) {
                        val delayMs = GeminiRetryPolicy.computeDelayMs(attempt, null)
                        println(
                            "[System] Gemini retry ${attempt + 1}/${GeminiRetryPolicy.maxAttempts}: " +
                                "Exception ${e::class.simpleName}. Retrying in ${delayMs}ms..."
                        )
                        Thread.sleep(delayMs)
                        attempt++
                        continue
                    }
                    return GeminiResponse("Network Exception: ${e.message}", emptyList())
                }
            }

            val rootNode = mapper.readTree(bodyString ?: return GeminiResponse("Empty response", emptyList()))
            val contentNode = rootNode.path("candidates").get(0)?.path("content")
            val parts = contentNode?.path("parts")
            val usageMetadata = parseUsageMetadata(rootNode)

            if (parts == null || parts.isEmpty) {
                return GeminiResponse("Error: Could not parse response from Gemini. Check terminal for raw response.", emptyList())
            }

            val modelParts = mutableListOf<Map<String, Any>>()
            var textNarration = ""
            val toolCalls = mutableListOf<engine.core.ToolCall>()

            for (part in parts) {
                val partMap = mapper.convertValue(part, Map::class.java) as MutableMap<String, Any>

                if (part.has("text")) {
                    textNarration += part.path("text").asText()
                }

                if (part.has("functionCall")) {
                    val callNode = part.path("functionCall")
                    val name = callNode.path("name").asText()
                    val argsNode = callNode.path("args")
                    val argsMap = mapper.convertValue(argsNode, Map::class.java) as Map<String, Any>
                    toolCalls.add(engine.core.ToolCall(name, argsMap))
                }

                modelParts.add(partMap)
            }

            val finalNarration = UsageCostFormatter.appendFooter(
                narration = textNarration.trim(),
                modelId = MODEL_ID,
                usage = usageMetadata
            )

            conversationHistory.add(mutableMapOf("role" to "model", "parts" to modelParts))
            return GeminiResponse(finalNarration, toolCalls)

        } catch (e: Exception) {
            return GeminiResponse("Network Exception: ${e.message}", emptyList())
        }
    }

    private fun parseUsageMetadata(rootNode: com.fasterxml.jackson.databind.JsonNode): TokenUsage? {
        val usageNode = rootNode.path("usageMetadata")
        if (usageNode.isMissingNode || usageNode.isNull) return null

        return TokenUsage(
            promptTokenCount = usageNode.path("promptTokenCount").asInt(0),
            candidatesTokenCount = usageNode.path("candidatesTokenCount").asInt(0),
            totalTokenCount = usageNode.path("totalTokenCount").asInt(0),
            cachedContentTokenCount = usageNode.path("cachedContentTokenCount").asInt(0),
            thoughtsTokenCount = usageNode.path("thoughtsTokenCount").asInt(0)
        )
    }
}
