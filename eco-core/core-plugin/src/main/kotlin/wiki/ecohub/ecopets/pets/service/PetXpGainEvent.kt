package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.event.PlayerPetExpGainEvent
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.XpGainEvent

/** [PlayerPetExpGainEvent] as the progression module's XP gain event, for the pet levelled kind. */
class PetXpGainEvent(
    player: Player,
    override val levelled: Pet,
    amount: Double,
    isMultiply: Boolean
) : PlayerPetExpGainEvent(player, levelled, amount, isMultiply), XpGainEvent<Pet> {
    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }
}
