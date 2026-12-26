package wiki.ecohub.ecopets.api.activation

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' active pets. A player has at most one. */
interface PetActivationManager {
    /** Null when no pet is active. */
    fun getActivePet(player: OfflinePlayer): Pet?

    /** If [pet] is [player]'s active pet. */
    fun isActive(player: OfflinePlayer, pet: Pet): Boolean

    /** If [player] meets [pet]'s `activate-conditions`. */
    fun canActivate(player: Player, pet: Pet): Boolean

    /**
     * Makes an owned [pet] active as `/pets activate` does, without the `activate-conditions` check.
     * Fires the swap event when another pet is active, then the activate event.
     *
     * @return If the pet is active afterwards.
     */
    fun activate(player: OfflinePlayer, pet: Pet): Boolean

    /**
     * Deactivates the active pet as `/pets deactivate` does. Fires the deactivate event.
     *
     * @return If no pet is active afterwards.
     */
    fun deactivate(player: OfflinePlayer): Boolean

    /** If [player] hid their pet's entity with the toggle in `/pets`. */
    fun isHidden(player: OfflinePlayer): Boolean

    /** Hides or shows [player]'s pet entity, as the toggle in `/pets` does. */
    fun setHidden(player: OfflinePlayer, hidden: Boolean)
}
