package wiki.ecohub.ecopets.display

import wiki.ecohub.ecopets.display.animation.PetAnimation
import wiki.ecohub.ecopets.display.animation.shortestAngle
import wiki.ecohub.ecopets.display.entity.PetEntity
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.entity.Entity
import kotlin.math.abs

/** A spawned pet entity and what was last sent for it, so unchanged moves are not sent again. */
class TrackedPet(
    val entity: Entity,
    val pet: Pet,
    val petEntity: PetEntity,
    var smoothYOffset: Double,
    val animation: PetAnimation?
) {
    var lastHologramUpdate = -1L
    var appliedScaleXZ = 1.0
    var appliedScaleY = 1.0
    var appliedPitch = 0f
    var appliedRoll = 0f
    private var lastOwnerX = Double.NaN
    private var lastOwnerZ = Double.NaN
    private var lastOwnerMoveTick = -OWNER_MOVING_GRACE_TICKS - 1
    private var lastSentX = Double.NaN
    private var lastSentY = Double.NaN
    private var lastSentZ = Double.NaN
    private var lastSentYaw = Float.NaN

    /** If [location] moved far enough from the last one sent to be sent; records it when so. */
    fun shouldTeleport(location: Location): Boolean {
        val changed = lastSentX.isNaN() ||
            squaredDistance(fromX = lastSentX, fromY = lastSentY, fromZ = lastSentZ, location = location) >
            MIN_TELEPORT_SQUARED_DISTANCE

        if (changed) {
            lastSentX = location.x
            lastSentY = location.y
            lastSentZ = location.z
        }

        return changed
    }

    /** If the owner moved sideways within the last few ticks, so brief stops do not flicker the animation. */
    fun isOwnerMoving(location: Location, tick: Long): Boolean {
        if (!lastOwnerX.isNaN() && horizontalSquaredDistance(location) > OWNER_MOVING_SQUARED_DISTANCE) {
            lastOwnerMoveTick = tick
        }

        lastOwnerX = location.x
        lastOwnerZ = location.z

        return tick - lastOwnerMoveTick <= OWNER_MOVING_GRACE_TICKS
    }

    /** If [yaw] turned far enough from the last one sent to be sent; records it when so. */
    fun shouldRotate(yaw: Float): Boolean {
        if (lastSentYaw.isNaN() || abs(shortestAngle(from = lastSentYaw, to = yaw)) > MIN_ROTATION) {
            lastSentYaw = yaw
            return true
        }

        return false
    }

    fun recordYaw(yaw: Float) {
        lastSentYaw = yaw
    }

    private fun horizontalSquaredDistance(location: Location): Double {
        val x = location.x - lastOwnerX
        val z = location.z - lastOwnerZ

        return x * x + z * z
    }

    private fun squaredDistance(fromX: Double, fromY: Double, fromZ: Double, location: Location): Double {
        val x = location.x - fromX
        val y = location.y - fromY
        val z = location.z - fromZ

        return x * x + y * y + z * z
    }
}

private const val OWNER_MOVING_SQUARED_DISTANCE = 0.0004
private const val OWNER_MOVING_GRACE_TICKS = 5L
private const val MIN_TELEPORT_SQUARED_DISTANCE = 0.000025
private const val MIN_ROTATION = 0.15f
