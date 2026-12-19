package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.pets.service.ActivationService
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder

/** The effects holder a player gets: their active pet at their level in it. */
class PetHolders(
    private val activation: ActivationService,
    private val disabledIn: (World) -> Boolean
) {
    fun holders(player: Player): List<ProvidedHolder> = if (disabledIn(player.world)) {
        emptyList()
    } else {
        listOfNotNull(activation.activeLevel(player)?.let(::SimpleProvidedHolder))
    }
}
