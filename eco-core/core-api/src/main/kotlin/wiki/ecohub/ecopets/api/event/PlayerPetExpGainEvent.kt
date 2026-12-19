package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * A player is about to gain XP in a pet. Listeners may change [amount] or cancel the gain.
 * [isMultiply] is true when the player's XP multiplier was applied to the amount.
 */
open class PlayerPetExpGainEvent(
    who: Player,
    override val pet: Pet,
    /** The XP to gain. Listeners may change it. */
    var amount: Double,
    /** If the player's XP multiplier was applied to [amount]. */
    val isMultiply: Boolean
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
