package wiki.ecohub.ecopets.pets.service

import org.bukkit.Location
import wiki.ecohub.game.particle.SpawnableParticle

/** A particle trail left behind by a pet as it follows its owner. */
class PetTrail(
    private val particle: SpawnableParticle,
    private val gap: Int,
    private val amount: Int,
    private val yOffset: Double
) {
    fun shouldSpawnOn(tick: Long): Boolean = tick % gap == 0L

    fun spawn(location: Location, anchorY: Double) {
        particle.spawn(location.clone().add(0.0, anchorY + yOffset, 0.0), amount)
    }
}
