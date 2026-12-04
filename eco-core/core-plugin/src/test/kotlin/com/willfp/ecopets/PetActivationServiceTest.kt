package com.willfp.ecopets

import com.willfp.ecopets.api.event.PlayerPetActivateEvent
import com.willfp.ecopets.api.event.PlayerPetDeactivateEvent
import com.willfp.ecopets.api.event.PlayerPetSwapEvent
import com.willfp.ecopets.pets.service.ActivationService
import com.willfp.ecopets.pets.service.OwnershipService
import com.willfp.ecopets.pets.service.PetActivationService
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PetActivationServiceTest {
    private val player = mockk<Player>()
    private val tiger = pet("tiger")
    private val wolf = pet("wolf")
    private val removed = pet("removed")
    private val fake = FakeStore().apply {
        levels[tiger.keys] = 1
        levels[wolf.keys] = 1
    }

    private fun api(events: RecordingEvents = RecordingEvents()): PetActivationService {
        val pets = petServiceOf(tiger, wolf)
        val ownership = OwnershipService(pets, fake.store, events)

        return PetActivationService(pets, ownership, ActivationService(pets, fake.store, ownership, events))
    }

    @Test
    fun `active pet is read`() {
        fake.activeId = "tiger"

        assertSame(tiger, api().getActivePet(player))
        assertTrue(api().isActive(player, tiger))
        assertFalse(api().isActive(player, removed))
    }

    @Test
    fun `activate swaps and fires`() {
        val events = RecordingEvents()
        fake.activeId = "wolf"

        assertTrue(api(events).activate(player, tiger))
        assertEquals("tiger", fake.activeId)
        assertEquals(1, events.fired.count { it is PlayerPetSwapEvent })
        assertEquals(1, events.fired.count { it is PlayerPetActivateEvent })
    }

    @Test
    fun `cancelled swap keeps old pet`() {
        fake.activeId = "wolf"

        assertFalse(api(RecordingEvents { it is PlayerPetSwapEvent }).activate(player, tiger))
        assertEquals("wolf", fake.activeId)
    }

    @Test
    fun `unowned is not activated`() {
        fake.levels[tiger.keys] = 0

        assertFalse(api().activate(player, tiger))
        assertFalse(api().activate(player, removed))
    }

    @Test
    fun `deactivate clears the pet`() {
        val events = RecordingEvents()
        fake.activeId = "tiger"

        assertTrue(api(events).deactivate(player))
        assertNull(api().getActivePet(player))
        assertEquals(1, events.fired.count { it is PlayerPetDeactivateEvent })
    }

    @Test
    fun `cancelled deactivate fails`() {
        fake.activeId = "tiger"

        assertFalse(api(RecordingEvents { it is PlayerPetDeactivateEvent }).deactivate(player))
    }

    @Test
    fun `conditions and hiding`() {
        api().setHidden(player, true)

        assertTrue(api().isHidden(player))
        assertTrue(api().canActivate(player, tiger))
        assertFalse(api().canActivate(player, removed))
    }
}
