# API Model Stability Rule

The current Gemini API model (`gemini-2.5-flash`) is confirmed to be the correct and functional model for this engine.

## Absolute Constraints:
1. **Never Change the Model Name**: Regardless of 400, 404, or empty response errors, do NOT attempt to "fix" the issue by changing the model name in `GeminiClient.kt`.
2. **Debug Schema and Logic First**: If errors occur (especially empty candidates or 404s), the issue is likely in the request schema, tool definitions, or file processing logic, not the model availability.
3. **Verify v1beta**: The engine strictly uses the `v1beta` endpoint for all generation and tool-calling features.
