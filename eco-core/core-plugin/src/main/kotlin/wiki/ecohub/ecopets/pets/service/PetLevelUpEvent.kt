package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.event.PlayerPetLevelUpEvent
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.LevelUpEvent

/** [PlayerPetLevelUpEvent] as the progression module's level-up event, for the pet levelled kind. */
class PetLevelUpEvent(
    player: Player,
    override val levelled: Pet,
    level: Int
) : PlayerPetLevelUpEvent(player, levelled, level), LevelUpEvent<Pet> {
    override val newLevel: Int
        get() = level
}
