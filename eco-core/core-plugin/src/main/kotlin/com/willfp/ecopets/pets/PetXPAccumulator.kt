package com.willfp.ecopets.pets

import com.willfp.ecopets.plugin
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.XpMultipliers
import wiki.ecohub.rules.counter.Accumulator

class PetXPAccumulator(
    private val pet: Pet
) : Accumulator {
    override fun accept(player: Player, count: Double) {
        if (plugin.isDisabledIn(player.world)) {
            return
        }

        if (player.activePet != pet) {
            return
        }

        player.givePetExperience(pet, count)
    }
}

/** This player's pet XP multiplier from permissions. */
val Player.petExperienceMultiplier: Double
    get() = XpMultipliers.multiplierOf(this, plugin)
