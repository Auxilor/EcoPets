package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.pets.model.WithdrawResult
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.WithdrawService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.StringUtils

/** Withdrawing from the menus, telling the player how it went. */
class PetWithdrawals(
    private val plugin: EcoPlugin,
    private val withdrawals: WithdrawService
) {
    /**
     * If [pet], the player's active pet, can be withdrawn now; when it cannot, the player is told
     * why.
     */
    fun check(player: Player, pet: Pet?): Boolean {
        val result = withdrawals.check(player, pet)

        notify(player, pet, result)

        return result == WithdrawResult.OK
    }

    fun withdraw(player: Player, pet: Pet) {
        val result = withdrawals.withdraw(player, pet)

        if (result == WithdrawResult.OK) {
            player.sendMessage(
                plugin.langYml.getMessage("pet-withdrawn", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace(oldValue = "%pet%", newValue = pet.name)
            )
        } else {
            notify(player, pet, result)
        }
    }

    private fun notify(player: Player, pet: Pet?, result: WithdrawResult) {
        when (result) {
            WithdrawResult.NO_ACTIVE -> player.sendMessage(plugin.langYml.getMessage("no-active-pet-to-withdraw"))
            WithdrawResult.NOT_WITHDRAWABLE -> player.sendMessage(plugin.langYml.getMessage("pet-not-withdrawable"))
            WithdrawResult.CANNOT_AFFORD -> player.sendMessage(
                plugin.langYml.getMessage("cannot-afford-withdraw", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace(
                        oldValue = "%price%",
                        newValue = pet?.run { egg.withdrawPrice.getDisplay(player) }.orEmpty()
                    )
            )
            WithdrawResult.OK, WithdrawResult.CANCELLED -> Unit
        }
    }
}
