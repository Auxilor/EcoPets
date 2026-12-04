package com.willfp.ecopets.api.pet

interface Pet {
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The description, formatted. */
    val description: String

    /** The highest level. */
    val maxLevel: Int
}
