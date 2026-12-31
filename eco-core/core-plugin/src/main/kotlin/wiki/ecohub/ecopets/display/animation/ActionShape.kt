package wiki.ecohub.ecopets.display.animation

/** How the playing action is shaped, picked when it starts. */
data class ActionShape(
    val strength: Double,
    val lookDirection: Double,
    val side: Double,
    val sideFrom: Double,
    val reposition: Reposition
)

/** The arc behind the owner a reposition moves along, from one side to the other. */
data class Reposition(
    val radius: Double,
    val angleFrom: Double,
    val angleTo: Double
)
