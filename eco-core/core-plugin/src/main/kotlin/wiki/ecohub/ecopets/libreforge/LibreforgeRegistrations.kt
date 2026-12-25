package wiki.ecohub.ecopets.libreforge

import wiki.ecohub.ecopets.libreforge.conditions.ConditionHasActivePet
import wiki.ecohub.ecopets.libreforge.conditions.ConditionHasPet
import wiki.ecohub.ecopets.libreforge.effects.EffectActivatePet
import wiki.ecohub.ecopets.libreforge.effects.EffectDeactivatePet
import wiki.ecohub.ecopets.libreforge.filters.FilterPet
import wiki.ecohub.ecopets.libreforge.mutators.MutatorPlayerToPet
import wiki.ecohub.ecopets.libreforge.mutators.MutatorPlayerToPetLocation
import wiki.ecohub.ecopets.libreforge.triggers.TriggerPetActivate
import wiki.ecohub.ecopets.libreforge.triggers.TriggerPetDeactivate
import wiki.ecohub.ecopets.pets.integration.PetLevelling
import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.ecopets.pets.ui.PetText
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.mutator.Mutators
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoPets adds. */
class LibreforgeRegistrations(
    private val plugin: EcoPlugin,
    private val levelling: PetLevelling,
    private val text: PetText,
    private val services: PetServices,
    private val petEntityOf: (Player) -> Entity?
) {
    fun register() {
        Conditions.register(ConditionHasActivePet(services))
        Conditions.register(ConditionHasPet(services))
        Effects.register(EffectActivatePet(services))
        Effects.register(EffectDeactivatePet(services))

        levelling.register(plugin)
        levelling.announceLevelUps(plugin, { it.effects.levelUp }) { lines, player, pet, level ->
            text.inject(lines, player, pet, forceLevel = level)
        }

        Triggers.register(TriggerPetActivate)
        Triggers.register(TriggerPetDeactivate(services.activation))
        Filters.register(FilterPet)
        Mutators.register(MutatorPlayerToPet(petEntityOf))
        Mutators.register(MutatorPlayerToPetLocation(petEntityOf))
    }
}
