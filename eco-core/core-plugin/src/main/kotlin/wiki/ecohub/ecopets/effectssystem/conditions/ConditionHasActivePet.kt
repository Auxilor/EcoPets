package wiki.ecohub.ecopets.effectssystem.conditions

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionHasActivePet(
    private val services: PetServices
) : Condition<NoCompileData>("has_active_pet") {
    override val description = "Passes when the player's currently active pet is the specified pet."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "pet",
            message = "You must specify the pet!",
            description = "The ID of the pet that must be the player's active pet.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return services.activation.active(player) == services.pets.getPet(config.getString("pet").lowercase())
    }
}
