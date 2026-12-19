package wiki.ecohub.ecopets.display.animation

import wiki.ecohub.ecopets.display.DisplaySettings
import wiki.ecohub.ecopets.display.PetMotion
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The playful animations an item display pet picks between. Tuning is fixed on purpose: only
 * enabling them and their chance are configurable.
 */
enum class PetAction(val durationTicks: Long) {
    IDLE(durationTicks = 1L),
    SWAY(durationTicks = 40L),
    PUFF(durationTicks = 32L),
    ORBIT(durationTicks = 44L),
    LOOK_AROUND(durationTicks = 44L),
    BACKFLIP(durationTicks = 25L),
    PIROUETTE(durationTicks = 22L),
    BARREL_ROLL(durationTicks = 23L),
    REPOSITION(durationTicks = 44L)
}

/** The pose this action gives at [progress], from 0 to 1. */
fun PetAction.motion(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion = when (this) {
    PetAction.IDLE -> settings.motion(shape, vertical = progress)
    PetAction.SWAY -> sway(shape, progress, settings)
    PetAction.PUFF -> puff(shape, progress, settings)
    PetAction.ORBIT -> orbit(shape, progress, settings)
    PetAction.LOOK_AROUND -> lookAround(shape, progress, settings)
    PetAction.BACKFLIP -> backflip(shape, progress, settings)
    PetAction.PIROUETTE -> pirouette(shape, progress, settings)
    PetAction.BARREL_ROLL -> barrelRoll(shape, progress, settings)
    PetAction.REPOSITION -> reposition(shape, progress)
}

/** A pose at the pet's resting place on [shape]'s side, moved and turned by the arguments. */
@Suppress("LongParameterList")
internal fun DisplaySettings.motion(
    shape: ActionShape,
    vertical: Double = 0.0,
    sidewaysOffset: Double = 0.0,
    forwardOffset: Double = 0.0,
    yaw: Float = 0f,
    pitch: Float = 0f,
    roll: Float = 0f,
    scaleXZ: Double = 1.0,
    scaleY: Double = 1.0
): PetMotion = PetMotion(
    vertical = vertical,
    sideways = shape.side * xOffset + sidewaysOffset,
    forward = -zOffset + forwardOffset,
    yaw = yaw,
    pitch = pitch,
    roll = roll,
    scaleXZ = scaleXZ,
    scaleY = scaleY
)

private fun sway(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion {
    val strength = shape.strength
    val envelope = NumberUtils.fastSin(PI * progress)
    val wave = NumberUtils.fastSin(FULL_CIRCLE * progress) * envelope

    return settings.motion(
        shape,
        sidewaysOffset = wave * 0.14 * strength,
        forwardOffset = (fastCos(FULL_CIRCLE * progress) - 1.0) * envelope * 0.05 * strength,
        yaw = (wave * 25.0 * 0.18 * strength).toFloat(),
        pitch = (NumberUtils.fastSin(FULL_CIRCLE * 2 * progress) * envelope * 3.0 * strength).toFloat(),
        roll = (-wave * 9.0 * strength).toFloat()
    )
}

private fun puff(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion {
    val amount = when {
        progress < 0.25 -> smootherStep(progress / 0.25)
        progress < 0.62 -> 1.0
        else -> settleWobble((progress - 0.62) / 0.38)
    }

    return settings.motion(
        shape,
        pitch = (NumberUtils.fastSin(FULL_CIRCLE * 2 * progress) * (1.0 - progress) * 1.5).toFloat(),
        roll = (NumberUtils.fastSin(FULL_CIRCLE * PUFF_ROLL_WAVES * progress) * (1.0 - progress) * 2.0).toFloat(),
        scaleXZ = 1.0 + amount * 0.10 * shape.strength,
        scaleY = 1.0 + amount * 0.10 * 0.85 * shape.strength
    )
}

private fun orbit(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion {
    val strength = shape.strength
    val envelopeSin = NumberUtils.fastSin(PI * progress)
    val envelope = envelopeSin * envelopeSin
    val angle = shape.lookDirection * FULL_CIRCLE * progress

    return settings.motion(
        shape,
        vertical = NumberUtils.fastSin(angle * 2) * envelope * 0.035 * 0.35 * strength,
        sidewaysOffset = NumberUtils.fastSin(angle) * envelope * 0.16 * strength,
        forwardOffset = (fastCos(angle) - 1.0) * envelope * 0.16 * 0.55 * strength,
        yaw = (NumberUtils.fastSin(angle) * envelope * 25.0 * 0.18 * strength).toFloat(),
        pitch = (NumberUtils.fastSin(angle) * envelope * 8.0 * 0.25 * strength).toFloat(),
        roll = (-fastCos(angle) * envelope * 8.0 * shape.lookDirection * strength).toFloat()
    )
}

private fun lookAround(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion {
    val lookYaw = curiousLookYaw(shape.lookDirection, progress)
    val envelope = NumberUtils.fastSin(PI * progress)

    return settings.motion(
        shape,
        yaw = lookYaw.toFloat(),
        pitch = (NumberUtils.fastSin(FULL_CIRCLE * progress) * envelope * 3.0).toFloat(),
        roll = (-lookYaw * 0.10).toFloat()
    )
}

private fun backflip(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion {
    val arc = NumberUtils.fastSin(PI * progress)
    val contact = when {
        progress < 0.16 -> NumberUtils.fastSin(PI * progress / 0.16)
        progress > 0.84 -> NumberUtils.fastSin(PI * (progress - 0.84) / 0.16)
        else -> 0.0
    }

    return settings.motion(
        shape,
        vertical = arc * 0.10 * shape.strength,
        forwardOffset = -arc * 0.04 * shape.strength,
        pitch = (-360.0 * smootherStep(progress) * shape.lookDirection).toFloat(),
        roll = (NumberUtils.fastSin(FULL_CIRCLE * progress) * 2.0).toFloat(),
        scaleXZ = 1.0 + contact * 0.10 * 0.5,
        scaleY = 1.0 - contact * 0.10 + arc * 0.025
    )
}

private fun pirouette(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion {
    val envelope = NumberUtils.fastSin(PI * progress)

    return settings.motion(
        shape,
        yaw = (360.0 * smootherStep(progress) * shape.lookDirection).toFloat(),
        pitch = (envelope * 2.0).toFloat(),
        roll = (-envelope * shape.lookDirection * 4.0).toFloat(),
        scaleXZ = 1.0 + envelope * 0.025,
        scaleY = 1.0 - envelope * 0.035
    )
}

private fun barrelRoll(shape: ActionShape, progress: Double, settings: DisplaySettings): PetMotion {
    val envelope = NumberUtils.fastSin(PI * progress)

    return settings.motion(
        shape,
        vertical = NumberUtils.fastSin(FULL_CIRCLE * progress) * 0.015,
        yaw = (NumberUtils.fastSin(FULL_CIRCLE * progress) * 4.0).toFloat(),
        pitch = (envelope * 3.0).toFloat(),
        roll = (360.0 * smootherStep(progress) * shape.lookDirection).toFloat()
    )
}

private fun reposition(shape: ActionShape, progress: Double): PetMotion {
    val strength = shape.strength
    val arc = shape.reposition
    val angle = lerp(a = arc.angleFrom, b = arc.angleTo, t = smootherStep(progress))
    val envelope = NumberUtils.fastSin(PI * progress)

    return PetMotion(
        sideways = sin(angle) * arc.radius,
        forward = -cos(angle) * arc.radius,
        yaw = (-shape.sideFrom * envelope * 25.0 * 0.28 * strength).toFloat(),
        pitch = (NumberUtils.fastSin(FULL_CIRCLE * progress) * envelope * 2.5 * strength).toFloat(),
        roll = (-shape.sideFrom * envelope * 9.0 * strength).toFloat(),
        scaleXZ = 1.0,
        scaleY = 1.0
    )
}

private const val PUFF_ROLL_WAVES = 3
