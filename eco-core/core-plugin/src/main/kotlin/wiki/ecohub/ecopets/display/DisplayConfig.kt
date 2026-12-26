package wiki.ecohub.ecopets.display

import wiki.ecohub.ecopets.display.entity.DEFAULT_PET_SCALE
import wiki.ecohub.ecopets.display.entity.MAX_PET_SCALE
import wiki.ecohub.ecopets.display.entity.MIN_PET_SCALE
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.logging.Logger

/** The config.yml `pet-entity` values the display reads. */
class DisplayConfig(private val plugin: EcoPlugin) {
    /** `pet-entity.enabled`: with it off, no pet entities are spawned. */
    val isEnabled: Boolean
        get() = plugin.configYml.getBool("pet-entity.enabled")

    /** `pet-entity.item-display.enabled`: pets are item displays instead of armor stands. */
    val isItemDisplay: Boolean
        get() = plugin.configYml.getBool("pet-entity.item-display.enabled")

    /** `pet-entity.item-display.teleport-duration`, in ticks. */
    val teleportDuration: Int
        get() = plugin.configYml.getInt("pet-entity.item-display.teleport-duration", DEFAULT_SMOOTHING_TICKS)

    /** `pet-entity.scale`, unchecked. */
    val scale: Double
        get() = plugin.configYml.getDouble("pet-entity.scale")

    val logger: Logger
        get() = plugin.logger

    /** Every setting the display reads each tick. */
    fun snapshot(): DisplaySettings {
        val config = plugin.configYml

        return DisplaySettings(
            showHologram = config.getBool("pet-entity.show-hologram"),
            hologramName = config.getString("pet-entity.name"),
            xOffset = config.getDoubleOrNull("pet-entity.location-x-offset")
                ?: config.getDoubleOrNull("pet-entity.location_x_offset")
                ?: DEFAULT_OFFSET,
            yOffset = config.getDoubleOrNull("pet-entity.location-y-offset") ?: 0.0,
            zOffset = config.getDoubleOrNull("pet-entity.location-z-offset")
                ?: config.getDoubleOrNull("pet-entity.location_z_offset")
                ?: DEFAULT_OFFSET,
            bobbing = config.getBool("pet-entity.bobbing"),
            bobbingIntensity = config.getDoubleOrNull("pet-entity.bobbing-intensity") ?: DEFAULT_BOBBING_INTENSITY,
            rotation = config.getBool("pet-entity.rotation"),
            rotationIntensity = config.getDoubleOrNull("pet-entity.rotation-intensity") ?: DEFAULT_ROTATION_INTENSITY,
            baseScale = scale.takeIf { it in MIN_PET_SCALE..MAX_PET_SCALE } ?: DEFAULT_PET_SCALE,
            playfulAnimationsEnabled = config.getBool("$PLAYFUL_ANIMATIONS.enabled"),
            playfulAnimationChance = (config.getDoubleOrNull("$PLAYFUL_ANIMATIONS.chance") ?: DEFAULT_CHANCE)
                .coerceIn(minimumValue = 0.0, maximumValue = PERCENT) / PERCENT
        )
    }
}

private const val PLAYFUL_ANIMATIONS = "pet-entity.item-display.playful-animations"
private const val DEFAULT_SMOOTHING_TICKS = 3
private const val DEFAULT_OFFSET = 0.75
private const val DEFAULT_BOBBING_INTENSITY = 0.15
private const val DEFAULT_ROTATION_INTENSITY = 20.0
private const val DEFAULT_CHANCE = 25.0
private const val PERCENT = 100.0
