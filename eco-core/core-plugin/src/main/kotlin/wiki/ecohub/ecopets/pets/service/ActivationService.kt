package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.event.PlayerPetActivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetDeactivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetSwapEvent
import wiki.ecohub.ecopets.core.event.EventDispatcher
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.SimpleProvidedHolder

/** Each player's one active pet, and if its entity is hidden. */
class ActivationService(
    private val pets: PetService,
    private val store: PetStore,
    private val ownership: OwnershipService,
    private val events: EventDispatcher
) {
    /** [player]'s active pet; null when none is active or it was removed. */
    fun active(player: OfflinePlayer): Pet? = pets.getPet(store.activeId(player))

    fun isActive(player: OfflinePlayer, pet: Pet): Boolean = active(player) == pet

    /** The effects holder for [player]'s active pet at their level in it. */
    fun activeLevel(player: OfflinePlayer): PetLevel? =
        active(player)?.let { it.getLevel(store.level(player, it.keys)) }

    /**
     * Makes [pet] the active pet, or deactivates with null. Fires [PlayerPetActivateEvent] or
     * [PlayerPetDeactivateEvent]; does nothing for a pet the player does not own, or one they no
     * longer own once the event has run.
     */
    fun setActive(player: OfflinePlayer, pet: Pet?) {
        if (pet == null) {
            if (events.dispatch(PlayerPetDeactivateEvent(player))) {
                store.setActiveId(player, "")
            }
            return
        }

        if (ownership.hasPet(player, pet) && events.dispatch(PlayerPetActivateEvent(player, pet))) {
            store.setActiveId(player, pet.id)
        }
    }

    /** If [player] meets [pet]'s `activate-conditions`, at their level in it. */
    fun canActivate(player: Player, pet: Pet): Boolean {
        val conditions = pet.effects.activateConditions

        return conditions.isEmpty() ||
            conditions.areMet(player.toDispatcher(), SimpleProvidedHolder(pet.getLevel(store.level(player, pet.keys))))
    }

    /**
     * If [player] may swap to [pet] by command. Fires [PlayerPetSwapEvent] when a pet is already
     * active.
     */
    fun canSwapTo(player: OfflinePlayer, pet: Pet): Boolean {
        val old = active(player) ?: return true

        return events.dispatch(PlayerPetSwapEvent(player, pet, old))
    }

    /** If [player] has hidden their pet's entity. */
    /** Takes [pet] away, deactivating it first when it is an online player's active pet. */
    fun takeAway(player: OfflinePlayer, pet: Pet) {
        player.player?.takeIf { isActive(it, pet) }?.let { setActive(it, null) }
        ownership.release(player, pet)
    }

    fun isHidden(player: OfflinePlayer): Boolean = store.isHidden(player)

    fun setHidden(player: OfflinePlayer, hidden: Boolean) {
        store.setHidden(player, hidden)
    }
}
