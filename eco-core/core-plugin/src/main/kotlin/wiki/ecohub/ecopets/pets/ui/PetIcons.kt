package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.core.text.replaceEach
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetStore
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.builder.ItemStackBuilder

/** A pet's icons in the pets menu, with its state for the viewing player. */
class PetIcons(
    private val plugin: EcoPlugin,
    private val store: PetStore,
    private val activation: ActivationService,
    private val text: PetText
) {
    /** The pet's icon in the pet area. */
    fun icon(player: Player, pet: Pet): ItemStack {
        val level = store.level(player, pet.keys)
        val lore = if (level == pet.maxLevel) "max-level-lore" else "lore"
        val stateLore = if (activation.isActive(player, pet)) "active-lore" else "not-active-lore"

        return ItemStackBuilder(pet.looks.icon.clone())
            .setDisplayName(name("gui.pet-icon.name", level, pet))
            .addLoreLines {
                text.inject(plugin.configYml.getStrings("gui.pet-icon.$lore"), player, pet) +
                    plugin.configYml.getStrings("gui.pet-icon.$stateLore")
            }
            .build()
    }

    /** The pet info icon, for the player's active pet. */
    fun infoIcon(player: Player, pet: Pet): ItemStack {
        val level = store.level(player, pet.keys)
        val prefix = if (level == pet.maxLevel) "max-level-" else ""

        return ItemStackBuilder(pet.looks.icon.clone())
            .setDisplayName(name("gui.pet-info.active.name", level, pet))
            .addLoreLines { text.inject(plugin.configYml.getStrings("gui.pet-info.active.${prefix}lore"), player, pet) }
            .build()
    }

    private fun name(path: String, level: Int, pet: Pet): String =
        plugin.configYml.getFormattedString(path).replaceEach("%level%" to level.toString(), "%pet%" to pet.name)
}
