package wiki.ecohub.ecopets.display

import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.entity.ArmorStand
import org.bukkit.entity.Entity
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.Player
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Where a pet sits beside [player]: at standing eye height whatever their pose, eased against the
 * sneak and swim height changes, then moved sideways and back by the configured offsets unless
 * [includeHorizontalOffset] is false.
 */
internal fun anchorLocation(
    player: Player,
    tracked: TrackedPet?,
    settings: DisplaySettings,
    includeHorizontalOffset: Boolean = true
): Location {
    val target = targetYOffset(player)
    val smoothed = tracked?.let { pet ->
        pet.smoothYOffset = lerp(a = pet.smoothYOffset, b = target, t = Y_OFFSET_EASE)
        pet.smoothYOffset
    } ?: target
    val location = player.location.add(0.0, DEFAULT_EYE_HEIGHT + smoothed, 0.0)

    if (includeHorizontalOffset) {
        addLocalOffset(location, sideways = settings.xOffset, forward = -settings.zOffset)
    }

    return location
}

/** How far below standing eye height the player's eyes are, inverted and kept within half a block. */
internal fun targetYOffset(player: Player): Double =
    (player.location.y + DEFAULT_EYE_HEIGHT - player.eyeLocation.y)
        .coerceIn(minimumValue = -MAX_Y_OFFSET, maximumValue = MAX_Y_OFFSET)

/** Moves [location] [sideways] and [forward] relative to the way it faces. */
internal fun addLocalOffset(location: Location, sideways: Double, forward: Double) {
    if (sideways == 0.0 && forward == 0.0) {
        return
    }

    val yaw = Math.toRadians(location.yaw.toDouble())
    val sinYaw = sin(yaw)
    val cosYaw = cos(yaw)

    location.add(-cosYaw * sideways - sinYaw * forward, 0.0, -sinYaw * sideways + cosYaw * forward)
}

/**
 * The height above [entity]'s location that its model is visually centred at, so trails are drawn
 * through the middle of the pet rather than at its feet.
 */
internal fun trailAnchorY(entity: Entity, pet: Pet, settings: DisplaySettings): Double = when {
    entity is ItemDisplay && pet.looks.isPlayerHead -> PLAYER_HEAD_VISUAL_CENTER_Y * settings.baseScale
    entity is ArmorStand -> SMALL_ARMOR_STAND_HEAD_Y * settings.baseScale
    else -> 0.0
}

/**
 * Scales and turns [display] to [motion], unless it is already posed that way. A player head hangs
 * below the display's origin, so its visual centre is held still while it turns and scales.
 */
internal fun applyTransformation(
    display: ItemDisplay,
    tracked: TrackedPet,
    motion: PetMotion,
    settings: DisplaySettings
) {
    if (isPosed(tracked, motion)) {
        return
    }

    val transformation = display.transformation
    val scale = settings.baseScale

    transformation.scale.set(
        (scale * motion.scaleXZ).toFloat(),
        (scale * motion.scaleY).toFloat(),
        (scale * motion.scaleXZ).toFloat()
    )

    val rotation = transformation.leftRotation.rotationXYZ(
        Math.toRadians(motion.pitch.toDouble()).toFloat(),
        0f,
        Math.toRadians(motion.roll.toDouble()).toFloat()
    )

    if (tracked.pet.looks.isPlayerHead) {
        val restingCenterY = PLAYER_HEAD_VISUAL_CENTER_Y * scale.toFloat()
        val scaledCenterY = PLAYER_HEAD_VISUAL_CENTER_Y * transformation.scale.y
        rotation.transform(0f, scaledCenterY, 0f, transformation.translation)
        transformation.translation.set(
            -transformation.translation.x,
            restingCenterY - transformation.translation.y,
            -transformation.translation.z
        )
    } else {
        transformation.translation.zero()
    }

    display.transformation = transformation
    display.interpolationDelay = 0
    tracked.appliedScaleXZ = motion.scaleXZ
    tracked.appliedScaleY = motion.scaleY
    tracked.appliedPitch = motion.pitch
    tracked.appliedRoll = motion.roll
}

/** The bob of pets without playful animations, when `pet-entity.bobbing` is on. */
internal fun legacyBob(tick: Long, settings: DisplaySettings): Double = if (settings.bobbing) {
    NumberUtils.fastSin(tick.toDouble() / (2 * PI) * LEGACY_BOB_SPEED) * settings.bobbingIntensity
} else {
    0.0
}

private fun isPosed(tracked: TrackedPet, motion: PetMotion): Boolean {
    val scaled = abs(tracked.appliedScaleXZ - motion.scaleXZ) < SCALE_EPSILON &&
        abs(tracked.appliedScaleY - motion.scaleY) < SCALE_EPSILON
    val turned = abs(tracked.appliedPitch - motion.pitch) < ANGLE_EPSILON &&
        abs(tracked.appliedRoll - motion.roll) < ANGLE_EPSILON

    return scaled && turned
}

private const val DEFAULT_EYE_HEIGHT = 1.62
private const val LEGACY_BOB_SPEED = 0.5
private const val MAX_Y_OFFSET = 0.5
private const val Y_OFFSET_EASE = 0.15
private const val PLAYER_HEAD_VISUAL_CENTER_Y = -0.25f
private const val SMALL_ARMOR_STAND_HEAD_Y = 0.75
private const val SCALE_EPSILON = 0.001
private const val ANGLE_EPSILON = 0.1f
