package com.willfp.ecopets.api.event

import com.willfp.ecopets.pets.Pet
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import wiki.ecohub.modules.progression.XpGainEvent

class PlayerPetExpGainEvent(
    who: Player,
    override val pet: Pet,
    var amount: Double,
    val isMultiply: Boolean
) : PlayerEvent(who), Cancellable, PetEvent, XpGainEvent<Pet> {
    override val levelled: Pet
        get() = pet

    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }

    private var cancelled = false

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun isCancelled(): Boolean {
        return cancelled
    }

    override fun getHandlers(): HandlerList {
        return handlerList
    }

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
