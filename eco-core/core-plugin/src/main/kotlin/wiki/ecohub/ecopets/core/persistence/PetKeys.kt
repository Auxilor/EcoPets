package wiki.ecohub.ecopets.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** What a player has in one pet. */
class PetKeys(
    val level: PersistentDataKey<Int>,
    val xp: PersistentDataKey<Double>
)
