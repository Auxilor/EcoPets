package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.component.PagedAreaComponent
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.SlotArea
import wiki.ecohub.ui.text.StringUtils

/** The pets menu's pet area: every owned pet, highest level first. Clicking one activates it. */
class PetAreaComponent(
    area: SlotArea,
    private val plugin: EcoPlugin,
    private val ownership: OwnershipService,
    private val activation: ActivationService,
    private val icons: PetIcons
) : PagedAreaComponent<Pet>(area) {
    override fun getEntries(player: Player, menu: Menu): List<Pet> = ownership.owned(player)

    override fun getEntrySlot(player: Player, menu: Menu, entry: Pet): Slot =
        slot({ viewer, _ -> icons.icon(viewer, entry) }) {
            onLeftClick { event, _, _ ->
                select(event.whoClicked as Player, entry)
            }
        }

    override fun getEmptySlot(player: Player, menu: Menu): Slot = slot(ItemStack(Material.AIR))

    private fun select(player: Player, pet: Pet) {
        val isActive = activation.isActive(player, pet)

        if (!isActive && !activation.canActivate(player, pet)) {
            player.sendMessage(
                plugin.langYml.getMessage("cannot-activate-pet", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace(oldValue = "%pet%", newValue = pet.name)
            )
            return
        }

        if (!isActive) {
            activation.setActive(player, pet)
        }

        PlayableSound.create(plugin.configYml.getSubsection("gui.pet-icon.click"))?.playTo(player)
    }
}
