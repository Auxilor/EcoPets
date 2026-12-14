package com.willfp.ecopets.pets.service

import com.willfp.ecopets.api.egg.PetEggsManager
import com.willfp.ecopets.api.pet.Pet as PetApi
import com.willfp.ecopets.pets.model.WithdrawResult
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Spawn eggs, for the API. A pet that is no longer loaded has no egg. */
class PetEggsService(
    private val pets: PetService,
    private val eggs: EggService,
    private val activation: ActivationService,
    private val withdrawals: WithdrawService
) : PetEggsManager {
    override fun makeEgg(pet: PetApi, level: Int, xp: Double): ItemStack? =
        pets.loaded(pet)?.let { eggs.make(it, level, xp) }

    override fun getPet(item: ItemStack): PetApi? = eggs.petOf(item)

    override fun getLevel(item: ItemStack): Int = eggs.levelOf(item)

    override fun getXp(item: ItemStack): Double = eggs.xpOf(item)

    override fun withdraw(player: Player): Boolean =
        activation.active(player)?.let { withdrawals.withdraw(player, it) } == WithdrawResult.OK
}
