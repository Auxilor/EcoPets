package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecopets.api.event.PlayerPetResetEvent
import wiki.ecohub.ecopets.core.event.EventDispatcher
import wiki.ecohub.ecopets.pets.model.isGrantableAmount
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.curve.LevelProgression
import wiki.ecohub.modules.progression.curve.StopReason
import java.util.logging.Logger

/** Players' XP and levels in pets: gaining XP, levelling up and resetting. */
class ProgressService(
    private val store: PetStore,
    private val ownership: OwnershipService,
    private val events: EventDispatcher,
    private val multiplierOf: (Player) -> Double,
    private val logger: Logger
) {
    /** Progress to the next level, from 0 to 1. */
    fun progress(player: OfflinePlayer, pet: Pet): Double =
        pet.progression.progress(store.level(player, pet.keys), store.xpOf(player, pet.keys))

    /** Progress to the next level, from 0 to 100. */
    fun percentage(player: OfflinePlayer, pet: Pet): Double = progress(player, pet) * PERCENT

    /** The XP the next level needs; infinite at the max level. */
    fun requiredXp(player: OfflinePlayer, pet: Pet): Double =
        pet.progression.curve.xpToReach(store.level(player, pet.keys) + 1)

    /**
     * Gives XP in a pet the player owns, with their XP multiplier unless [withMultipliers] is false,
     * firing the XP gain event first.
     */
    fun giveXp(player: Player, pet: Pet, experience: Double, withMultipliers: Boolean = true) {
        val amount = if (withMultipliers) experience * multiplierOf(player) else experience

        if (ownership.hasPet(player, pet) && isGrantable(amount, pet)) {
            val event = PetXpGainEvent(player, pet, amount, withMultipliers)

            if (events.dispatch(event)) {
                giveExactXp(player, pet, event.amount)
            }
        }
    }

    /** Gives exactly this much XP in a pet the player owns, with no XP gain event. */
    fun giveExactXp(player: Player, pet: Pet, experience: Double) {
        if (!ownership.hasPet(player, pet) || !isGrantable(experience, pet)) {
            return
        }

        val startLevel = store.level(player, pet.keys)
        val change = LevelProgression.progress(
            curve = pet.progression.curve,
            currentLevel = startLevel,
            currentXp = store.xpOf(player, pet.keys),
            amount = experience
        )

        if (change.stopReason == StopReason.INVALID_REQUIREMENT) {
            pet.progression.brokenLevelWarnings.warnOnce(startLevel + 1)
        }

        store.setXp(player, pet.keys, change.newXp)

        change.levelsGained?.let { gained ->
            store.setLevel(player, pet.keys, change.newLevel)

            for (level in gained) {
                events.dispatch(PetLevelUpEvent(player, pet, level))
            }
        }
    }

    /** Level 1 with no XP, then fires [PlayerPetResetEvent]. */
    fun reset(player: OfflinePlayer, pet: Pet) {
        store.setXp(player, pet.keys, 0.0)
        store.setLevel(player, pet.keys, 1)
        events.dispatch(PlayerPetResetEvent(player, pet, isAsync = !Bukkit.getServer().isTickThread()))
    }

    private fun isGrantable(amount: Double, pet: Pet): Boolean {
        val grantable = isGrantableAmount(amount)

        if (!grantable) {
            logger.warning("Refused a non-positive xp grant of $amount for pet ${pet.id}")
        }

        return grantable
    }
}

private const val PERCENT = 100.0
