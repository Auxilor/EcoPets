package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.core.text.replaceEach
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetStore
import wiki.ecohub.ecopets.pets.service.ProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.modules.progression.placeholder.ProgressionPlaceholders
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.ui.text.formatEco

/** Fills a pet's placeholders into lore and messages. */
class PetText(
    private val plugin: EcoPlugin,
    private val store: PetStore,
    private val progress: ProgressService
) {
    /**
     * [lore] with [pet]'s placeholders for [player], at [forceLevel] or the player's level. Lines
     * holding a list placeholder (`%effects%`, `%rewards%`, `%level_up_messages%`) become that list,
     * indented by the line's spaces.
     */
    fun inject(lore: List<String>, player: Player, pet: Pet, forceLevel: Int? = null): List<String> {
        val currentLevel = store.level(player, pet.keys)
        val level = forceLevel ?: currentLevel

        return lore
            .map { line ->
                ProgressionPlaceholders.inject(
                    text = line.replaceEach(
                        "%percentage_progress%" to progress.percentage(player, pet).toNiceString(),
                        "%current_xp%" to store.xpOf(player, pet.keys).toNiceString(),
                        "%required_xp%" to pet.progression.curve.formatXpToReach(currentLevel + 1, plugin),
                        "%description%" to pet.description,
                        "%pet%" to pet.name
                    ),
                    type = "level",
                    value = level
                )
            }
            .flatMap { expand(it, pet, level) }
            .formatEco(player)
    }

    private fun expand(line: String, pet: Pet, level: Int): List<String> {
        val lore = pet.looks.lore
        val lines = when {
            line.contains("%effects%") -> lore.effects(level)
            line.contains("%rewards%") -> lore.rewards(level)
            line.contains("%level_up_messages%") -> lore.levelUpMessages(level)
            else -> return listOf(line)
        }
        val indent = " ".repeat(line.count { it == ' ' })

        return lines.map { indent + it }
    }
}
