package com.willfp.ecopets.commands

import com.willfp.ecopets.api.event.PlayerPetSwapEvent
import com.willfp.ecopets.pets.Pet
import com.willfp.ecopets.pets.activePet
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer

internal val xpCompletions = listOf("10", "100", "1000", "10000")

/**
 * If [player] may swap to [pet]. Calls [PlayerPetSwapEvent] when a pet is already active.
 */
internal fun canSwapTo(player: OfflinePlayer, pet: Pet): Boolean {
    val oldPet = player.activePet ?: return true
    val event = PlayerPetSwapEvent(player, pet, oldPet)
    Bukkit.getPluginManager().callEvent(event)
    return !event.isCancelled
}

