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
        get() =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$API_KEY"

    private val mapper =
            jacksonObjectMapper()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

    private val uploadedFileUris = mutableListOf<Map<String, String>>()
    private val fileLastModified = mutableMapOf<String, Long>()

    private val conversationHistory = mutableListOf<MutableMap<String, Any>>()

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

    fun uploadAllRules(rulesDir: File) {
        if (!rulesDir.exists() || !rulesDir.isDirectory) return

        uploadedFileUris.clear()
        fileLastModified.clear()

        rulesDir.listFiles()?.forEach { file ->
            if (file.isFile) {
                try {
                    val mimeType = getMimeType(file)
                    val fileSize = file.length()

                    // Step 1: Start resumable upload
                    val initBody =
                            mapper.writeValueAsString(
                                    mapOf("file" to mapOf("displayName" to file.name))
                            )
                    val initRequest =
                            Request.Builder()
                                    .url(
                                            "https://generativelanguage.googleapis.com/upload/v1beta/files?key=$API_KEY"
                                    )
                                    .header("X-Goog-Upload-Protocol", "resumable")
                                    .header("X-Goog-Upload-Command", "start")
                                    .header(
                                            "X-Goog-Upload-Header-Content-Length",
                                            fileSize.toString()
                                    )
                                    .header("X-Goog-Upload-Header-Content-Type", mimeType)
                                    .header("Content-Type", "application/json")
                                    .post(initBody.toRequestBody("application/json".toMediaType()))
                                    .build()

                    val initResponse = client.newCall(initRequest).execute()
                    if (!initResponse.isSuccessful) {
                        println(
                                "Failed to start upload for ${file.name}: ${initResponse.body?.string()}"
                        )
                        return@forEach
                    }

                    val uploadUrl = initResponse.header("x-goog-upload-url") ?: return@forEach

                    // Step 2: Upload file bytes
                    val fileBody = file.asRequestBody(mimeType.toMediaType())
                    val uploadRequest =
                            Request.Builder()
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
                            // Poll for ACTIVE state
                            var state = rootNode.path("file").path("state").asText()
                            var attempts = 0
                            while (state == "PROCESSING" && attempts < 10) {
                                println("[System] Processing ${file.name} (attempt ${attempts + 1})...")
                                Thread.sleep(2000)
                                val statusRequest = Request.Builder()
                                    .url("https://generativelanguage.googleapis.com/v1beta/$resourceName?key=$API_KEY")
                                    .get()
                                    .build()
                                client.newCall(statusRequest).execute().use { statusResponse ->
                                    if (statusResponse.isSuccessful) {
                                        val statusBody = statusResponse.body?.string() ?: ""
                                        state = mapper.readTree(statusBody).path("state").asText()
                                    }
                                }
                                attempts++
                            }

                            if (state == "ACTIVE") {
                                uploadedFileUris.add(
                                        mapOf("fileUri" to fileUri, "mimeType" to mimeType)
                                )
                                fileLastModified[file.absolutePath] = file.lastModified()
                                println("Successfully uploaded and processed ${file.name}.")
                            } else {
                                println("File ${file.name} failed to reach ACTIVE state (Current state: $state).")
                            }
                        }
                    } else {
                        println(
                                "Failed to upload bytes for ${file.name}: ${uploadResponse.body?.string()}"
                        )
                    }
                } catch (e: Exception) {
                    println("Error uploading ${file.name}: ${e.message}")
                }
            }
        }
    }

    private fun fetchWiki(title: String): String {
        val url =
                "https://cyberpunk.fandom.com/api.php?action=query&prop=extracts&explaintext=1&titles=$title&format=json"
        val request = Request.Builder().url(url).get().build()
        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return "Error: Failed to reach wiki."
                val body = response.body?.string() ?: return "Error: Empty response"
                val rootNode = mapper.readTree(body)
                val pagesNode = rootNode.path("query").path("pages")
                if (pagesNode.isEmpty) return "Wiki page not found."

                val firstPage = pagesNode.elements().next()
                if (firstPage.has("missing")) {
                    return "Wiki page not found for title: $title"
                }
                val text = firstPage.path("extract").asText()
                if (text.length > 4000) text.substring(0, 4000) + "..." else text
            }
        } catch (e: Exception) {
            "Exception while fetching wiki: ${e.message}"
        }
    }

    fun sendPrompt(
            gameState: GameState,
            userInput: String,
            isRetry: Boolean = false,
            skipTagProcessing: Boolean = false
    ): String {
        checkAndUploadUpdates(File("data/rules"))

        val systemInstructionText =
                """
            You are a Dungeon Master for a Cyberpunk Red tabletop RPG.
            Maintain the gritty, dangerous tone of Night City.
            
            Current Game State:
            Player Profile: ${gameState.player.role} (Rank ${gameState.player.roleRank})
            Stats (Scale 2-8): INT:${gameState.player.getEffectiveInt()}, REF:${gameState.player.getEffectiveRef()}, DEX:${gameState.player.getEffectiveDex()}, TECH:${gameState.player.getEffectiveTech()}, COOL:${gameState.player.getEffectiveCool()}, WILL:${gameState.player.getEffectiveWill()}, MOVE:${gameState.player.getEffectiveMove()}, BODY:${gameState.player.getEffectiveBody()}, EMP:${gameState.player.getEffectiveEmp()}
            Initiative: ${gameState.player.getEffectiveInitiative()}
            HP: ${gameState.player.hp}/${gameState.player.maxHp} | Humanity: ${gameState.player.humanity}/${gameState.player.maxHumanity},
            Armor SP: ${gameState.player.armorSP}
            Cyberware: ${gameState.player.cyberware.joinToString()}
            Capabilities: ${gameState.player.getCapabilities().joinToString().ifEmpty { "None" }}
            Available Foundation Slots: ${gameState.player.getAvailableSlots().map { "${it.key} (${it.value} open)" }.joinToString()}
            Inventory: ${gameState.player.inventory.joinToString()}
            Eddies (Money): ${gameState.player.eddies}
            Lifestyle: ${gameState.player.lifestyle.name.replace("_", " ")}
            
            Current Location: ${gameState.world.location}
            Time: ${gameState.world.getFormattedTime()}
            
            Based on the player's action, narrate the outcome.
            Keep your responses reasonably concise.
            If the player takes damage, gains items, or the state changes, mention it clearly in your narration.
            If the player interacts with a gang, location, corporation, weapon, or specific lore element you aren't completely certain about, use the fetch_cyberpunk_wiki tool to look it up before responding.
            
            CRITICAL SELECTION RULE:
            If the player inputs a single number (e.g., '1', '2', '3') in response to an approach menu you previously provided, you MUST ONLY output the corresponding [ROLL_SKILL] or [CONTESTED_ROLL] tag. DO NOT narrate, DO NOT use tools, and DO NOT add any other text.
        """.trimIndent()

        val systemParts = mutableListOf<Map<String, Any>>(mapOf("text" to systemInstructionText))

        val userParts = mutableListOf<Map<String, Any>>()
        for (fileData in uploadedFileUris) {
            userParts.add(mapOf("fileData" to fileData))
        }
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

        val tools =
                listOf(
                        mapOf(
                                "functionDeclarations" to
                                        listOf(
                                                mapOf(
                                                        "name" to "fetch_cyberpunk_wiki",
                                                        "description" to
                                                                "Fetch the text content of an article from the Cyberpunk Fandom Wiki. Use this whenever the player interacts with a gang, location, corporation, weapon, or lore element you are not perfectly certain about.",
                                                        "parameters" to
                                                                mapOf(
                                                                        "type" to "OBJECT",
                                                                        "properties" to
                                                                                mapOf(
                                                                                        "title" to
                                                                                                mapOf(
                                                                                                        "type" to
                                                                                                                "STRING",
                                                                                                        "description" to
                                                                                                                "The exact title of the wiki page to fetch (e.g., 'Tyger_Claws', 'The_Afterlife', 'Malorian_Arms_3516'). Use underscores for spaces."
                                                                                                )
                                                                                ),
                                                                        "required" to
                                                                                listOf("title")
                                                                )
                                                )
                                        )
                        )
                )

        while (true) {
            val requestBody =
                    mutableMapOf(
                            "systemInstruction" to mapOf("parts" to systemParts),
                            "contents" to contents,
                            "tools" to tools,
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
                                    mapOf("temperature" to 0.7, "maxOutputTokens" to 1000)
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
                                    uploadAllRules(File("data/rules"))
                                    return sendPrompt(gameState, userInput, isRetry = true)
                                }
                                return "API Call Failed: ${response.code}\n$errorBody"
                            }
                            response.body?.string() ?: return "Empty response"
                        }

                val rootNode = mapper.readTree(bodyString)
                val partsNode =
                        rootNode.path("candidates").get(0)?.path("content")?.path("parts")?.get(0)

                if (partsNode == null) {
                    println("\n[Debug] API Response Body: $bodyString")
                    return "Error: Could not parse response from Gemini. Check terminal for raw response."
                }

                if (partsNode.has("functionCall")) {
                    val functionCall = partsNode.path("functionCall")
                    val funcName = functionCall.path("name").asText()
                    val argsNode = functionCall.path("args")

                    if (funcName == "fetch_cyberpunk_wiki") {
                        val title = argsNode.path("title").asText()
                        println("[System] Fetching wiki page: $title...")
                        val wikiResult = fetchWiki(title)

                        // Append the model's functionCall to history
                        val argsMap = mapper.convertValue(argsNode, Map::class.java)
                        contents.add(
                                mutableMapOf(
                                        "role" to "model",
                                        "parts" to
                                                listOf(
                                                        mapOf(
                                                                "functionCall" to
                                                                        mapOf(
                                                                                "name" to funcName,
                                                                                "args" to argsMap
                                                                        )
                                                        )
                                                )
                                )
                        )

                        // Append the functionResponse to history
                        contents.add(
                                mutableMapOf(
                                        "role" to "function",
                                        "parts" to
                                                listOf(
                                                        mapOf(
                                                                "functionResponse" to
                                                                        mapOf(
                                                                                "name" to funcName,
                                                                                "response" to
                                                                                        mapOf(
                                                                                                "result" to
                                                                                                        wikiResult
                                                                                        )
                                                                        )
                                                        )
                                                )
                                )
                        )
                        // The loop repeats and sends the new history back to Gemini
                    }
                } else if (partsNode.has("text")) {
                    var finalResponseText = partsNode.path("text").asText()

                    if (!skipTagProcessing) {
                        // Extract time passed and update GameState
                        finalResponseText =
                                TimeManager.extractAndUpdateTime(finalResponseText, gameState)

                        // Extract other state changes (Armor, Humanity, Eddies, HP, Skills)
                        val stateResult =
                                StateManager.extractAndUpdateState(finalResponseText, gameState)
                        finalResponseText = stateResult.first
                        val systemResponse = stateResult.second

                        // Append model's response to contents
                        contents.add(
                                mutableMapOf(
                                        "role" to "model",
                                        "parts" to listOf(mapOf("text" to finalResponseText))
                                )
                        )

                        if (systemResponse != null) {
                            contents.add(
                                    mutableMapOf(
                                            "role" to "user",
                                            "parts" to listOf(mapOf("text" to systemResponse))
                                    )
                            )
                            continue // Loop back and send the roll results to Gemini
                        }
                    } else {
                        // Append model's response to contents without processing tags
                        contents.add(
                                mutableMapOf(
                                        "role" to "model",
                                        "parts" to listOf(mapOf("text" to finalResponseText))
                                )
                        )
                    }

                    // Persist the entire turn to history
                    conversationHistory.clear()
                    conversationHistory.addAll(contents)
                    return finalResponseText
                } else {
                    return "Error: Unhandled response format."
                }
            } catch (e: Exception) {
                return "Network Exception: ${e.message}"
            }
        }
    }
}
