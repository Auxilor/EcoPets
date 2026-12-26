package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.pets.model.EggRedeem
import wiki.ecohub.ecopets.pets.model.eggRedeem
import wiki.ecohub.ecopets.pets.service.EggService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetStore
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.StringUtils

/** Redeems a spawn egg on right click, giving its pet at the level and XP it holds. */
class SpawnEggListener(
    private val plugin: EcoPlugin,
    private val eggs: EggService,
    private val store: PetStore,
    private val ownership: OwnershipService,
    private val settings: PetSettings
) : Listener {
    @EventHandler
    fun handle(event: PlayerInteractEvent) {
        val item = event.item ?: return
        val pet = eggs.petOf(item)

        if (pet == null || !event.isUnblockedRightClick()) {
            return
        }

        val player = event.player

        event.isCancelled = true
        event.setUseItemInHand(Event.Result.DENY)

        val eggLevel = eggs.levelOf(item)
        val eggXp = eggs.xpOf(item)
        val redeem = eggRedeem(
            ownedLevel = store.level(player, pet.keys),
            ownedXp = store.xpOf(player, pet.keys),
            eggLevel = eggLevel,
            eggXp = eggXp,
            rejectConflicts = settings.rejectsEggConflicts
        )

        when (redeem) {
            EggRedeem.REJECT -> player.sendMessage(plugin.langYml.getMessage("cannot-spawn-pet"))
            EggRedeem.LOWER -> player.sendMessage(plugin.langYml.getMessage("egg-lower-level"))
            EggRedeem.REDEEM -> redeem(player, event.hand, pet, eggLevel, eggXp)
        }
    }

    private fun redeem(player: Player, hand: EquipmentSlot?, pet: Pet, eggLevel: Int, eggXp: Double) {
        val held = if (hand == EquipmentSlot.HAND) player.inventory.itemInMainHand else player.inventory.itemInOffHand
        held.amount -= 1

        ownership.redeem(player, pet, eggLevel, eggXp)
        player.sendMessage(
            plugin.langYml.getMessage("pet-spawned", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                .replace(oldValue = "%pet%", newValue = pet.name)
        )
    }

    private fun PlayerInteractEvent.isUnblockedRightClick(): Boolean =
        (action == Action.RIGHT_CLICK_BLOCK || action == Action.RIGHT_CLICK_AIR) && useItemInHand() != Event.Result.DENY
}
