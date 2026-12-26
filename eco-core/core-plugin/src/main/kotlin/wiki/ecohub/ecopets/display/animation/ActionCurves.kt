package wiki.ecohub.ecopets.display.animation

import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.lerp
import kotlin.math.PI

/** How swollen a settling puff still is at [settle], from 0 to 1, with a small wobble. */
internal fun settleWobble(settle: Double): Double =
    1.0 - smootherStep(settle) + NumberUtils.fastSin(PI * PUFF_SETTLE_WAVES * settle) * (1.0 - settle) * PUFF_WOBBLE

/** The yaw a look-around turns to at [progress]: a look one way, a glance back, then forward again. */
internal fun curiousLookYaw(lookDirection: Double, progress: Double): Double {
    val fullLook = lookDirection * MAX_LOOK_YAW
    val backLook = -fullLook * LOOK_BACK_FRACTION

    return when {
        progress < LOOK_TURN_END -> fullLook * smoothStep(progress / LOOK_TURN_END)
        progress < LOOK_HOLD_END -> fullLook
        progress < LOOK_BACK_END ->
            lerp(a = fullLook, b = backLook, t = phase(progress, start = LOOK_HOLD_END, end = LOOK_BACK_END))
        progress < LOOK_RETURN_START -> backLook
        else -> lerp(a = backLook, b = 0.0, t = phase(progress, start = LOOK_RETURN_START, end = 1.0))
    }
}

private fun phase(progress: Double, start: Double, end: Double): Double = smoothStep((progress - start) / (end - start))

private const val PUFF_SETTLE_WAVES = 3
private const val PUFF_WOBBLE = 0.08
private const val MAX_LOOK_YAW = 25.0
private const val LOOK_BACK_FRACTION = 0.4
private const val LOOK_TURN_END = 0.20
private const val LOOK_HOLD_END = 0.58
private const val LOOK_BACK_END = 0.76
private const val LOOK_RETURN_START = 0.86
