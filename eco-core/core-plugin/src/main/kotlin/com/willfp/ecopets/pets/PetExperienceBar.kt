package com.willfp.ecopets.pets

import com.willfp.eco.core.experience.ExperienceBarDisplay
import com.willfp.eco.core.experience.LevelExperienceBar
import com.willfp.eco.core.experience.LevelExperienceSource
import com.willfp.ecopets.plugin
import org.bukkit.entity.Player

internal object PetExperienceBar {
    private val bar = LevelExperienceBar(plugin, PetExperienceSource)

    fun reload() = bar.reload()

    /**
     * XP for a pet that isn't active must not end the active pet's display.
     */
    fun onGain(player: Player, pet: Pet) {
        plugin.scheduler.on(player).run {
            if (player.activePet == pet) {
                bar.onGain(player, pet.id)
            }
        }
    }
}

private object PetExperienceSource : LevelExperienceSource {
    override val fixedKey = null

    override val remembersLast = false

    override fun exists(id: String) = Pets.getByID(id) != null

    override fun display(player: Player, id: String): ExperienceBarDisplay? {
        val pet = Pets.getByID(id)
            ?.takeIf { player.activePet == it && !plugin.isDisabledIn(player.world) }
            ?: return null

        return ExperienceBarDisplay(player.getPetProgress(pet).toFloat(), player.getPetLevel(pet))
    }

    override fun permanentId(player: Player, lastGained: String?) = player.activePet?.id
}
