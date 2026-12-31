package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned

/**
 * Gives on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.giveCurrentXPCommand(services: PetServices) = subcommand(
    name = "givecurrentxp",
    permission = "ecopets.command.givecurrentxp"
) {
    executes {
        val player = player(0, "needs-player")
        val amountArgument = argument(1, "needs-amount")

        val pet = services.activation.active(player) ?: fail("no-pet")

        if (!services.ownership.hasPet(player, pet)) {
            fail("doesnt-have-pet")
        }

        val amount = amountArgument.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: fail("invalid-amount")

        player.runOwned(plugin) {
            services.progress.giveXp(player, pet, amount)

            replyWithoutPlaceholders(
                "gave-current-xp",
                "player" to PlayerUtils.getSavedDisplayName(player),
                "xp" to amount.toNiceString()
            )
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> xpCompletions
            else -> emptyList()
        }
    }
}
