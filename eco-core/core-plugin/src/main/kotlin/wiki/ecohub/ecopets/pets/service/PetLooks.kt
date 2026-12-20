package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.pets.integration.PetLore
import org.bukkit.inventory.ItemStack

/** How a pet is shown: in menus, and as the entity that follows its owner. */
class PetLooks(
    val description: String,
    val icon: ItemStack,
    val entityTexture: String,
    val trail: PetTrail?,
    val lore: PetLore,
    val levelTitle: String? = null
) {
    /** If the entity is a player head, from a texture with no `<type>:` prefix. */
    val isPlayerHead: Boolean
        get() = !entityTexture.contains(":")
}
