package wiki.ecohub.ecopets.effectssystem

import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecopets.effectssystem.conditions.ConditionHasActivePet
import wiki.ecohub.ecopets.effectssystem.conditions.ConditionHasPet
import wiki.ecohub.ecopets.effectssystem.effects.EffectActivatePet
import wiki.ecohub.ecopets.effectssystem.effects.EffectDeactivatePet
import wiki.ecohub.ecopets.effectssystem.filters.FilterPet
import wiki.ecohub.ecopets.effectssystem.mutators.MutatorPlayerToPet
import wiki.ecohub.ecopets.effectssystem.mutators.MutatorPlayerToPetLocation
import wiki.ecohub.ecopets.effectssystem.triggers.TriggerPetActivate
import wiki.ecohub.ecopets.effectssystem.triggers.TriggerPetDeactivate
import wiki.ecohub.ecopets.pets.integration.PetLevelling
import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.ecopets.pets.ui.PetText
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.mutator.Mutators
import wiki.ecohub.rules.trigger.Triggers

/** Every effects system node EcoPets adds. */
class EffectsSystemRegistrations(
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
