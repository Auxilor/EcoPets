package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.activation.PetActivationManager
import wiki.ecohub.ecopets.api.pet.Pet as PetApi
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' active pets, for the API. A pet that is no longer loaded is never active. */
class PetActivationService(
    private val pets: PetService,
    private val ownership: OwnershipService,
    private val activation: ActivationService
) : PetActivationManager {
    override fun getActivePet(player: OfflinePlayer): PetApi? = activation.active(player)

    override fun isActive(player: OfflinePlayer, pet: PetApi): Boolean =
        pets.loaded(pet)?.let { activation.isActive(player, it) } == true

    override fun canActivate(player: Player, pet: PetApi): Boolean =
        pets.loaded(pet)?.let { activation.canActivate(player, it) } == true

    override fun activate(player: OfflinePlayer, pet: PetApi): Boolean {
        val loaded = pets.loaded(pet)?.takeIf { ownership.hasPet(player, it) } ?: return false

        if (!activation.isActive(player, loaded) && activation.canSwapTo(player, loaded)) {
            activation.setActive(player, loaded)
        }

        return activation.isActive(player, loaded)
    }

    override fun deactivate(player: OfflinePlayer): Boolean {
        activation.setActive(player, null)

        return activation.active(player) == null
    }

    override fun isHidden(player: OfflinePlayer): Boolean = activation.isHidden(player)

    override fun setHidden(player: OfflinePlayer, hidden: Boolean) {
        activation.setHidden(player, hidden)
    }
}
