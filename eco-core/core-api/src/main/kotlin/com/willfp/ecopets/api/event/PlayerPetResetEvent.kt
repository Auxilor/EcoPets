package com.willfp.ecopets.api.event

import com.willfp.ecopets.api.pet.Pet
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
    val who: OfflinePlayer,
    override val pet: Pet
) : Event(!Bukkit.isPrimaryThread()), PetEvent {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
