package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.event.PlayerPetActivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetDeactivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetSwapEvent
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ActivationServiceTest {
    private val player = mockk<Player>()
    private val tiger = pet("tiger")
    private val wolf = pet("wolf")
    private val fake = FakeStore().apply {
        levels[tiger.keys] = 2
        levels[wolf.keys] = 1
    }

    private fun activation(events: RecordingEvents = RecordingEvents()): ActivationService {
        val pets = petServiceOf(tiger, wolf)

        return ActivationService(pets, fake.store, OwnershipService(pets, fake.store, events), events)
    }

    @Test
    fun `activate fires and saves`() {
        val events = RecordingEvents()

        activation(events).setActive(player, tiger)

        assertEquals("tiger", fake.activeId)
        assertEquals(1, events.fired.count { it is PlayerPetActivateEvent })
    }

    @Test
    fun `unowned pets never activate`() {
        val events = RecordingEvents()
        fake.levels[tiger.keys] = 0

        activation(events).setActive(player, tiger)

        assertEquals("", fake.activeId)
        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `cancelled activate keeps old`() {
        fake.activeId = "wolf"

        activation(RecordingEvents { it is PlayerPetActivateEvent }).setActive(player, tiger)

        assertEquals("wolf", fake.activeId)
    }

    @Test
    fun `deactivate fires and clears`() {
        val events = RecordingEvents()
        fake.activeId = "tiger"

        activation(events).setActive(player, null)

        assertEquals("", fake.activeId)
        assertEquals(1, events.fired.count { it is PlayerPetDeactivateEvent })
    }

    @Test
    fun `cancelled deactivate keeps pet`() {
        fake.activeId = "tiger"

        activation(RecordingEvents { it is PlayerPetDeactivateEvent }).setActive(player, null)

        assertEquals("tiger", fake.activeId)
    }

    @Test
    fun `removed pets read as none`() {
        fake.activeId = "removed"

        assertNull(activation().active(player))
        assertNull(activation().activeLevel(player))
    }

    @Test
    fun `active level is the holder`() {
        fake.activeId = "tiger"

        val level = activation().activeLevel(player)

        assertSame(tiger, level?.pet)
        assertEquals(2, level?.level)
    }

    @Test
    fun `swap without active is free`() {
        val events = RecordingEvents()

        assertTrue(activation(events).canSwapTo(player, tiger))
        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `swap fires with the old pet`() {
        val events = RecordingEvents { it is PlayerPetSwapEvent }
        fake.activeId = "wolf"

        assertFalse(activation(events).canSwapTo(player, tiger))
        assertSame(wolf, events.fired.filterIsInstance<PlayerPetSwapEvent>().single().oldPet)
    }

    @Test
    fun `no conditions can activate`() {
        assertTrue(activation().canActivate(player, tiger))
    }

    @Test
    fun `hidden is saved`() {
        activation().setHidden(player, true)

        assertTrue(activation().isHidden(player))
    }
}
