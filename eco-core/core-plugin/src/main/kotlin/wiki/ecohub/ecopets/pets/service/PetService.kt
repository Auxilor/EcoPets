package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.pet.Pet as PetApi
import wiki.ecohub.ecopets.api.pet.PetsManager
import wiki.ecohub.ecopets.core.registry.ConfigDrivenRegistry

/** The loaded pets. */
class PetService(private val registry: ConfigDrivenRegistry<Pet>) : PetsManager {
    override fun getPets(): List<Pet> = registry.all().toList()

    override fun getPet(id: String): Pet? = registry.find(id)

    /** The loaded pet behind an API [pet]; null once a reload removed it. */
    fun loaded(pet: PetApi): Pet? = registry.find(pet.id)

    /** Every pet ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
