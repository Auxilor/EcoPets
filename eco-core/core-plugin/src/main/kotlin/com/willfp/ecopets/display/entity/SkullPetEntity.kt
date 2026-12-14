package com.willfp.ecopets.display.entity

import com.willfp.ecopets.display.DisplayConfig
import com.willfp.ecopets.pets.service.Pet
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
