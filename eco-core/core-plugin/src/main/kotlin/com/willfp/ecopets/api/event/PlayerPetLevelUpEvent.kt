package com.willfp.ecopets.api.event

import com.willfp.ecopets.pets.Pet
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import wiki.ecohub.modules.progression.LevelUpEvent

class PlayerPetLevelUpEvent(
    who: Player,
    override val pet: Pet,
    val level: Int
) : PlayerEvent(who), PetEvent, LevelUpEvent<Pet> {
    override val levelled: Pet
        get() = pet

    override val newLevel: Int
        get() = level

    override fun getHandlers(): HandlerList {
        return handlerList
    }

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
