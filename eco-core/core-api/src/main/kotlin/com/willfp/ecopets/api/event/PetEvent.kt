package com.willfp.ecopets.api.event

import com.willfp.ecopets.api.pet.Pet

/** An event about one pet. */
interface PetEvent {
    val pet: Pet
}
