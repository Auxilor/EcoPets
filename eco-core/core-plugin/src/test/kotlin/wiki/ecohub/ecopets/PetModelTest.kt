package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.pets.model.EggRedeem
import wiki.ecohub.ecopets.pets.model.WithdrawResult
import wiki.ecohub.ecopets.pets.model.eggRedeem
import wiki.ecohub.ecopets.pets.model.isGrantableAmount
import wiki.ecohub.ecopets.pets.model.isToggleCoolingDown
import wiki.ecohub.ecopets.pets.model.redeemLevel
import wiki.ecohub.ecopets.pets.model.withdrawResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PetModelTest {
    @Test
    fun `only positive amounts grant`() {
        assertTrue(isGrantableAmount(0.5))
        assertFalse(isGrantableAmount(0.0))
        assertFalse(isGrantableAmount(-3.0))
        assertFalse(isGrantableAmount(Double.NaN))
        assertFalse(isGrantableAmount(Double.POSITIVE_INFINITY))
    }

    @Test
    fun `unowned pets always redeem`() {
        assertEquals(EggRedeem.REDEEM, eggRedeem(0, 0.0, 1, 0.0, rejectConflicts = true))
    }

    @Test
    fun `reject policy refuses owned`() {
        assertEquals(EggRedeem.REJECT, eggRedeem(1, 0.0, 9, 0.0, rejectConflicts = true))
    }

    @Test
    fun `upgrades redeem over owned`() {
        assertEquals(EggRedeem.REDEEM, eggRedeem(2, 5.0, 3, 0.0, rejectConflicts = false))
        assertEquals(EggRedeem.REDEEM, eggRedeem(2, 5.0, 2, 6.0, rejectConflicts = false))
        assertEquals(EggRedeem.LOWER, eggRedeem(2, 5.0, 2, 5.0, rejectConflicts = false))
        assertEquals(EggRedeem.LOWER, eggRedeem(3, 0.0, 2, 9.0, rejectConflicts = false))
    }

    @Test
    fun `redeem level is clamped`() {
        assertEquals(1, redeemLevel(eggLevel = 0, maxLevel = 10))
        assertEquals(10, redeemLevel(eggLevel = 50, maxLevel = 10))
        assertEquals(4, redeemLevel(eggLevel = 4, maxLevel = 10))
    }

    @Test
    fun `withdraw checks in order`() {
        val check = { hasActive: Boolean, withdrawable: Boolean, afford: Boolean ->
            withdrawResult(hasActive = hasActive, isWithdrawable = withdrawable) { afford }
        }

        assertEquals(WithdrawResult.NO_ACTIVE, check(false, false, false))
        assertEquals(WithdrawResult.NOT_WITHDRAWABLE, check(true, false, false))
        assertEquals(WithdrawResult.CANNOT_AFFORD, check(true, true, false))
        assertEquals(WithdrawResult.OK, check(true, true, true))
    }

    @Test
    fun `afford is asked only last`() {
        var asked = false

        withdrawResult(hasActive = true, isWithdrawable = false) {
            asked = true
            true
        }

        assertFalse(asked)
    }

    @Test
    fun `toggle cooldown`() {
        assertFalse(isToggleCoolingDown(last = null, now = 1000, cooldown = 500))
        assertTrue(isToggleCoolingDown(last = 800, now = 1000, cooldown = 500))
        assertFalse(isToggleCoolingDown(last = 400, now = 1000, cooldown = 500))
    }
}
