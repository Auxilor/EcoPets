package wiki.ecohub.ecopets.pets.model

/** The outcome of withdrawing a player's active pet into a spawn egg. */
enum class WithdrawResult {
    OK,

    /** The player has no active pet, or it changed before the withdrawal went through. */
    NO_ACTIVE,

    /** The pet is not `spawn-egg.withdrawable`, or has no spawn egg. */
    NOT_WITHDRAWABLE,

    /** The player cannot pay `spawn-egg.withdraw-price`. */
    CANNOT_AFFORD,

    /** Deactivating the pet was cancelled, or its egg could not be made. Nothing is sent. */
    CANCELLED
}

/** If the active pet can be withdrawn, checked in this order; [canAfford] is only asked last. */
fun withdrawResult(hasActive: Boolean, isWithdrawable: Boolean, canAfford: () -> Boolean): WithdrawResult = when {
    !hasActive -> WithdrawResult.NO_ACTIVE
    !isWithdrawable -> WithdrawResult.NOT_WITHDRAWABLE
    !canAfford() -> WithdrawResult.CANNOT_AFFORD
    else -> WithdrawResult.OK
}
