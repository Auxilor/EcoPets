package wiki.ecohub.ecopets.display

import wiki.ecohub.ecopets.core.lifecycle.Tickable

/** Moves every pet entity each tick, while `pet-entity.enabled`. */
class PetDisplayTick(
    private val display: PetDisplay,
    private val config: DisplayConfig
) : Tickable {
    override val tickInterval: Long = 1L

    override fun tick() {
        if (config.isEnabled) {
            display.tickAll()
        }
    }
}
