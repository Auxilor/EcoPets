package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.display.DisplaySettings
import wiki.ecohub.ecopets.display.PetMotion
import wiki.ecohub.ecopets.display.animation.ActionShape
import wiki.ecohub.ecopets.display.animation.PetAction
import wiki.ecohub.ecopets.display.animation.PetAnimation
import wiki.ecohub.ecopets.display.animation.Reposition
import wiki.ecohub.ecopets.display.animation.motion
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.math.PI
import kotlin.math.hypot

class PetAnimationTest {
    private val settings = DisplaySettings(xOffset = 0.75, zOffset = 0.75)
    private val arc = Reposition(radius = hypot(x = 0.75, y = 0.75), angleFrom = PI / 4, angleTo = -PI / 4)
    private val shape = ActionShape(
        strength = 1.0,
        lookDirection = -1.0,
        side = 1.0,
        sideFrom = 1.0,
        reposition = arc
    )
    private val movingActions = PetAction.entries.filter { it != PetAction.IDLE }

    private fun PetAction.poseAt(progress: Double): PetMotion = motion(shape, progress, settings)

    @Test
    fun `actions start at rest`() {
        movingActions.forEach { action ->
            val start = action.poseAt(0.0)
            assertEquals(settings.xOffset, start.sideways, TOLERANCE, "$action sideways")
            assertEquals(-settings.zOffset, start.forward, TOLERANCE, "$action forward")
        }
    }

    @Test
    fun `actions end where they should`() {
        movingActions.forEach { action ->
            val side = if (action == PetAction.REPOSITION) -settings.xOffset else settings.xOffset
            val end = action.poseAt(1.0)
            assertEquals(side, end.sideways, TOLERANCE, "$action sideways")
            assertEquals(-settings.zOffset, end.forward, TOLERANCE, "$action forward")
        }
    }

    @Test
    fun `actions move in the middle`() {
        movingActions.forEach { action ->
            assertNotEquals(action.poseAt(0.0), action.poseAt(0.3), "$action does not move")
        }
    }

    @Test
    fun `spins are full turns`() {
        assertEquals(360f, PetAction.BACKFLIP.poseAt(1.0).pitch, SPIN_TOLERANCE)
        assertEquals(-360f, PetAction.PIROUETTE.poseAt(1.0).yaw, SPIN_TOLERANCE)
        assertEquals(-360f, PetAction.BARREL_ROLL.poseAt(1.0).roll, SPIN_TOLERANCE)
    }

    @Test
    fun `idle only bobs`() {
        assertEquals(PetMotion(vertical = 0.2, sideways = 0.75, forward = -0.75), PetAction.IDLE.poseAt(0.2))
    }

    @Test
    fun `pets play then rest`() {
        val poses = posesOf(PetAnimation(UUID(1L, 2L), chancePerSecond = 1.0), settings)

        assertTrue(poses.any { it.roll != 0f })
        assertTrue(poses.any { it.sideways < 0.0 })
        assertTrue(PetMotion(sideways = settings.xOffset, forward = -settings.zOffset) in poses)
    }

    @Test
    fun `no spins without rotation`() {
        val still = settings.copy(rotation = false, xOffset = 0.0)
        val poses = posesOf(PetAnimation(UUID(3L, 4L), chancePerSecond = 0.9), still)

        assertTrue(poses.any { it.roll != 0f })
        assertTrue(poses.none { it.yaw > HALF_TURN || it.yaw < -HALF_TURN })
    }

    @Test
    fun `no chance means only bobbing`() {
        val poses = posesOf(PetAnimation(UUID(5L, 6L), chancePerSecond = 0.0), settings)

        assertTrue(poses.all { it.roll == 0f && it.yaw == 0f })
        assertTrue(poses.any { it.vertical != 0.0 })
    }

    private fun posesOf(animation: PetAnimation, settings: DisplaySettings): List<PetMotion> =
        (0L..TICKS).map { animation.getMotion(it, settings) }
}

private const val TOLERANCE = 0.01
private const val SPIN_TOLERANCE = 0.5f
private const val HALF_TURN = 180f
private const val TICKS = 12_000L
