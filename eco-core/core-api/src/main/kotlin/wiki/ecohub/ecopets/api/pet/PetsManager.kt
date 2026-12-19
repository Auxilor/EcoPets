package wiki.ecohub.ecopets.api.pet

/** Every loaded pet. */
interface PetsManager {
    /** Every pet, sorted by ID. */
    fun getPets(): List<Pet>

    /** The pet with [id], or null when there is none. */
    fun getPet(id: String): Pet?
}
