package world.item.housing.improvement

import world.util.NaturalInt

/**
 * A Server Room provides the property with a dedicated NET Architecture and facilities for 
 * cyberdeck and program development.
 */
class ServerRoom(initialUpgradeLevel: NaturalInt = NaturalInt(0)) : Improvement(
    maxUpgradeLevel = NaturalInt(1),
    benefitsTable = Improvement.SERVER_ROOM_BENEFITS,
    initialUpgradeLevel = initialUpgradeLevel
)
