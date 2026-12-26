package wiki.ecohub.ecopets.display

/** The `pet-entity` settings, read once per reload. */
data class DisplaySettings(
    val showHologram: Boolean = true,
    val hologramName: String = "%player%&f's %pet%&f (Lvl. %level%)",
    val xOffset: Double = 0.75,
    val yOffset: Double = 0.0,
    val zOffset: Double = 0.75,
    val bobbing: Boolean = true,
    val bobbingIntensity: Double = 0.15,
    val rotation: Boolean = true,
    val rotationIntensity: Double = 20.0,
    val baseScale: Double = 1.0,
    val playfulAnimationsEnabled: Boolean = false,
    val playfulAnimationChance: Double = 0.25
)
