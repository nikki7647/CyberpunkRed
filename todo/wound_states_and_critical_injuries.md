# Feature: Expanded Wound States & Critical Injuries

## Description
The current engine only handles the "Seriously Wounded" (-2) penalty. The full Cyberpunk RED rules include:
- **Mortally Wounded**: -4 or -6 penalty to all actions; requires stabilization.
- **Critical Injuries**: Specific injuries (e.g., Broken Leg, Concussion) that impose unique mechanical penalties and require specialized medical attention.

## Implementation Goal
- Update `Character` data class to track specific Critical Injuries.
- Update `getWoundPenalty()` logic to include the Mortally Wounded state.
- Implement logic for applying and removing Critical Injuries during combat or therapy.
