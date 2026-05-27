package engine.core

import engine.tool.ToolResult

data class ToolExecutionResult(
    val name: String,
    val index: Int,
    val result: ToolResult
)

