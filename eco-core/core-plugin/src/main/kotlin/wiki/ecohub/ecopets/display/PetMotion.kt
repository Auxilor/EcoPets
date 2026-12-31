package wiki.ecohub.ecopets.display

/** Where a pet is drawn this tick, relative to its anchor beside the owner, and how it is posed. */
data class PetMotion(
    val vertical: Double = 0.0,
    val sideways: Double = 0.0,
    val forward: Double = 0.0,
    val yaw: Float = 0f,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val scaleXZ: Double = 1.0,
    val scaleY: Double = 1.0
)
