package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetLevelUpEvent
import wiki.ecohub.ecopets.pets.service.PetService
import wiki.ecohub.ecopets.pets.service.PetStore
import wiki.ecohub.ecopets.pets.service.PetXpGainEvent
import wiki.ecohub.ecopets.pets.service.ProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.progression.level.LevelledKind
import wiki.ecohub.rules.counter.Accumulator

/**
 * Pets as a levelled kind: `has_pet_level`, `level_up_pet`, `gain_pet_xp`, `give_pet_xp` and
 * `pet_xp_multiplier`.
 */
class PetLevelling(
    private val pets: PetService,
    private val store: PetStore,
    private val progress: ProgressService
) : LevelledKind<Pet>(
    name = "pet",
    plural = "pets",
    levelUpEvent = PetLevelUpEvent::class.java,
    xpGainEvent = PetXpGainEvent::class.java
) {
    override fun get(id: String): Pet? = pets.getPet(id)

    override fun all(): Collection<Pet> = pets.getPets()

    override fun levelOf(player: Player, levelled: Pet): Int = store.level(player, levelled.keys)

    override fun giveXp(player: Player, levelled: Pet, amount: Double) {
        progress.giveXp(player, levelled, amount)
    }

    /** Gives [pet] the XP from its XP gain methods, for players who [can gain][canGain] it. */
    fun accumulatorFor(plugin: EcoPlugin, pet: Pet, canGain: (Player) -> Boolean): Accumulator =
        xpAccumulator(plugin, canGain = canGain) { player, xp -> giveXp(player, pet, xp) }
}
