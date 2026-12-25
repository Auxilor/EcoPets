package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.api.event.PlayerPetExpGainEvent
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.PetService
import wiki.ecohub.ecopets.pets.service.PetStore
import wiki.ecohub.ecopets.pets.service.ProgressService
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.experiencebar.ExperienceBarDisplay
import wiki.ecohub.ui.display.experiencebar.LevelExperienceBar
import wiki.ecohub.ui.display.experiencebar.LevelExperienceSource

/** The active pet on the vanilla experience bar, from config.yml's `exp-bar`. */
class PetExperienceBar(
    private val plugin: EcoPlugin,
    private val pets: PetService,
    private val activation: ActivationService,
    private val store: PetStore,
    private val progress: ProgressService
) : Listener, LevelExperienceSource {
    private val bar = LevelExperienceBar(plugin, this)

    override val fixedKey: String?
        get() = null

    override val isLastRemembered: Boolean
        get() = false

    /** Reads `exp-bar` again. */
    fun reload() {
        bar.reload()
    }

    /**
     * The bar is shown a tick later, because this runs before the XP is added. XP for a pet that is
     * not active must not end the display of the active one.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onGain(event: PlayerPetExpGainEvent) {
        val player = event.player
        val id = event.pet.id

        plugin.scheduler.onEntity(player).run {
            if (activation.active(player)?.id == id) {
                bar.onGain(player, id)
            }
        }
    }

    override fun exists(id: String): Boolean = pets.getPet(id) != null

    override fun display(player: Player, id: String): ExperienceBarDisplay? {
        val pet = pets.getPet(id)
            ?.takeIf { activation.isActive(player, it) && !plugin.isDisabledIn(player.world) }
            ?: return null

        return ExperienceBarDisplay.create(progress.progress(player, pet).toFloat(), store.level(player, pet.keys))
    }

    override fun permanentId(player: Player, lastGained: String?): String? = activation.active(player)?.id
}
