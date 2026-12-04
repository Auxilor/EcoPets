package com.willfp.ecopets.api.event

import com.willfp.ecopets.api.pet.Pet
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player's pet reached [level]. Fired once for every level crossed. */
open class PlayerPetLevelUpEvent(
    who: Player,
    override val pet: Pet,
    val level: Int
) : PlayerEvent(who), PetEvent {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
