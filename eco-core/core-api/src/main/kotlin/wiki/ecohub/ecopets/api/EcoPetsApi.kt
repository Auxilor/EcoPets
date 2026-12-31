package wiki.ecohub.ecopets.api

import wiki.ecohub.ecopets.api.activation.PetActivationManager
import wiki.ecohub.ecopets.api.egg.PetEggsManager
import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.api.ownership.PetOwnershipManager
import wiki.ecohub.ecopets.api.pet.PetsManager
import wiki.ecohub.ecopets.api.progress.PetProgressManager
import org.bukkit.Bukkit

/** The EcoPets API, registered with Bukkit's services manager while EcoPets is enabled. */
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

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When EcoPets is not enabled.
         */
        @JvmStatic
        fun get(): EcoPetsApi =
            Bukkit.getServicesManager().load(EcoPetsApi::class.java) ?: error("EcoPets is not enabled")
    }
}
