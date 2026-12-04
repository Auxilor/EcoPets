package com.willfp.ecopets.api.pet

interface PetsManager {
    /** Every pet, sorted by ID. */
    fun getPets(): List<Pet>

    fun getPet(id: String): Pet?
}
