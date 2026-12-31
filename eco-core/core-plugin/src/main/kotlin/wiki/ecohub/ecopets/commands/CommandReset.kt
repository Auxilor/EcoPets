package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned

/**
 * Resets on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.resetCommand(services: PetServices) = subcommand(
    name = "reset",
    permission = "ecopets.command.reset"
) {
    executes {
        val player = player(0, "needs-player")
        val petId = argument(1, "needs-pet")

        val pet = services.pets.getPet(petId) ?: fail("invalid-pet")

        if (!services.ownership.hasPet(player, pet)) {
            fail("doesnt-have-pet")
        }

        player.runOwned(plugin) {
            services.progress.reset(player, pet)

            replyWithoutPlaceholders(
                "reset-xp",
                "player" to PlayerUtils.getSavedDisplayName(player),
                "pet" to pet.name
            )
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
