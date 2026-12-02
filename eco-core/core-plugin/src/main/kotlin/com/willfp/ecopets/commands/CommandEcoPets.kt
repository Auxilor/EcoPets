package com.willfp.ecopets.commands

import com.willfp.ecopets.EcoPetsPlugin
import com.willfp.ecopets.pets.Pets
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoPetsPlugin.ecoPetsCommand() = command(name = "ecopets", permission = "ecopets.command.ecopets") {
    reloadSubcommand(
        "ecopets.command.reload",
        "count" to { Pets.values().size }
    )
    giveCommand()
    takeCommand()
    giveEggCommand()
    giveXPCommand()
    resetCommand()
    giveCurrentXPCommand()
    activateOtherCommand()
    deactivateOtherCommand()
}
