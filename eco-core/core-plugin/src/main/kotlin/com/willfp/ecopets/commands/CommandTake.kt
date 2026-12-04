package com.willfp.ecopets.commands

import com.willfp.ecopets.pets.service.PetServices
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.game.entity.player.runOwnedIfOnline

/**
 * Takes on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.takeCommand(services: PetServices) = subcommand(
    name = "take",
    permission = "ecopets.command.take"
) {
    executes {
        val playerName = argument(0, "needs-player")
        val petId = argument(1, "needs-pet")

        val player = findKnownPlayer(playerName) ?: fail("invalid-player")
        val pet = services.pets.getPet(petId) ?: fail("invalid-pet")

        if (!services.ownership.hasPet(player, pet)) {
            fail("doesnt-have-pet")
        }

        player.runOwnedIfOnline(plugin) {
            val online = player.player

            if (online != null && services.activation.isActive(online, pet)) {
                services.activation.setActive(online, null)
            }

            services.ownership.release(player, pet)

            replyWithoutPlaceholders(
                "took-pet",
                "player" to PlayerUtils.getSavedDisplayName(player),
                "pet" to pet.name
            )
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> Bukkit.getPlayerExact(args[0]).let { player ->
                services.pets.getPets().filter { player == null || services.ownership.hasPet(player, it) }.map { it.id }
            }
            else -> emptyList()
        }
    }
}
