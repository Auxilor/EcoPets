package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.game.entity.player.runOwnedIfOnline

/**
 * Deactivates on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.deactivateOtherCommand(services: PetServices) = subcommand(
    name = "deactivate",
    permission = "ecopets.command.deactivateother"
) {
    executes {
        val playerName = argument(0, "needs-player")
        val player = findKnownPlayer(playerName)

        when {
            player == null -> reply("invalid-player", "player" to playerName)
            services.activation.active(player) == null -> reply("no-pet-active", "player" to playerName)
            else -> deactivateFor(services, player, playerName)
        }
    }

    completes {
        if (args.size == 1) playerNames() else emptyList()
    }
}

private fun CommandContext<CommandSender>.deactivateFor(
    services: PetServices,
    player: OfflinePlayer,
    playerName: String
) {
    player.runOwnedIfOnline(plugin) {
        replyWithoutPlaceholders(
            "deactivated-pet",
            "pet" to services.activation.active(player)?.name.orEmpty(),
            "player" to playerName
        )

        services.activation.setActive(player, null)
    }
}
