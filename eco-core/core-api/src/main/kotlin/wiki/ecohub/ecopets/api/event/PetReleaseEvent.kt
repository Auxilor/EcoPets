package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a pet is taken from a player: level 0 and no XP. Asynchronous when fired off a server
 * thread, as Bukkit requires.
 */
class PetReleaseEvent(
    /** The player the pet was taken from. */
    val who: OfflinePlayer,
    override val pet: Pet,
    /** Whether the event is fired off a server thread. */
    isAsync: Boolean
) : Event(isAsync), PetEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
