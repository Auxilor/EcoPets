package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.ecopets.pets.service.Pet
import java.util.concurrent.ConcurrentHashMap

/**
 * Makes each pet's entity from its `entity-texture`: a player head texture, or `<type>:<value>` for
 * a registered type such as `item` or a model plugin's.
 */
class PetEntityFactory(private val config: DisplayConfig) {
    private val registrations = ConcurrentHashMap<String, (Pet, String) -> PetEntity>()

    init {
        register("item") { pet, lookup -> ItemPetEntity(pet, lookup, config) }
    }

    /** Makes `<id>:<value>` textures with [parse], from the pet and the value. */
    fun register(id: String, parse: (Pet, String) -> PetEntity) {
        registrations[id] = parse
    }

    fun create(pet: Pet): PetEntity {
        val texture = pet.looks.entityTexture
        val id = texture.substringBefore(":")
        val parse = registrations[id]

        return when {
            pet.looks.isPlayerHead && config.isItemDisplay -> ItemDisplayPetEntity(pet, config)
            pet.looks.isPlayerHead || parse == null -> SkullPetEntity(pet, config)
            else -> parse(pet, texture.removePrefix("$id:"))
        }
    }
}
