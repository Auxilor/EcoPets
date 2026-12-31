package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoPetsCommand(services: PetServices) =
    command(name = "ecopets", permission = "ecopets.command.ecopets") {
        reloadSubcommand(
            "ecopets.command.reload",
            "count" to { services.pets.getPets().size }
        )
        giveCommand(services)
        takeCommand(services)
        giveEggCommand(services)
        giveXPCommand(services)
        resetCommand(services)
        giveCurrentXPCommand(services)
        activateOtherCommand(services)
        deactivateOtherCommand(services)
    }
