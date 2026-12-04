package com.willfp.ecopets.api.event

import com.willfp.ecopets.api.pet.Pet
import org.bukkit.OfflinePlayer
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * A player with an active pet is about to swap to [pet] by command. Cancelling keeps [oldPet]
 * active.
 */
class PlayerPetSwapEvent(
    val who: OfflinePlayer,
    override val pet: Pet,
    val oldPet: Pet?
) : Event(), Cancellable, PetEvent {
    private var cancelled = false

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun isCancelled(): Boolean = cancelled

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
