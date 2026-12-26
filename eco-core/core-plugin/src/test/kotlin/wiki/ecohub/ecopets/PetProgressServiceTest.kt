package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.event.PlayerPetExpGainEvent
import wiki.ecohub.ecopets.api.event.PlayerPetResetEvent
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.PetProgressService
import wiki.ecohub.ecopets.pets.service.ProgressService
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
import java.util.logging.Logger

class PetProgressServiceTest {
    private val player = mockk<Player>()
    private val tiger = pet("tiger")
    private val removed = pet("removed")
    private val fake = FakeStore().apply {
        levels[tiger.keys] = 1
        xp[tiger.keys] = 5.0
    }
    private val events = RecordingEvents()

    private fun api(): PetProgressService {
        val pets = petServiceOf(tiger)
        val ownership = OwnershipService(pets, fake.store, events)
        val progress = ProgressService(fake.store, ownership, events, { 2.0 }, Logger.getAnonymousLogger())

        return PetProgressService(pets, fake.store, ownership, progress)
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
    fun `levels and xp are read`() {
        assertEquals(1, api().getLevel(player, tiger))
        assertEquals(5.0, api().getXp(player, tiger))
        assertEquals(10.0, api().getRequiredXp(player, tiger))
        assertEquals(0.5, api().getProgress(player, tiger))
    }

    @Test
    fun `removed pets read as unowned`() {
        assertEquals(0, api().getLevel(player, removed))
        assertEquals(0.0, api().getXp(player, removed))
        assertEquals(Double.POSITIVE_INFINITY, api().getRequiredXp(player, removed))
        assertEquals(0.0, api().getProgress(player, removed))
    }

    @Test
    fun `xp uses the multiplier`() {
        api().giveXp(player, tiger, 1.0)
        api().giveXp(player, tiger, 1.0, withMultipliers = false)

        val gains = events.fired.filterIsInstance<PlayerPetExpGainEvent>()
        assertEquals(listOf(2.0, 1.0), gains.map { it.amount })
        assertEquals(8.0, fake.xp[tiger.keys])
    }

    @Test
    fun `reset goes back and fires`() {
        fake.levels[tiger.keys] = 2

        assertTrue(api().reset(player, tiger))
        assertEquals(1, fake.levels[tiger.keys])
        assertEquals(1, events.fired.count { it is PlayerPetResetEvent })
    }

    @Test
    fun `unowned is not reset`() {
        fake.levels[tiger.keys] = 0

        assertFalse(api().reset(player, tiger))
        assertFalse(api().reset(player, removed))
        assertTrue(events.fired.isEmpty())
    }
}
