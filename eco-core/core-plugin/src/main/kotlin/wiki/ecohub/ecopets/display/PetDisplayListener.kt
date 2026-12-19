package wiki.ecohub.ecopets.display

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.event.world.EntitiesUnloadEvent
import wiki.ecohub.core.plugin.startup.Prerequisite

/** Removes a player's pet entity when it cannot follow them, so it is spawned again beside them. */
class PetDisplayListener(private val display: PetDisplay) : Listener {
    @EventHandler
    fun onLeave(event: PlayerQuitEvent) {
        display.remove(event.player.uniqueId)
    }

    @EventHandler
    fun onTeleport(event: PlayerTeleportEvent) {
        if (Prerequisite.HAS_FOLIA.isMet || event.to.world != event.from.world) {
            display.remove(event.player.uniqueId)
        }
    }

    @EventHandler
    fun onWorldChange(event: PlayerChangedWorldEvent) {
        display.remove(event.player.uniqueId)
    }

    @EventHandler
    fun onPlayerDeath(event: PlayerDeathEvent) {
        display.remove(event.entity.uniqueId)
    }

    @EventHandler
    fun onEntitiesUnload(event: EntitiesUnloadEvent) {
        display.unload(event.chunk)
    }
}
