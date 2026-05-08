# Agent Execution Rules

Whenever you are asked to "run the game" or "start the engine" for testing or gameplay, you MUST use the following command to ensure a clean, text-only experience:

```powershell
./gradlew run --console=plain
```

**Optional Flags:**
- Add `-q` (quiet) if you want to suppress Gradle task headers.
