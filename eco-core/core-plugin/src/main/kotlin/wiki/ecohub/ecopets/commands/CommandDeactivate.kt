package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<Player>.deactivateCommand(services: PetServices) = playerSubcommand(
    name = "deactivate",
    permission = "ecopets.command.deactivate"
) {
    executes {
        val pet = services.activation.active(sender) ?: fail("no-pet-active")

        replyWithoutPlaceholders("deactivated-pet", "pet" to pet.name)

        services.activation.setActive(sender, null)
    }
}
