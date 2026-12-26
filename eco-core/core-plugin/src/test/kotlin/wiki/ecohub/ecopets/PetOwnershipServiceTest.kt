package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.event.PetAdoptEvent
import wiki.ecohub.ecopets.api.event.PetReleaseEvent
import wiki.ecohub.ecopets.api.event.PlayerPetDeactivateEvent
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.PetOwnershipService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class PetOwnershipServiceTest {
    private val player = mockk<Player>().also { every { it.player } returns it }
    private val tiger = pet("tiger")
    private val wolf = pet("wolf")
    private val removed = pet("removed")
    private val fake = FakeStore()
    private val events = RecordingEvents()

    private fun api(): PetOwnershipService {
        val pets = petServiceOf(tiger, wolf)
        val ownership = OwnershipService(pets, fake.store, events)

        return PetOwnershipService(pets, ownership, ActivationService(pets, fake.store, ownership, events))
    }

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `owned pets are listed`() {
        fake.levels[tiger.keys] = 1
        fake.levels[wolf.keys] = 4

        assertTrue(api().hasPet(player, tiger))
        assertFalse(api().hasPet(player, removed))
        assertEquals(listOf(wolf, tiger), api().getOwnedPets(player))
    }

    @Test
    fun `adopt gives level 1`() {
        assertTrue(api().adopt(player, tiger))
        assertEquals(1, fake.levels[tiger.keys])
        assertEquals(1, events.fired.count { it is PetAdoptEvent })
    }

    @Test
    fun `owned or removed not adopted`() {
        fake.levels[tiger.keys] = 2

        assertFalse(api().adopt(player, tiger))
        assertFalse(api().adopt(player, removed))
        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `release deactivates first`() {
        fake.levels[tiger.keys] = 2
        fake.activeId = "tiger"

        assertTrue(api().release(player, tiger))
        assertEquals("", fake.activeId)
        assertEquals(0, fake.levels[tiger.keys])
        assertEquals(1, events.fired.count { it is PlayerPetDeactivateEvent })
        assertEquals(1, events.fired.count { it is PetReleaseEvent })
    }

    @Test
    fun `unowned is not released`() {
        assertFalse(api().release(player, tiger))
        assertTrue(events.fired.isEmpty())
    }
}
