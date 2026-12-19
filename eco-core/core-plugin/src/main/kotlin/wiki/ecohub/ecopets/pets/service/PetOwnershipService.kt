package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.ownership.PetOwnershipManager
import wiki.ecohub.ecopets.api.pet.Pet as PetApi
import org.bukkit.OfflinePlayer

/** Which pets players own, for the API. A pet that is no longer loaded is never owned. */
class PetOwnershipService(
    private val pets: PetService,
    private val ownership: OwnershipService,
    private val activation: ActivationService
) : PetOwnershipManager {
    override fun hasPet(player: OfflinePlayer, pet: PetApi): Boolean =
        pets.loaded(pet)?.let { ownership.hasPet(player, it) } == true

    override fun getOwnedPets(player: OfflinePlayer): List<PetApi> = ownership.owned(player)

    override fun adopt(player: OfflinePlayer, pet: PetApi): Boolean =
        pets.loaded(pet)?.takeUnless { ownership.hasPet(player, it) }?.let { ownership.adopt(player, it) } == true

    override fun release(player: OfflinePlayer, pet: PetApi): Boolean {
        val loaded = pets.loaded(pet)?.takeIf { ownership.hasPet(player, it) } ?: return false

        activation.takeAway(player, loaded)

        return true
    }
}
