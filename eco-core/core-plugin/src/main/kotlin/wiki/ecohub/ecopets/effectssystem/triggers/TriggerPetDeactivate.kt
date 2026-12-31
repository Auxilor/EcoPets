package wiki.ecohub.ecopets.effectssystem.triggers

import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import wiki.ecohub.ecopets.api.event.PlayerPetActivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetDeactivateEvent
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class TriggerPetDeactivate(private val activation: ActivationService) : Trigger("pet_deactivate") {
    override val description = "Fires when the player deactivates their pet or swaps it for another."

    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT
    )

    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerPetDeactivateEvent) {
        event.who.player?.let { dispatchFor(it, event) }
    }

    /** Activating a pet deactivates the one the player had. */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerPetActivateEvent) {
        val old = activation.active(event.who)

        if (old != null && old.id != event.pet.id) {
            event.who.player?.let { dispatchFor(it, event) }
        }
    }

    private fun dispatchFor(player: Player, event: Event) {
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event
            )
        )
    }
}
