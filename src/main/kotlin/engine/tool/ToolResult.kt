package engine.tool

import engine.tool.ToolResultCode

sealed interface ToolResult {
    val userMessage: String
    val code: ToolResultCode
    val retryable: Boolean
    val details: Map<String, Any?>

    data class Success(
        override val userMessage: String,
        override val code: ToolResultCode = ToolResultCode.OK,
        override val retryable: Boolean = false,
        override val details: Map<String, Any?> = emptyMap()
    ) : ToolResult

    data class Failure(
        override val userMessage: String,
        override val code: ToolResultCode,
        override val retryable: Boolean = false,
        override val details: Map<String, Any?> = emptyMap()
    ) : ToolResult
}


