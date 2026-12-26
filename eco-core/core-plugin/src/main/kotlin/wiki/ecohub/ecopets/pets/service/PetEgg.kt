package wiki.ecohub.ecopets.pets.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice

/** A pet's spawn egg: the item it is made from, its text, its recipe, and withdrawing into it. */
class PetEgg(
    /** Cloned at load, before the egg is registered as a custom item, so eggs never pick up its lore. */
    val baseItem: ItemStack?,
    val name: String?,
    val lore: List<String>,
    val isWithdrawable: Boolean,
    val recipe: EggRecipe?,
    withdrawPrice: () -> ConfiguredPrice
) {
    /** Read when first used, so it can name the price types every pet adds. */
    val withdrawPrice: ConfiguredPrice by lazy(withdrawPrice)
}
