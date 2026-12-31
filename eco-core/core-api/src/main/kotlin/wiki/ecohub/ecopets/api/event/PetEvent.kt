package wiki.ecohub.ecopets.api.event

import wiki.ecohub.ecopets.api.pet.Pet

/** An event about one pet. */
interface PetEvent {
    /** The pet the event is about. */
    val pet: Pet
}
