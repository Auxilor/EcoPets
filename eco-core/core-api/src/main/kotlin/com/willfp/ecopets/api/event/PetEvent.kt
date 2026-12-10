package com.willfp.ecopets.api.event

import com.willfp.ecopets.api.pet.Pet

/** An event about one pet. */
interface PetEvent {
    /** The pet the event is about. */
    val pet: Pet
}
