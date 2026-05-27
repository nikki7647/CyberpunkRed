package engine.core

object SystemMessageUtil {
    fun ensureSystemPrefix(message: String): String {
        return if (message.startsWith("[System]")) message else "[System] $message"
    }
}
