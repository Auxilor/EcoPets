package wiki.ecohub.ecopets.api.progress

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' levels and XP in pets. */
interface PetProgressManager {
    /** 0 while not owned. */
    fun getLevel(player: OfflinePlayer, pet: Pet): Int

    /** The XP towards the next level. */
    fun getXp(player: OfflinePlayer, pet: Pet): Double

    /** The XP the next level needs; infinite at the max level. */
    fun getRequiredXp(player: OfflinePlayer, pet: Pet): Double

    /** Progress to the next level, from 0 to 1. */
    fun getProgress(player: OfflinePlayer, pet: Pet): Double

    /**
     * Gives XP in a pet the player owns, as `/ecopets givexp` does: with their XP multiplier unless
     * [withMultipliers] is false. Fires the XP gain and level up events.
     */
    fun giveXp(player: Player, pet: Pet, xp: Double, withMultipliers: Boolean = true)

    /**
     * Level 1 with no XP, as `/ecopets reset` does. Fires the reset event.
     *
     * @return False when the pet was not owned.
     */
    fun reset(player: OfflinePlayer, pet: Pet): Boolean
}
