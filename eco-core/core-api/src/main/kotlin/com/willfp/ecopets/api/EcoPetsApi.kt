package com.willfp.ecopets.api

import com.willfp.ecopets.api.pet.PetsManager
import org.bukkit.Bukkit

interface EcoPetsApi {
    /** Every pet. */
    val pets: PetsManager

    companion object {
        @JvmStatic
        fun get(): EcoPetsApi =
            Bukkit.getServicesManager().load(EcoPetsApi::class.java) ?: error("EcoPets is not enabled")
    }
}
