package wiki.ecohub.ecopets.pets.model

/**
 * If [amount] can be granted as pet XP: finite and above zero.
 *
 * Not `abs()`: that turned a misconfigured negative expression into a silent gain.
 */
fun isGrantableAmount(amount: Double): Boolean = amount.isFinite() && amount > 0.0
