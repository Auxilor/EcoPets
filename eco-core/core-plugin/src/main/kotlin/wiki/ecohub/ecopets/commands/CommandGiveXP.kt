package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned

private const val AMOUNT_ARGUMENT = 2

/**
 * Gives on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.giveXPCommand(services: PetServices) = subcommand(
    name = "givexp",
    permission = "ecopets.command.givexp"
) {
    executes {
        val player = player(0, "needs-player")
        val petId = argument(1, "needs-pet")
        val amountArgument = argument(AMOUNT_ARGUMENT, "needs-amount")

        val pet = services.pets.getPet(petId) ?: fail("invalid-pet")

        if (!services.ownership.hasPet(player, pet)) {
            fail("doesnt-have-pet")
        }

        val amount = amountArgument.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: fail("invalid-amount")

        player.runOwned(plugin) {
            services.progress.giveXp(player, pet, amount)

            replyWithoutPlaceholders(
                "gave-xp",
                "player" to PlayerUtils.getSavedDisplayName(player),
                "xp" to amount.toNiceString(),
                "pet" to pet.name
            )
        }
    }

    completes {
        when (args.lastIndex) {
            0 -> playerNames()
            1 -> services.pets.ids().toList()
            AMOUNT_ARGUMENT -> xpCompletions
            else -> emptyList()
        }
    }
}
