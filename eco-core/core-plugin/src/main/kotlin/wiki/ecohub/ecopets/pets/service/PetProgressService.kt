package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.pet.Pet as PetApi
import wiki.ecohub.ecopets.api.progress.PetProgressManager
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' levels and XP in pets, for the API. A pet that is no longer loaded reads as not owned. */
class PetProgressService(
    private val pets: PetService,
    private val store: PetStore,
    private val ownership: OwnershipService,
    private val progress: ProgressService
) : PetProgressManager {
    override fun getLevel(player: OfflinePlayer, pet: PetApi): Int =
        pets.loaded(pet)?.let { store.level(player, it.keys) } ?: 0

    override fun getXp(player: OfflinePlayer, pet: PetApi): Double =
        pets.loaded(pet)?.let { store.xpOf(player, it.keys) } ?: 0.0

    override fun getRequiredXp(player: OfflinePlayer, pet: PetApi): Double =
        pets.loaded(pet)?.let { progress.requiredXp(player, it) } ?: Double.POSITIVE_INFINITY

    override fun getProgress(player: OfflinePlayer, pet: PetApi): Double =
        pets.loaded(pet)?.let { progress.progress(player, it) } ?: 0.0

    override fun giveXp(player: Player, pet: PetApi, xp: Double, withMultipliers: Boolean) {
        pets.loaded(pet)?.let { progress.giveXp(player, it, xp, withMultipliers) }
    }

    override fun reset(player: OfflinePlayer, pet: PetApi): Boolean {
        val loaded = pets.loaded(pet)?.takeIf { ownership.hasPet(player, it) } ?: return false

        progress.reset(player, loaded)

        return true
    }
}
