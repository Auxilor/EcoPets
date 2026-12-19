package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.game.item.builder.SkullBuilder

/** A player head pet on an armor stand. */
class SkullPetEntity(pet: Pet, private val config: DisplayConfig) : PetEntity(pet) {
    override fun spawn(location: Location): Entity {
        val stand = emptyArmorStandAt(location, pet, isSkull = true, config)

        @Suppress("UNNECESSARY_SAFE_CALL")
        stand.equipment?.helmet = SkullBuilder().setSkullTexture(pet.looks.entityTexture).build()

        return stand
    }
}
