package wiki.ecohub.ecopets.api.egg

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Spawn eggs, which hold a pet with a level and XP and give it when used. */
interface PetEggsManager {
    /** A spawn egg holding [pet], as `/ecopets giveegg` gives; null when the pet has no spawn egg. */
    fun makeEgg(pet: Pet, level: Int = 1, xp: Double = 0.0): ItemStack?

    /** The pet [item] is a spawn egg of; null when it is not one or the pet was removed. */
    fun getPet(item: ItemStack): Pet?

    /** The level [item] holds; 1 when it holds none. */
    fun getLevel(item: ItemStack): Int

    /** The XP [item] holds; 0 when it holds none. */
    fun getXp(item: ItemStack): Double

    /**
     * Withdraws [player]'s active pet into a spawn egg as the withdraw button in `/pets` does:
     * charges the withdraw price, gives the egg and takes the pet away. Fires the withdraw and
     * deactivate events.
     *
     * @return False when nothing was withdrawn.
     */
    fun withdraw(player: Player): Boolean
}
