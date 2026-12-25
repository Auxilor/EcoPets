package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.core.placeholders.PlaceholderSource
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetService
import wiki.ecohub.ecopets.pets.service.PetStore
import wiki.ecohub.ecopets.pets.service.ProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecopets_*%` for each pet, for the active pet, and the pets owned. */
class PetPlaceholders(
    private val pets: PetService,
    private val store: PetStore,
    private val ownership: OwnershipService,
    private val activation: ActivationService,
    private val progress: ProgressService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        pets.getPets().flatMap { placeholdersFor(plugin, it) } + activePlaceholders(plugin)

    private fun placeholdersFor(plugin: EcoPlugin, pet: Pet): List<Placeholder> {
        val id = pet.id

        return listOf(
            PlayerPlaceholder(plugin, "${id}_percentage_progress") { player ->
                progress.percentage(player, pet).toNiceString()
            },
            PlayerPlaceholder(plugin, id) { player -> store.level(player, pet.keys).toString() },
            PlayerPlaceholder(plugin, "${id}_current_xp") { player ->
                NumberUtils.format(store.xpOf(player, pet.keys))
            },
            PlayerPlaceholder(plugin, "${id}_required_xp") { player ->
                pet.progression.curve.formatXpToReach(store.level(player, pet.keys) + 1, plugin)
            },
            PlayerlessPlaceholder(plugin, "${id}_name") { pet.name },
            PlayerPlaceholder(plugin, "${id}_level") { player -> store.level(player, pet.keys).toString() },
            PlayerPlaceholder(plugin, "${id}_can_activate") { player ->
                activation.canActivate(player, pet).toString()
            },
            PlayerPlaceholder(plugin, "${id}_withdraw_price") { player -> pet.egg.withdrawPrice.getDisplay(player) }
        )
    }

    private fun activePlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerPlaceholder(plugin, "pet") { player -> activation.active(player)?.name.orEmpty() },
        PlayerPlaceholder(plugin, "pet_id") { player -> activation.active(player)?.id.orEmpty() },
        PlayerPlaceholder(plugin, "total_pets") { player ->
            pets.getPets().count { ownership.hasPet(player, it) }.toString()
        },
        active(plugin, "active_pet_level") { player, pet -> store.level(player, pet.keys).toString() },
        active(plugin, "active_pet_level_numeral") { player, pet -> store.level(player, pet.keys).toNumeral() },
        active(plugin, "active_pet_current_xp") { player, pet -> store.xpOf(player, pet.keys).toNiceString() },
        active(plugin, "active_pet_required_xp") { player, pet ->
            pet.progression.curve.formatXpToReach(store.level(player, pet.keys) + 1, plugin)
        },
        active(plugin, "active_pet_percentage_progress") { player, pet ->
            progress.percentage(player, pet).toNiceString()
        },
        active(plugin, "active_pet_description") { _, pet -> pet.description }
    )

    private fun active(plugin: EcoPlugin, id: String, value: (Player, Pet) -> String): Placeholder =
        PlayerPlaceholder(plugin, id) { player -> activation.active(player)?.let { value(player, it) }.orEmpty() }
}
