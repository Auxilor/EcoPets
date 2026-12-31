package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.pets.service.EggService
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetStore
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.core.price.Prices
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe

/**
 * What each pet adds to eco: its `<pet>_pet_level` price, and its spawn egg as a custom item with
 * its crafting recipe. Unregistered before every reload.
 */
class PetRegistrations(
    private val plugin: EcoPlugin,
    private val store: PetStore,
    private val eggs: EggService
) {
    @Volatile
    private var factories = emptyList<PriceFactory>()

    @Volatile
    private var recipes = emptyList<CraftingRecipe>()

    fun register(pets: List<Pet>) {
        unregisterAll()

        factories = pets.map { PriceFactoryPetLevel(it, store) }.onEach(Prices::registerPriceFactory)
        recipes = pets.mapNotNull { pet -> eggs.make(pet)?.let { egg -> registerEgg(pet, egg) } }
    }

    fun unregisterAll() {
        factories.forEach(Prices::unregisterPriceFactory)
        recipes.forEach(Recipes::unregister)
        factories = emptyList()
        recipes = emptyList()
    }

    private fun registerEgg(pet: Pet, egg: ItemStack): CraftingRecipe? {
        @LookupKey("ecopets:<id>_spawn_egg")
        CustomItem(plugin.namespacedKeyFactory.create("${pet.id}_spawn_egg"), { eggs.petOf(it) == pet }, egg).register()

        val recipe = pet.egg.recipe ?: return null

        return Recipes.createAndRegisterRecipe(
            plugin,
            "${pet.id}_spawn_egg",
            egg,
            recipe.shape,
            recipe.permission,
            recipe.isShapeless
        )
    }
}
