package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot

/** The menu confirming a pet is withdrawn into a spawn egg, from `gui.withdraw-pet.confirm`. */
class WithdrawConfirmMenu(
    private val plugin: EcoPlugin,
    private val withdrawals: PetWithdrawals,
    private val navigation: PetMenusManager
) {
    fun open(player: Player, pet: Pet) {
        val config = plugin.configYml.getSubsection("gui.withdraw-pet.confirm")

        menu(config.getGUIRows()) {
            setTitle(config.getFormattedString("title"))
            setMask(config)

            button(config.getSubsection("confirm")) { clicker ->
                clicker.closeInventory()
                withdrawals.withdraw(clicker, pet)
            }

            button(config.getSubsection("cancel")) { clicker ->
                navigation.openPets(clicker)
            }

            addCustomSlots(config, "")
        }.open(player)
    }

    private fun MenuBuilder.button(config: Config, onClick: (Player) -> Unit) {
        for (location in config.getSlotLocations()) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot(
                    ItemStackBuilder(Items.lookup(config.getString("item")))
                        .setDisplayName(config.getFormattedString("name"))
                        .addLoreLines(config.getFormattedStrings("lore"))
                        .build()
                ) {
                    onLeftClick { event, _ ->
                        val clicker = event.whoClicked as Player
                        PlayableSound.create(config.getSubsection("sound"))?.playTo(clicker)
                        onClick(clicker)
                    }
                }
            )
        }
    }
}
