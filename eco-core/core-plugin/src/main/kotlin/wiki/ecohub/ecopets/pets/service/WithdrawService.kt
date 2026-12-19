package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.api.event.PlayerPetWithdrawEvent
import wiki.ecohub.ecopets.core.event.EventDispatcher
import wiki.ecohub.ecopets.pets.model.WithdrawResult
import wiki.ecohub.ecopets.pets.model.withdrawResult
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Withdrawing a player's active pet into a spawn egg holding its level and XP. */
class WithdrawService(
    private val activation: ActivationService,
    private val eggs: EggService,
    private val store: PetStore,
    private val events: EventDispatcher,
    private val give: (Player, ItemStack) -> Unit
) {
    /** If [pet], the player's active pet, can be withdrawn now. */
    fun check(player: Player, pet: Pet?): WithdrawResult = withdrawResult(
        hasActive = pet != null,
        isWithdrawable = pet != null && pet.egg.isWithdrawable && pet.egg.baseItem != null,
        canAfford = { pet != null && pet.egg.withdrawPrice.canAfford(player) }
    )

    /**
     * Checks again, deactivates [pet], charges the withdraw price and gives the egg. The pet is
     * taken away: level 0 and no XP.
     */
    fun withdraw(player: Player, pet: Pet): WithdrawResult =
        check(player, pet).let { if (it == WithdrawResult.OK) takeAway(player, pet) else it }

    private fun takeAway(player: Player, pet: Pet): WithdrawResult = when {
        !activation.isActive(player, pet) -> WithdrawResult.NO_ACTIVE
        !events.dispatch(PlayerPetWithdrawEvent(player, pet)) -> WithdrawResult.CANCELLED
        !deactivate(player, pet) -> WithdrawResult.CANCELLED
        else -> payAndGive(player, pet)
    }

    private fun deactivate(player: Player, pet: Pet): Boolean {
        activation.setActive(player, null)

        return !activation.isActive(player, pet)
    }

    private fun payAndGive(player: Player, pet: Pet): WithdrawResult {
        pet.egg.withdrawPrice.pay(player)

        val egg = eggs.make(pet, store.level(player, pet.keys), store.xpOf(player, pet.keys))
            ?: return WithdrawResult.CANCELLED

        give(player, egg)
        store.setLevel(player, pet.keys, 0)
        store.setXp(player, pet.keys, 0.0)

        return WithdrawResult.OK
    }
}
