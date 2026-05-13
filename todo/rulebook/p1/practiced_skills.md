# Practiced Skills State Management

- Implement a mechanism in `Character` or `Skill` state to track "Practiced" status.
- Apply a +1 bonus to active skill checks when a skill is in the Practiced state.
- Implement logic to clear Practiced status upon:
    - Receiving IP from a mission reward (Group column).
    - Practicing a different skill (unless Solo with Upgraded Training Area).
- Integrate with `TrainingArea` downtime logic.
