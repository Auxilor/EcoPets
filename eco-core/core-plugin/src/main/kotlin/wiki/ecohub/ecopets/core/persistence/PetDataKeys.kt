package wiki.ecohub.ecopets.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** Every persistent data key the plugin writes, created in one place. */
class PetDataKeys(private val plugin: EcoPlugin) {
    /** The ID of a player's active pet, or empty when none is active. */
    val activePet: PersistentDataKey<String> = PersistentDataKey(
        plugin.namespacedKeyFactory.create("active_pet"),
        PersistentDataKeyType.STRING,
        ""
    )

    /** If a player has hidden their pet's entity. */
    val hidePet: PersistentDataKey<Boolean> = PersistentDataKey(
        plugin.namespacedKeyFactory.create("hide_pet"),
        PersistentDataKeyType.BOOLEAN,
        false
    )

    /** The ID of the pet a spawn egg holds, on the egg item. */
    val eggPet: NamespacedKey = plugin.namespacedKeyFactory.create("pet_egg")

    /** The level a spawn egg holds, on the egg item. */
    val eggLevel: NamespacedKey = plugin.namespacedKeyFactory.create("pet_egg_level")

    /** The XP a spawn egg holds, on the egg item. */
    val eggXp: NamespacedKey = plugin.namespacedKeyFactory.create("pet_egg_xp")

    /** The level and XP keys of the pet with [id]; pets start unowned at level 0. */
    fun forPet(id: String) = PetKeys(
        level = PersistentDataKey(plugin.namespacedKeyFactory.create("${id}_level"), PersistentDataKeyType.INT, 0),
        xp = PersistentDataKey(plugin.namespacedKeyFactory.create("${id}_xp"), PersistentDataKeyType.DOUBLE, 0.0)
    )
}
