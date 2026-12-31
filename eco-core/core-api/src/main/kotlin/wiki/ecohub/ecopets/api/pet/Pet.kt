package wiki.ecohub.ecopets.api.pet

/** A pet, loaded from a config file in the `pets` folder. */
interface Pet {
    /** The pet's ID: its config file name. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The description, formatted. */
    val description: String

    /** The highest level. */
    val maxLevel: Int
}
