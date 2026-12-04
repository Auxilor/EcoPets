package com.willfp.ecopets

import com.willfp.ecopets.api.event.PetAdoptEvent
import com.willfp.ecopets.api.event.PlayerPetActivateEvent
import com.willfp.ecopets.api.event.PlayerPetDeactivateEvent
import com.willfp.ecopets.api.event.PlayerPetExpGainEvent
import com.willfp.ecopets.api.event.PlayerPetLevelUpEvent
import com.willfp.ecopets.api.event.PlayerPetSwapEvent
import com.willfp.ecopets.core.api.EcoPetsServices
import com.willfp.ecopets.pets.service.PetLevelUpEvent
import com.willfp.ecopets.pets.service.PetXpGainEvent
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ApiEventsTest {
    private val player = mockk<Player>()
    private val tiger = pet("tiger")

    @Test
    fun `xp gain carries the flag`() {
        val event = PlayerPetExpGainEvent(player, tiger, 2.0, true)

        event.amount = 5.0

        assertEquals(5.0, event.amount)
        assertTrue(event.isMultiply)
        assertSame(tiger, event.pet)
    }

    @Test
    fun `player events are cancellable`() {
        val adopt = PetAdoptEvent(player, tiger)
        val activate = PlayerPetActivateEvent(player, tiger)
        val deactivate = PlayerPetDeactivateEvent(player)
        val swap = PlayerPetSwapEvent(player, tiger, null)

        adopt.isCancelled = true
        activate.isCancelled = true
        deactivate.isCancelled = true

        assertTrue(adopt.isCancelled && activate.isCancelled && deactivate.isCancelled)
        assertFalse(swap.isCancelled)
        assertNull(swap.oldPet)
        assertSame(player, deactivate.who)
    }

    @Test
    fun `plugin events share handlers`() {
        assertSame(PlayerPetLevelUpEvent.handlerList, PetLevelUpEvent(player, tiger, 2).handlers)
        assertSame(PlayerPetExpGainEvent.handlerList, PetXpGainEvent(player, tiger, 1.0, false).handlers)
    }

    @Test
    fun `xp writes through to amount`() {
        val event = PetXpGainEvent(player, tiger, 1.0, false)

        event.xp = 9.0

        assertEquals(9.0, event.amount)
        assertEquals(2, PetLevelUpEvent(player, tiger, 2).newLevel)
    }

    @Test
    fun `pets are found by id`() {
        val pets = petServiceOf(tiger)
        val api = EcoPetsServices(pets)

        assertSame(pets, api.pets)
        assertEquals(listOf(tiger), api.pets.getPets())
        assertSame(tiger, api.pets.getPet("tiger"))
        assertNull(api.pets.getPet("wolf"))
    }
}
