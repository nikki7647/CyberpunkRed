package engine.core

data class GeminiResponse(
    val text: String,
    val toolCalls: List<ToolCall>
)

data class ToolCall(
    val name: String,
    val args: Map<String, Any>
)
