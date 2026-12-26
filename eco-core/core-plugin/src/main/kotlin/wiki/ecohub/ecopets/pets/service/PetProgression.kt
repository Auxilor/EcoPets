package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.core.persistence.PetKeys
import org.bukkit.NamespacedKey
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.modules.progression.curve.LevelProgression
import wiki.ecohub.rules.counter.Counter

/** How a pet levels: its XP curve, the counters that give XP, and where progress is saved. */
class PetProgression(
    val curve: LevelCurve,
    val brokenLevelWarnings: BrokenLevelWarnings,
    val xpGainMethods: List<Counter>,
    val keys: PetKeys,
    val holderKey: (Int) -> NamespacedKey
) {
    /** Progress from [level] with [xp] to the next level, from 0 to 1. */
    fun progress(level: Int, xp: Double): Double = LevelProgression.progressFraction(
        currentXp = xp,
        required = curve.xpToReach(level + 1),
        atMaxLevel = level >= curve.maxLevel
    )
}
