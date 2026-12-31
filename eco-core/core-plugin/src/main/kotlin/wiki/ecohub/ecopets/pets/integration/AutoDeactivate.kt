package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.core.lifecycle.Tickable
import wiki.ecohub.ecopets.pets.service.ActivationService
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.text.StringUtils

/**
 * With `auto-deactivate-on-condition-fail`, deactivates each online player's pet once a second when
 * they no longer meet its `activate-conditions`.
 */
class AutoDeactivate(
    private val plugin: EcoPlugin,
    private val activation: ActivationService,
    private val settings: PetSettings
) : Tickable {
    override val tickInterval: Long = TICKS_PER_SECOND

    override fun tick() {
        if (!settings.autoDeactivate) {
            return
        }

        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(plugin) { deactivateIfUnmet(player) }
        }
    }

    private fun deactivateIfUnmet(player: Player) {
        val pet = activation.active(player)

        if (!player.isOnline || pet == null) {
            return
        }

        if (!activation.canActivate(player, pet)) {
            activation.setActive(player, null)
        }

        if (activation.active(player) == null) {
            player.sendMessage(
                plugin.langYml.getMessage("pet-auto-deactivated", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace(oldValue = "%pet%", newValue = pet.name)
            )
        }
    }
}

private const val TICKS_PER_SECOND = 20L
