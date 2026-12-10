package com.willfp.ecopets.commands

import com.willfp.ecopets.api.menu.PetMenusManager
import com.willfp.ecopets.pets.service.PetServices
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
