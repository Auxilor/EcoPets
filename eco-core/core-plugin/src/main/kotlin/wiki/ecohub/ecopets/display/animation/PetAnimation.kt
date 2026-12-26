package wiki.ecohub.ecopets.display.animation

import wiki.ecohub.ecopets.display.DisplaySettings
import wiki.ecohub.ecopets.display.PetMotion
import wiki.ecohub.math.NumberUtils
import java.util.SplittableRandom
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.ln1p
import kotlin.math.roundToLong

/**
 * One item display pet's playful animations: idle bobbing, and an action now and then at
 * [chancePerSecond]. Seeded from the owner, so each player's pet moves the same way every time.
 */
class PetAnimation(
    uuid: UUID,
    private val chancePerSecond: Double
) {
    private val random = SplittableRandom(uuid.mostSignificantBits xor uuid.leastSignificantBits)
    private var action = PetAction.IDLE
    private var lastAction = PetAction.IDLE
    private var actionStartedAt = 0L
    private var actionDuration = 1L
    private var nextActionAt = Long.MIN_VALUE
    private var side = 1.0
    private var sideFrom = 1.0
    private var sideTo = 1.0
    private var lookDirection = 1.0
    private var actionStrength = 1.0
    private var reposition = Reposition(0.0, 0.0, 0.0)
    private var idleStartedAt = Long.MIN_VALUE
    private var previousIdleBob = 0.0
    private var facingYaw = Float.NaN
    private var idleFacingOffset = 0.0
    private var nextFacingChangeAt = Long.MIN_VALUE

    private val shape: ActionShape
        get() = ActionShape(actionStrength, lookDirection, side, sideFrom, reposition)

    /** The pose at [currentTick], starting or finishing an action when it is time. */
    fun getMotion(currentTick: Long, settings: DisplaySettings): PetMotion = when {
        action == PetAction.IDLE -> idleMotion(currentTick, settings)
        currentTick - actionStartedAt >= actionDuration -> finishAction(currentTick, settings)
        else -> actionMotion(currentTick, settings)
    }

    /** The yaw the pet faces: behind the owner, drifting a little now and then, plus [actionYaw]. */
    fun getFacingYaw(playerYaw: Float, currentTick: Long, actionYaw: Float): Float {
        if (nextFacingChangeAt == Long.MIN_VALUE || currentTick >= nextFacingChangeAt) {
            idleFacingOffset = (random.nextDouble() * 2.0 - 1.0) * MAX_FACING_DRIFT
            nextFacingChangeAt = currentTick +
                randomDelay(minimum = MIN_FACING_DELAY, configuredMaximum = MAX_FACING_DELAY)
        }

        val target = playerYaw + ITEM_DISPLAY_YAW_OFFSET + idleFacingOffset.toFloat()

        facingYaw = if (facingYaw.isNaN()) {
            target
        } else {
            facingYaw + shortestAngle(from = facingYaw, to = target) * FACING_EASE
        }

        return facingYaw + actionYaw
    }

    private fun idleMotion(currentTick: Long, settings: DisplaySettings): PetMotion {
        val idleBob = idleBob(currentTick, settings)

        if (nextActionAt == Long.MIN_VALUE) {
            scheduleNextAction(currentTick)
        }

        val crossedNeutral = idleBob == 0.0 || previousIdleBob == 0.0 || idleBob * previousIdleBob < 0.0
        previousIdleBob = idleBob

        if (currentTick < nextActionAt || !crossedNeutral) {
            return settings.restingAt(shape).copy(vertical = idleBob)
        }

        startAction(currentTick, settings)

        return actionMotion(currentTick, settings)
    }

    private fun finishAction(currentTick: Long, settings: DisplaySettings): PetMotion {
        if (action == PetAction.REPOSITION) {
            side = sideTo
        }
        action = PetAction.IDLE
        idleStartedAt = currentTick
        previousIdleBob = 0.0
        scheduleNextAction(currentTick)

        return settings.restingAt(shape)
    }

    private fun actionMotion(currentTick: Long, settings: DisplaySettings): PetMotion {
        val progress = ((currentTick - actionStartedAt).toDouble() / actionDuration)
            .coerceIn(minimumValue = 0.0, maximumValue = 1.0)

        return action.motion(shape, progress, settings)
    }

    private fun idleBob(currentTick: Long, settings: DisplaySettings): Double {
        if (!settings.bobbing) {
            return 0.0
        }

        if (idleStartedAt == Long.MIN_VALUE) {
            idleStartedAt = currentTick - random.nextInt(IDLE_PERIOD.toInt())
        }

        return NumberUtils.fastSin((currentTick - idleStartedAt).toDouble() / IDLE_PERIOD * FULL_CIRCLE) *
            settings.bobbingIntensity
    }

    private fun startAction(currentTick: Long, settings: DisplaySettings) {
        action = pickAction(settings.rotation).takeIf { it != lastAction } ?: pickAction(settings.rotation)
        lastAction = action
        actionStrength = MIN_STRENGTH + random.nextDouble() * STRENGTH_RANGE
        actionStartedAt = currentTick
        actionDuration = (action.durationTicks * (MIN_DURATION_SCALE + random.nextDouble() * DURATION_RANGE))
            .roundToLong()
            .coerceAtLeast(1L)
        lookDirection = if (side > 0.0) -1.0 else 1.0

        if (action == PetAction.REPOSITION) {
            sideFrom = side
            sideTo = -side
            reposition = repositionArc(settings)
        }
    }

    private fun repositionArc(settings: DisplaySettings): Reposition {
        val sideAngle = atan2(y = settings.xOffset, x = settings.zOffset)
        val angleFrom = sideFrom * sideAngle

        return Reposition(
            radius = hypot(x = settings.xOffset, y = settings.zOffset),
            angleFrom = angleFrom,
            angleTo = if (settings.xOffset == 0.0) angleFrom else sideTo * sideAngle
        )
    }

    private fun pickAction(rotation: Boolean): PetAction {
        val action = actionRolls[random.nextInt(actionRolls.size)]

        return if (rotation) action else action.withoutRotation()
    }

    private fun scheduleNextAction(currentTick: Long) {
        nextActionAt = when {
            chancePerSecond <= 0.0 -> Long.MAX_VALUE
            chancePerSecond >= 1.0 -> currentTick + TICKS_PER_SECOND
            else -> currentTick + (failedSeconds(random.nextDouble(), chancePerSecond) + 1L) * TICKS_PER_SECOND
        }
    }

    private fun randomDelay(minimum: Long, configuredMaximum: Long): Long {
        val maximum = configuredMaximum.coerceAtLeast(minimum)
        val range = (maximum - minimum + 1).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

        return minimum + random.nextInt(range)
    }
}

