package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext

internal fun CommandBuilder<Player>.activateCommand(services: PetServices) = playerSubcommand(
    name = "activate",
    permission = "ecopets.command.activate"
) {
    executes {
        val pet = services.pets.getPet(argument(0, "needs-pet"))
            ?.takeIf { services.ownership.hasPet(sender, it) }
            ?: fail("invalid-pet")

        if (services.activation.isActive(sender, pet)) {
            fail("pet-already-active")
        }

        if (services.activation.canActivate(sender, pet)) {
            activate(services, pet)
        } else {
            replyWithoutPlaceholders("cannot-activate-pet", "pet" to pet.name)
        }
    }

    completes {
        if (args.size == 1) services.ownership.owned(sender).map { it.id } else emptyList()
    }
}

private fun CommandContext<Player>.activate(services: PetServices, pet: Pet) {
    if (!services.activation.canSwapTo(sender, pet)) {
        fail("cancelled-swap")
    }

    services.activation.setActive(sender, pet)

    if (services.activation.isActive(sender, pet)) {
        replyWithoutPlaceholders("activated-pet", "pet" to pet.name)
    }
}
