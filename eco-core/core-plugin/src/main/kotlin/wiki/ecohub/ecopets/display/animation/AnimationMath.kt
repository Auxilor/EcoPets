package wiki.ecohub.ecopets.display.animation

import wiki.ecohub.math.NumberUtils
import kotlin.math.PI

internal const val FULL_CIRCLE = 2 * PI

internal fun smoothStep(value: Double): Double = value * value * (SMOOTH_STEP_CUBIC - 2 * value)

internal fun smootherStep(value: Double): Double =
    value * value * value * (value * (value * SMOOTHER_STEP_QUINTIC - SMOOTHER_STEP_QUARTIC) + SMOOTHER_STEP_CUBIC)

internal fun fastCos(value: Double): Double = NumberUtils.fastSin(value + PI / 2)

/** The signed turn in degrees from [from] to [to], between -180 and 180. */
internal fun shortestAngle(from: Float, to: Float): Float = (to - from + HALF_TURN + FULL_TURN) % FULL_TURN - HALF_TURN

private const val SMOOTH_STEP_CUBIC = 3
private const val SMOOTHER_STEP_CUBIC = 10
private const val SMOOTHER_STEP_QUARTIC = 15
private const val SMOOTHER_STEP_QUINTIC = 6
private const val HALF_TURN = 180f
private const val FULL_TURN = 360f
