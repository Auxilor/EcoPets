package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.game.entity.player.runOwnedIfOnline

/**
 * Gives on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.giveCommand(services: PetServices) = subcommand(
    name = "give",
    permission = "ecopets.command.give"
) {
    executes {
        val playerName = argument(0, "needs-player")
        val petId = argument(1, "needs-pet")

        val player = findKnownPlayer(playerName) ?: fail("invalid-player")
        val pet = services.pets.getPet(petId) ?: fail("invalid-pet")

        if (services.ownership.hasPet(player, pet)) {
            fail("already-has-pet")
        }

        player.runOwnedIfOnline(plugin) {
            if (services.ownership.adopt(player, pet)) {
                replyWithoutPlaceholders(
                    "gave-pet",
                    "player" to PlayerUtils.getSavedDisplayName(player),
                    "pet" to pet.name
                )
            } else {
                reply("cancelled-adoption")
            }
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.pets.ids().toList()
            else -> emptyList()
        }
    }
}
