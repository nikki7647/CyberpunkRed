package world.character

import world.item.housing.Housing

/**
 * Marker interface for characters that track housing ownership/tenancy state.
 */
interface CharacterWithHousingInfo {
    var tenantOf: Housing?
}
