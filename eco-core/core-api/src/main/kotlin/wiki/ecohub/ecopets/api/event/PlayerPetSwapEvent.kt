package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.OfflinePlayer
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * A player with an active pet is about to swap to [pet] by command. Cancelling keeps [oldPet]
 * active.
 */
class PlayerPetSwapEvent(
    /** The player swapping pets. */
    val who: OfflinePlayer,
    override val pet: Pet,
    /** The pet active before the swap; null when there was none. */
    val oldPet: Pet?
) : Event(), Cancellable, PetEvent {
    private var cancelled = false

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun isCancelled(): Boolean = cancelled

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
