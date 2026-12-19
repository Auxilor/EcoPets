package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.OfflinePlayer
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** A player is about to make a pet their active pet. Cancelling keeps the pet they had. */
class PlayerPetActivateEvent(
    /** The player activating the pet. */
    val who: OfflinePlayer,
    override val pet: Pet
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
