package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.core.text.replaceEach
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.config.Config
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.modules.progression.placeholder.LevelPlaceholders
import wiki.ecohub.modules.progression.placeholder.ProgressionPlaceholders
import wiki.ecohub.modules.progression.placeholder.getStringsForLevel
import java.util.concurrent.ConcurrentHashMap

/** A pet's per-level lore lists and spawn egg text, with its level placeholders filled in. */
class PetLore(private val config: Config) {
    private val levelPlaceholders = LevelPlaceholders(config)
    private val effects = ConcurrentHashMap<Int, List<String>>()
    private val rewards = ConcurrentHashMap<Int, List<String>>()
    private val levelUpMessages = ConcurrentHashMap<Int, List<String>>()

    fun effects(level: Int): List<String> = effects.computeIfAbsent(level) { forLevel("effects-description", it) }

    fun rewards(level: Int): List<String> = rewards.computeIfAbsent(level) { forLevel("rewards-description", it) }

    fun levelUpMessages(level: Int): List<String> =
        levelUpMessages.computeIfAbsent(level) { forLevel("level-up-messages", it) }

    /**
     * A line of a spawn egg's name or lore for an egg holding [level] and [xp]. Egg text also takes
     * a signed offset, as in `%level_+2%`.
     */
    fun egg(text: String, pet: Pet, level: Int, xp: Double): String {
        val filled = text.replaceEach(
            "%pet%" to pet.name,
            "%description%" to pet.description,
            "%current_xp%" to xp.toNiceString()
        )

        return levelPlaceholders.format(
            ProgressionPlaceholders.inject(text = filled, type = "level", value = level),
            level
        )
    }

    private fun forLevel(path: String, level: Int): List<String> =
        config.getStringsForLevel(path, level).map { levelPlaceholders.format(it, level) }
}
