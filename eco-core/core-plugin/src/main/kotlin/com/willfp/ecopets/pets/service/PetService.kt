package com.willfp.ecopets.pets.service

import com.willfp.ecopets.api.pet.PetsManager
import com.willfp.ecopets.core.registry.ConfigDrivenRegistry

/** The loaded pets. */
class PetService(private val registry: ConfigDrivenRegistry<Pet>) : PetsManager {
    override fun getPets(): List<Pet> = registry.all().toList()

    override fun getPet(id: String): Pet? = registry.find(id)

    /** Every pet ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
