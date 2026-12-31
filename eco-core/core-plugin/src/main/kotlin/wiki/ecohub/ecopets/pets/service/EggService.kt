package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.core.persistence.PetDataKeys
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.fast

/** Pets' spawn eggs: making them, and reading the pet, level and XP an egg holds. */
class EggService(
    private val keys: PetDataKeys,
    private val pets: PetService
) {
    /** An egg holding [pet] at [level] with [xp]; null when the pet has no spawn egg. */
    fun make(pet: Pet, level: Int = 1, xp: Double = 0.0): ItemStack? {
        val base = pet.egg.baseItem?.clone() ?: return null
        val lore = pet.looks.lore
        val name = pet.egg.name
        val item = ItemStackBuilder(base)
            .addLoreLines(pet.egg.lore.map { lore.egg(text = it, pet = pet, level = level, xp = xp) })
            .apply {
                if (name != null) {
                    setDisplayName(lore.egg(text = name, pet = pet, level = level, xp = xp))
                }
            }
            .build()
        val container = item.fast().persistentDataContainer

        container.set(keys.eggPet, PersistentDataType.STRING, pet.id)
        container.set(keys.eggLevel, PersistentDataType.INTEGER, level)
        container.set(keys.eggXp, PersistentDataType.DOUBLE, xp)

        return item
    }

    /** The pet [item] is an egg of; null when it is not an egg or the pet was removed. */
    fun petOf(item: ItemStack): Pet? =
        pets.getPet(item.fast().persistentDataContainer.get(keys.eggPet, PersistentDataType.STRING).orEmpty())

    /** The level [item] holds, 1 when it holds none. */
    fun levelOf(item: ItemStack): Int =
        item.fast().persistentDataContainer.get(keys.eggLevel, PersistentDataType.INTEGER) ?: 1

    /** The XP [item] holds, 0 when it holds none. */
    fun xpOf(item: ItemStack): Double =
        item.fast().persistentDataContainer.get(keys.eggXp, PersistentDataType.DOUBLE) ?: 0.0
}
