package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's pet goes back to level 1 with no XP. Asynchronous when fired off a server
 * thread, as Bukkit requires.
 */
@Suppress("F010")
class PlayerPetResetEvent(
    /** The player whose pet was reset. */
    val who: OfflinePlayer,
    override val pet: Pet
) : Event(!Bukkit.isPrimaryThread()), PetEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
