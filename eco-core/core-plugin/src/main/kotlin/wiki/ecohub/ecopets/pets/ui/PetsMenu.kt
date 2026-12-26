package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.pets.integration.PetSettings
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.addPagedArea
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.getSlotArea

/** The pets menu `/pets` opens. Rebuilt on reload. */
class PetsMenu(
    private val plugin: EcoPlugin,
    private val ownership: OwnershipService,
    private val activation: ActivationService,
    private val icons: PetIcons,
    private val slots: PetMenuSlots,
    private val settings: PetSettings
) {
    @Volatile
    private var menu: Menu? = null

    fun rebuild() {
        menu = build()
    }

    fun open(player: Player) {
        menu?.open(player)
    }

    private fun build(): Menu {
        val config = plugin.configYml
        val pageChangeSound = PlayableSound.create(config.getSubsection("gui.page-change-sound"))
        val withdrawEnabled = settings.withdrawEnabled
        val confirm = settings.withdrawConfirm

        return menu(config.getGUIRows("gui")) {
            setTitle(plugin.langYml.getString("menu.title"))
            setMask(config, "gui")

            onRender { player, menu ->
                menu.setState(player, "ecopets", true)
            }

            addPagedArea(PetAreaComponent(config.getSlotArea("gui.pet-area"), plugin, ownership, activation, icons))

            addPageChanger(config, "gui.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
            addPageChanger(config, "gui.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            setSlots("gui.pet-info", slots::petInfo)
            addComponent(closeButton(config.getSubsection("gui.close")))
            setSlots("gui.deactivate-pet", slots::deactivate)

            if (withdrawEnabled) {
                setSlots("gui.withdraw-pet") { slots.withdraw(confirm) }
            }

            setSlots("gui.toggle", slots::toggle)
            addCustomSlots(config, "gui")
        }
    }

    private fun MenuBuilder.setSlots(path: String, slot: () -> Slot) {
        for (location in plugin.configYml.getSlotLocations(path)) {
            setSlot(row = location.row, column = location.column, slot = slot())
        }
    }
}
