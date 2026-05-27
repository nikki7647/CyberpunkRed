package engine.tool

enum class ToolResultCode {
    OK,
    UNKNOWN_TOOL,
    VALIDATION_ERROR,
    NOT_FOUND,
    STALE_STATE,
    CONFLICT,
    PRECONDITION_FAILED,
    INTERNAL_ERROR
}

