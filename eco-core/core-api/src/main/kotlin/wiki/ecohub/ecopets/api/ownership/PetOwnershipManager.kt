package wiki.ecohub.ecopets.api.ownership

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.OfflinePlayer

/** Which pets players own. A pet is owned at level 1 or above. */
interface PetOwnershipManager {
    /** If [player] owns [pet]: level 1 or above. */
    fun hasPet(player: OfflinePlayer, pet: Pet): Boolean

    /** The pets [player] owns, highest level first. */
    fun getOwnedPets(player: OfflinePlayer): List<Pet>

    /**
     * Gives [pet] at level 1 as `/ecopets give` does. Fires the adopt event.
     *
     * @return False when the pet was already owned or the adoption was cancelled.
     */
    fun adopt(player: OfflinePlayer, pet: Pet): Boolean

    /**
     * Takes [pet] away as `/ecopets take` does: deactivated if it is an online player's active pet,
     * then level 0 and no XP. Fires the release event.
     *
     * @return False when the pet was not owned.
     */
    fun release(player: OfflinePlayer, pet: Pet): Boolean
}
