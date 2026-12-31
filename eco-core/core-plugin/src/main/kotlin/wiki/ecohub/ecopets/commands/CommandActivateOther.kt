package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.game.entity.player.runOwnedIfOnline

/**
 * Activates on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.activateOtherCommand(services: PetServices) = subcommand(
    name = "activate",
    permission = "ecopets.command.activateother"
) {
    executes {
        val playerName = argument(0, "needs-player")
        val pet = services.pets.getPet(argument(1, "needs-pet"))
        val player = findKnownPlayer(playerName)

        when {
            player == null -> reply("invalid-player", "player" to playerName)
            pet == null -> reply("invalid-pet", "player" to playerName)
            !services.ownership.hasPet(player, pet) -> reply("doesnt-have-pet", "player" to playerName)
            services.activation.isActive(player, pet) -> reply("pet-already-active", "player" to playerName)
            else -> activateFor(services, player, pet, playerName)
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

private fun CommandContext<CommandSender>.activateFor(
    services: PetServices,
    player: OfflinePlayer,
    pet: Pet,
    playerName: String
) {
    player.runOwnedIfOnline(plugin) {
        if (!services.activation.canSwapTo(player, pet)) {
            reply("cancelled-swap-other")
        } else {
            services.activation.setActive(player, pet)

            if (services.activation.isActive(player, pet)) {
                replyWithoutPlaceholders("activated-pet", "pet" to pet.name, "player" to playerName)
            }
        }
    }
}
