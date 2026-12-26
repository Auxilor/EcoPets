package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player's pet reached [level]. Fired once for every level crossed. */
open class PlayerPetLevelUpEvent(
    who: Player,
    override val pet: Pet,
    /** The level reached. */
    val level: Int
) : PlayerEvent(who), PetEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
