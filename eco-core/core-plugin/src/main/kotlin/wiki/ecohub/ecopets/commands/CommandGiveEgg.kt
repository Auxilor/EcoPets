package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned

private const val LEVEL_ARGUMENT = 2

private const val XP_ARGUMENT = 3

private val levelCompletions = listOf("1", "10", "50")

private val eggXpSteps = listOf(10.0, 50.0, 100.0, 10_000.0)

/**
 * Gives on the player's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.giveEggCommand(services: PetServices) = subcommand(
    name = "giveegg",
    permission = "ecopets.command.giveegg"
) {
    executes {
        val player = player(0, "needs-player")
        val petId = argument(1, "needs-pet")

        val pet = services.pets.getPet(petId) ?: fail("invalid-pet")

        val level = intOrDefault(index = LEVEL_ARGUMENT, default = 1)
        val xp = args.getOrNull(XP_ARGUMENT)?.toDoubleOrNull() ?: 0.0

        if (level !in 1..pet.maxLevel) {
            fail("invalid-level")
        }

        if (!xp.isFinite() || xp < 0.0) {
            fail("invalid-xp")
        }

        val egg = services.eggs.make(pet, level, xp) ?: fail("invalid-pet")

        player.runOwned(plugin) {
            player.giveOrDrop(egg)

            replyWithoutPlaceholders(
                "gave-pet-egg",
                "player" to PlayerUtils.getSavedDisplayName(player),
                "pet" to pet.name
            )
        }
    }

    completes {
        giveEggCompletions(services)
    }
}

private fun CommandContext<CommandSender>.giveEggCompletions(services: PetServices): List<String> =
    when (args.lastIndex) {
        0 -> playerNames()
        1 -> services.pets.ids().toList()
        LEVEL_ARGUMENT -> levelCompletions + (services.pets.getPet(args[1])?.maxLevel ?: 1).toString()
        XP_ARGUMENT -> eggXpCompletions(services)
        else -> emptyList()
    }

private fun CommandContext<CommandSender>.eggXpCompletions(services: PetServices): List<String> {
    val level = args[LEVEL_ARGUMENT].toIntOrNull() ?: 1
    val maxXp = services.pets.getPet(args[1])
        ?.run { progression.curve.xpToReach(level).takeIf { it.isFinite() } }
        ?: return eggXpSteps.map { it.toNiceString() }

    return (eggXpSteps.filter { it < maxXp } + maxXp).map { it.toNiceString() }
}
