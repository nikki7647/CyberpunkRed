# MCP Architecture Plan: Bridging AI Narrative & Kotlin Mechanics

## Goal
The goal of this architecture is to implement an **MCP (Model Context Protocol)** intermediate layer that functions as the primary communicator and invoker between the AI Gamemaster and the Kotlin Game Engine. This ensures that the AI can only interact with the game state through strictly defined schemas, preserving the engine's "Mechanical Sovereignty."

## Architectural Overview

```mermaid
graph TD
    AI[AI Gamemaster] -- "1. Tool Call (JSON Schema)" --> MCP[MCP Server Wrapper]
    MCP -- "2. Command Execution" --> Kotlin[Kotlin Engine]
    Kotlin -- "3. State Verification / Result" --> MCP
    MCP -- "4. Contextual Response" --> AI
    
    subgraph "Sovereignty Layer"
    Kotlin
    end
    
    subgraph "Communication Layer"
    MCP
    end
    
    subgraph "Narrative Layer"
    AI
    end
```

### 1. The MCP Server (Communicator/Invoker)
The MCP server acts as the "Gatekeeper." It translates the AI's intent into executable commands for the Kotlin engine. 
- **Tools**: Every mechanical operation (e.g., `create_housing`, `add_improvement`, `modify_stats`) is exposed to the AI as a structured Tool with a defined JSON Schema.
- **Resources**: The MCP server exposes current game state (e.g., player inventory, housing details) as Resources that the AI can "read" to ensure narrative consistency.

### 2. The Kotlin Engine (Source of Truth)
The engine remains the absolute authority. It receives commands from the MCP layer, performs validation (throwing exceptions on failure as per our established patterns), and returns the new state.

### 3. Schema Enforcement
By using MCP Tools, we force the AI to:
- Provide all mandatory parameters (e.g., `owner_id`, `id`).
- Respect data types (e.g., `NaturalInt`, `PositiveInt`).
- Adhere to domain constraints (e.g., only allowed improvements for a specific housing type).

## Implementation Strategy

> [!IMPORTANT]
> The code snippets below are **conceptual examples only**. Actual schemas, parameter names, and tool signatures are subject to change as the engine evolves.

### Conceptual Tool Definition
An example of how a housing construction tool might be described to the AI:

```json
{
  "name": "create_housing",
  "description": "Formalizes the purchase or discovery of a housing unit.",
  "parameters": {
    "housing_class": "Enum(CubeHotel, StudioApartment, etc.)",
    "name": "String (Narrative Name)",
    "location": "String (District/Zone)",
    "owner_id": "String (Character ID)"
  }
}
```

### Conceptual State Mutation
When a narrative event occurs (e.g., a player pays off their lease), the AI invokes a modification tool:

```json
{
  "name": "update_housing_status",
  "parameters": {
    "id": "house_001",
    "isRented": false,
    "flavor": "The neon signs now flicker with the owner's personal handle."
  }
}
```

## Benefits
- **Zero Hallucination**: The AI cannot "hallucinate" an HQ improvement that doesn't exist or isn't allowed; the schema prevents it.
- **Type Safety**: Parameters like `maxOccupancy` or `maxImprovements` are handled by the engine's strict types, while the MCP layer ensures the AI sends valid input.
- **Decoupling**: The Kotlin engine can be updated or refactored without breaking the AI's logic, as long as the MCP "translation layer" remains consistent.
