package com.willfp.ecopets.pets

import com.willfp.eco.core.experience.ExperienceBarDisplay
import com.willfp.eco.core.experience.LevelExperienceBar
import com.willfp.eco.core.experience.LevelExperienceSource
import com.willfp.ecopets.api.event.PlayerPetExpGainEvent
import com.willfp.ecopets.plugin
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

object PetExperienceBar : Listener {
    private val bar = LevelExperienceBar(plugin, PetExperienceSource)

    internal fun reload() = bar.reload()

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerPetExpGainEvent) {
        val player = event.player

        plugin.scheduler.on(player).run { bar.onGain(player, event.pet.id) }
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
