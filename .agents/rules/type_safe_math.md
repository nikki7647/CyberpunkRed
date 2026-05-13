# Type-Safe Numeric Constraints

To ensure mechanical sovereignty and prevent state hallucinations, you must use specialized value classes for all numeric domain properties that have logical bounds:

1. **`NaturalInt` (>= 0)**: Use this for any value that can never be negative, such as:
    - Item value (Eddies)
    - Item size / Weight
    - Rent or Maintenance costs
    - Upgrade/Improvement levels
    - Skill/Stat values

2. **`PositiveInt` (> 0)**: Use this for any value that must be strictly greater than zero, such as:
    - Maximum Occupancy
    - Minimum stack sizes
    - Quantity for critical resources

3. **Implementation Patterns**:
    - **Fail-Fast**: Rely on the underlying type's `init` block validation instead of manual `require()` checks.
    - **Math Sovereignty**: Use the overloaded operators in `MathTypes.kt` for arithmetic. This ensures that any calculation resulting in an invalid state (e.g., negative Eddies) triggers an immediate engine exception.
