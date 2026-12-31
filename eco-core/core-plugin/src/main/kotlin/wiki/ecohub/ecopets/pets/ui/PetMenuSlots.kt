package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.pets.integration.PetSettings
import wiki.ecohub.ecopets.pets.model.isToggleCoolingDown
import wiki.ecohub.ecopets.pets.service.ActivationService
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot

/** The pets menu's buttons: pet info, deactivate, withdraw and the show or hide toggle. */
class PetMenuSlots(
    private val plugin: EcoPlugin,
    private val activation: ActivationService,
    private val icons: PetIcons,
    private val settings: PetSettings,
    private val withdrawals: PetWithdrawals,
    private val navigation: PetMenusManager
) {
    private val lastToggles = ConcurrentHashMap<UUID, Long>()

    /** The active pet's info icon; clicking it opens the pet's level menu. */
    fun petInfo(): Slot = slot({ player, _ ->
        activation.active(player)?.let { icons.infoIcon(player, it) } ?: button("gui.pet-info.no-active")
    }) {
        onLeftClick { event, _, _ ->
            val player = event.whoClicked as Player
            activation.active(player)?.let { navigation.openLevels(player, it) }
        }
    }

    fun deactivate(): Slot = slot(
        ItemStackBuilder(Items.lookup(plugin.configYml.getString("gui.deactivate-pet.item")))
            .setDisplayName(plugin.configYml.getString("gui.deactivate-pet.name"))
            .build()
    ) {
        onLeftClick { event, _ ->
            activation.setActive(event.whoClicked as Player, null)
        }
    }

    /** Withdraws the active pet, through the confirm menu when [confirm]. */
    fun withdraw(confirm: Boolean): Slot = slot({ player, _ ->
        ItemStackBuilder(Items.lookup(plugin.configYml.getString("gui.withdraw-pet.item")))
            .setDisplayName(plugin.configYml.getFormattedString("gui.withdraw-pet.name"))
            .addLoreLines {
                val price = activation.active(player)
                    ?.run { egg.withdrawPrice.getDisplay(player) }
                    .orEmpty()
                plugin.configYml.getStrings("gui.withdraw-pet.lore")
                    .map { it.replace(oldValue = "%withdraw_price%", newValue = price) }
            }
            .build()
    }) {
        onLeftClick { event, _ ->
            val player = event.whoClicked as Player
            val pet = activation.active(player)

            if (withdrawals.check(player, pet) && pet != null) {
                if (confirm) {
                    navigation.openWithdrawConfirm(player, pet)
                } else {
                    player.closeInventory()
                    withdrawals.withdraw(player, pet)
                }
            }
        }
    }

    /** Shows or hides the pet's entity, at most once per `gui.toggle.cooldown`. */
    fun toggle(): Slot = slot({ player, _ ->
        button(if (activation.isHidden(player)) "gui.toggle.show-pet" else "gui.toggle.hide-pet")
    }) {
        onLeftClick { event, _ ->
            val player = event.whoClicked as Player
            val now = System.currentTimeMillis()

            val last = lastToggles.put(player.uniqueId, now)

            if (isToggleCoolingDown(last = last, now = now, cooldown = settings.toggleCooldown)) {
                last?.let { lastToggles[player.uniqueId] = it }
            } else {
                activation.setHidden(player, !activation.isHidden(player))
            }
        }
    }

    private fun button(path: String): ItemStack =
        ItemStackBuilder(Items.lookup(plugin.configYml.getString("$path.item")))
            .setDisplayName(plugin.configYml.getFormattedString("$path.name"))
            .addLoreLines(plugin.configYml.getFormattedStrings("$path.lore"))
            .build()
}
