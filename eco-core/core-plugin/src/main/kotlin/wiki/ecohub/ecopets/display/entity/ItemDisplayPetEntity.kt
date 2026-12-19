package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.entity.Entity
import org.bukkit.entity.ItemDisplay
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.builder.SkullBuilder

/** A player head pet on an item display. */
class ItemDisplayPetEntity(pet: Pet, private val config: DisplayConfig) : PetEntity(pet) {
    override fun spawn(location: Location): Entity =
        spawnPetItemDisplay(location, pet, SkullBuilder().setSkullTexture(pet.looks.entityTexture).build(), config)
}

/**
 * An item display of [item] named after [pet]. On Folia it is not saved, as pets in other regions
 * cannot be removed on disable.
 */
internal fun spawnPetItemDisplay(location: Location, pet: Pet, item: ItemStack, config: DisplayConfig): ItemDisplay =
    location.world!!.spawn(location, ItemDisplay::class.java) { display ->
        display.setItemStack(item)
        display.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.NONE
        display.isCustomNameVisible = true
        @Suppress("DEPRECATION")
        display.customName = pet.name

        if (Prerequisite.HAS_FOLIA.isMet) {
            display.isPersistent = false
        }

        val smoothingTicks = config.teleportDuration.coerceIn(
            minimumValue = MIN_SMOOTHING_TICKS,
            maximumValue = PAPER_MAX_TELEPORT_DURATION
        )
        display.teleportDuration = smoothingTicks
        display.interpolationDuration = smoothingTicks

        val scale = config.scale

        if (scale in MIN_PET_SCALE..MAX_PET_SCALE) {
            val transformation = display.transformation
            transformation.scale.set(scale, scale, scale)
            display.transformation = transformation
        }
    }

private const val MIN_SMOOTHING_TICKS = 0
private const val PAPER_MAX_TELEPORT_DURATION = 59
