package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetStore
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max

/** `<pet>_pet_level` prices, paid in levels of [pet]. */
@LookupKey("<pet>_pet_level", description = "Levels of a pet, such as `tiger_pet_level`.")
class PriceFactoryPetLevel(
    private val pet: Pet,
    private val store: PetStore
) : PriceFactory {
    override fun getNames() = listOf("${pet.id}_pet_level")

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price =
        PricePetLevel(baseContext) { function.get(it) }

    private inner class PricePetLevel(
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        override fun canAfford(player: Player, multiplier: Double): Boolean =
            store.level(player, pet.keys) >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            val remaining = store.level(player, pet.keys) - getValue(player, multiplier).toInt()
            store.setLevel(player, pet.keys, max(a = 0, b = remaining))
        }

        override fun giveTo(player: Player, multiplier: Double) {
            store.setLevel(player, pet.keys, store.level(player, pet.keys) + getValue(player, multiplier).toInt())
        }

        override fun getValue(player: Player, multiplier: Double): Double =
            function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }

        override fun getIdentifier(): String = "ecopets:${pet.id}_pet_level"
    }
}
