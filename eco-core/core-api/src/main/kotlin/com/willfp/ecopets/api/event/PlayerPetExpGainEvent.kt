package com.willfp.ecopets.api.event

import com.willfp.ecopets.api.pet.Pet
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
    var amount: Double,
    val isMultiply: Boolean
) : PlayerEvent(who), Cancellable, PetEvent {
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
