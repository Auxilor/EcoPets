package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.entity.Entity

/** Bukkit's SCALE attribute limits, shared by armor stand and item display pets. */
internal const val DEFAULT_PET_SCALE = 1.0
internal const val MIN_PET_SCALE = 0.0625
internal const val MAX_PET_SCALE = 16.0

/** The entity drawn for a pet following its owner. */
abstract class PetEntity(val pet: Pet) {
    abstract fun spawn(location: Location): Entity

    /** Runs every tick for a spawned pet [entity], with whether its owner is moving. */
    open fun tick(entity: Entity, isOwnerMoving: Boolean) {}
}
