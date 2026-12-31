package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.core.persistence.PetDataKeys
import wiki.ecohub.ecopets.pets.service.EggService
import wiki.ecohub.ecopets.pets.service.PetService
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.startup.Prerequisite

/** Copies the name and lore of [egg], a freshly made spawn egg, onto this egg's meta. */
internal fun ItemMeta.copyEggText(egg: ItemMeta) {
    if (Prerequisite.HAS_PAPER.isMet) {
        displayName(egg.displayName())
        lore(egg.lore())
    } else {
        setDisplayName(egg.displayName)
        lore = egg.lore
    }
}

/** Rewrites [meta]'s egg name and lore for the pet, level and XP it now holds; nothing when it holds no pet. */
internal fun EggService.refreshText(meta: ItemMeta, keys: PetDataKeys, pets: PetService) {
    val container = meta.persistentDataContainer
    val pet = container.get(keys.eggPet, PersistentDataType.STRING)?.let(pets::getPet) ?: return
    val level = container.get(keys.eggLevel, PersistentDataType.INTEGER) ?: 1
    val xp = container.get(keys.eggXp, PersistentDataType.DOUBLE) ?: 0.0

    make(pet, level, xp)?.itemMeta?.let(meta::copyEggText)
}
