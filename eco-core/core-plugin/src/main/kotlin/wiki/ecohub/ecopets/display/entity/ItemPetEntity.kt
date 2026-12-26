package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.entity.Entity

/** An `item:<lookup>` pet: the item on an item display, or worn by an armor stand. */
class ItemPetEntity(
    pet: Pet,
    private val lookup: String,
    private val config: DisplayConfig
) : PetEntity(pet) {
    override fun spawn(location: Location): Entity {
        val item = lookupItem(lookup)

        if (config.isItemDisplay) {
            return spawnPetItemDisplay(location, pet, item, config)
        }

        val stand = emptyArmorStandAt(location, pet, isSkull = true, config)
        stand.equipment.helmet = item

        return stand
    }
}
