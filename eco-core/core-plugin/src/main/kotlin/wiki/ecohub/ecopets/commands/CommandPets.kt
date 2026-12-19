package wiki.ecohub.ecopets.commands

import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.petsCommand(services: PetServices, navigation: PetMenusManager) =
    playerCommand(name = "pets", permission = "ecopets.command.pets") {
        activateCommand(services)
        deactivateCommand(services)

        executes {
            navigation.openPets(sender)
        }
    }
