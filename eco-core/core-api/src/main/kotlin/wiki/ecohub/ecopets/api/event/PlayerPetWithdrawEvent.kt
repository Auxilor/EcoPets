package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player is about to withdraw their active pet into a spawn egg. Cancelling keeps the pet. */
class PlayerPetWithdrawEvent(
    who: Player,
    override val pet: Pet
) : PlayerEvent(who), Cancellable, PetEvent {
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
