package com.willfp.ecopets.api

import com.willfp.ecopets.api.activation.PetActivationManager
import com.willfp.ecopets.api.egg.PetEggsManager
import com.willfp.ecopets.api.menu.PetMenusManager
import com.willfp.ecopets.api.ownership.PetOwnershipManager
import com.willfp.ecopets.api.pet.PetsManager
import com.willfp.ecopets.api.progress.PetProgressManager
import org.bukkit.Bukkit

interface EcoPetsApi {
    /** Every pet. */
    val pets: PetsManager

    /** Which pets players own: `/ecopets give` and `/ecopets take`. */
    val ownership: PetOwnershipManager

    /** Players' active pets: `/pets activate`, `/pets deactivate` and the hide toggle in `/pets`. */
    val activation: PetActivationManager

    /** Players' levels and XP in pets: `/ecopets givexp` and `/ecopets reset`. */
    val progress: PetProgressManager

    /** Spawn eggs: `/ecopets giveegg` and the withdraw button in `/pets`. */
    val eggs: PetEggsManager

    /** Opening the pet menus: `/pets`. */
    val menus: PetMenusManager

    companion object {
        @JvmStatic
        fun get(): EcoPetsApi =
            Bukkit.getServicesManager().load(EcoPetsApi::class.java) ?: error("EcoPets is not enabled")
    }
}