private val actionRolls = listOf(
    PetAction.SWAY,
    PetAction.SWAY,
    PetAction.SWAY,
    PetAction.PUFF,
    PetAction.PUFF,
    PetAction.ORBIT,
    PetAction.ORBIT,
    PetAction.LOOK_AROUND,
    PetAction.REPOSITION,
    PetAction.REPOSITION,
    PetAction.BACKFLIP,
    PetAction.PIROUETTE,
    PetAction.BARREL_ROLL
)

private fun PetAction.withoutRotation(): PetAction = when (this) {
    PetAction.LOOK_AROUND -> PetAction.REPOSITION
    PetAction.PIROUETTE -> PetAction.BARREL_ROLL
    PetAction.IDLE,
    PetAction.SWAY,
    PetAction.PUFF,
    PetAction.ORBIT,
    PetAction.BACKFLIP,
    PetAction.BARREL_ROLL,
    PetAction.REPOSITION -> this
}

private fun failedSeconds(roll: Double, chancePerSecond: Double): Long =
    (ln1p(-roll) / ln1p(-chancePerSecond))
        .toLong()
        .coerceAtMost(Int.MAX_VALUE.toLong() - 1L)

/** An item display's model faces away from its yaw, so it is turned round to face the owner's way. */
internal const val ITEM_DISPLAY_YAW_OFFSET = 180f

private const val TICKS_PER_SECOND = 20L
private const val IDLE_PERIOD = 64.0
private const val MIN_STRENGTH = 0.85
private const val STRENGTH_RANGE = 0.30
private const val MIN_DURATION_SCALE = 0.90
private const val DURATION_RANGE = 0.20
private const val MAX_FACING_DRIFT = 32.0
private const val MIN_FACING_DELAY = 60L
private const val MAX_FACING_DELAY = 140L
private const val FACING_EASE = 0.12f
