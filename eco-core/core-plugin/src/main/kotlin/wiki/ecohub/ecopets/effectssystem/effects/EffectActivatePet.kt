package wiki.ecohub.ecopets.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectActivatePet(
    private val services: PetServices
) : Effect<NoCompileData>("activate_pet") {
    override val description =
        "Sets the specified pet as the player's active pet, if they own it and it isn't already active."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Has no effect if the player does not own the pet, or if it is already active."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "pet",
            message = "You must specify the pet to activate!",
            description = "The ID of the pet to activate.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val pet = services.pets.getPet(config.getFormattedString("pet", data))
        val canActivate = player != null && pet != null &&
            services.ownership.hasPet(player, pet) && !services.activation.isActive(player, pet)

        return if (canActivate && player != null) {
            services.activation.setActive(player, pet)
            true
        } else {
            false
        }
    }
}
