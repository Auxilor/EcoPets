package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.ArmorStand
import org.bukkit.entity.EntityType
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getAttribute
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem

/** A small invisible armor stand named after [pet], scaled to `pet-entity.scale` when [isSkull]. */
internal fun emptyArmorStandAt(location: Location, pet: Pet, isSkull: Boolean, config: DisplayConfig): ArmorStand {
    val stand = location.world!!.spawnEntity(location, EntityType.ARMOR_STAND) as ArmorStand

    stand.isVisible = false
    stand.isInvulnerable = true
    stand.isSmall = true
    stand.setGravity(false)
    stand.isCollidable = false
    stand.isPersistent = false

    for (slot in EquipmentSlot.entries) {
        stand.addEquipmentLock(slot, ArmorStand.LockType.ADDING_OR_CHANGING)
    }

    stand.isCustomNameVisible = true
    @Suppress("DEPRECATION")
    stand.customName = pet.name

    if (isSkull) {
        stand.applyScale(config)
    }

    return stand
}

/** The item [id] looks up, or a barrier when it finds nothing. */
internal fun lookupItem(id: String): ItemStack {
    val lookup = Items.lookup(id)

    return if (lookup is EmptyTestableItem) ItemStack(Material.BARRIER) else lookup.getItem()
}

private fun ArmorStand.applyScale(config: DisplayConfig) {
    val scale = config.scale

    if (scale !in MIN_PET_SCALE..MAX_PET_SCALE) {
        config.logger.warning(
            "Invalid scale value '$scale' in config.yml. Must be between $MIN_PET_SCALE and $MAX_PET_SCALE."
        )
        return
    }

    val attribute = getAttribute("minecraft:scale")

    if (attribute == null) {
        config.logger.warning("Failed to set scale - SCALE attribute not found on ArmorStand")
        return
    }

    attribute.baseValue = scale
}
