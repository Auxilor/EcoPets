package wiki.ecohub.ecopets.effectssystem.effects

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectDeactivatePet(
    private val services: PetServices
) : Effect<NoCompileData>("deactivate_pet") {
    override val description = "Removes the player's currently active pet, if they have one active."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Has no effect if the player has no active pet."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val hasActive = player != null && services.activation.active(player) != null

        if (player != null && hasActive) {
            services.activation.setActive(player, null)
        }

        return hasActive
    }
}
