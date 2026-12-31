package wiki.ecohub.ecopets.pets.model

/** What redeeming a spawn egg does for a player who may already own its pet. */
enum class EggRedeem {
    /** The egg is used: the player gets its level and XP. */
    REDEEM,

    /** The player already owns the pet and `pet-egg.redeem-conflict` is `reject`. */
    REJECT,

    /** The player already owns the pet at the egg's level and XP or higher. */
    LOWER
}

/**
 * What redeeming an egg holding [eggLevel] and [eggXp] does for a player at [ownedLevel] and
 * [ownedXp]. An owned pet is only replaced by a higher level, or the same level with more XP, and
 * never when [rejectConflicts].
 */
fun eggRedeem(ownedLevel: Int, ownedXp: Double, eggLevel: Int, eggXp: Double, rejectConflicts: Boolean): EggRedeem {
    val isUpgrade = eggLevel > ownedLevel || eggLevel == ownedLevel && eggXp > ownedXp

    return when {
        ownedLevel <= 0 -> EggRedeem.REDEEM
        rejectConflicts -> EggRedeem.REJECT
        isUpgrade -> EggRedeem.REDEEM
        else -> EggRedeem.LOWER
    }
}

/** The level an egg holding [eggLevel] gives, kept within 1 and [maxLevel]. */
fun redeemLevel(eggLevel: Int, maxLevel: Int): Int = eggLevel.coerceIn(minimumValue = 1, maximumValue = maxLevel)
