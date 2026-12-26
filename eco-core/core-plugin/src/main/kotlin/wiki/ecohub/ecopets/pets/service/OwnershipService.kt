package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecopets.api.event.PetAdoptEvent
import wiki.ecohub.ecopets.api.event.PetReleaseEvent
import wiki.ecohub.ecopets.core.event.EventDispatcher
import wiki.ecohub.ecopets.pets.model.redeemLevel
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer

/** Which pets players own: a pet is owned at level 1 or above. */
class OwnershipService(
    private val pets: PetService,
    private val store: PetStore,
    private val events: EventDispatcher
) {
    fun hasPet(player: OfflinePlayer, pet: Pet): Boolean = store.level(player, pet.keys) > 0

    /** The pets [player] owns, highest level first. */
    fun owned(player: OfflinePlayer): List<Pet> = pets.getPets()
        .sortedByDescending { store.level(player, it.keys) }
        .filter { hasPet(player, it) }

    /**
     * Gives [pet] at level 1, firing [PetAdoptEvent].
     *
     * @return False when the adoption was cancelled.
     */
    fun adopt(player: OfflinePlayer, pet: Pet): Boolean {
        if (!events.dispatch(PetAdoptEvent(player, pet))) {
            return false
        }

        store.setLevel(player, pet.keys, 1)
        return true
    }

    /** Takes [pet] away: level 0 and no XP, then fires [PetReleaseEvent]. */
    fun release(player: OfflinePlayer, pet: Pet) {
        store.setXp(player, pet.keys, 0.0)
        store.setLevel(player, pet.keys, 0)
        events.dispatch(PetReleaseEvent(player, pet, isAsync = !Bukkit.getServer().isTickThread()))
    }

    /** Sets [pet] to what a spawn egg holds, the level kept within 1 and the max level. */
    fun redeem(player: OfflinePlayer, pet: Pet, level: Int, xp: Double) {
        store.setLevel(player, pet.keys, redeemLevel(eggLevel = level, maxLevel = pet.maxLevel))
        store.setXp(player, pet.keys, xp)
    }
}
