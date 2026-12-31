package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.event.PetAdoptEvent
import wiki.ecohub.ecopets.api.event.PetReleaseEvent
import wiki.ecohub.ecopets.pets.service.OwnershipService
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

class OwnershipServiceTest {
    private val player = mockk<Player>()
    private val tiger = pet("tiger", requirements = listOf(10.0, 20.0, 30.0))
    private val wolf = pet("wolf")
    private val fake = FakeStore()

    private fun ownership(events: RecordingEvents = RecordingEvents()) =
        OwnershipService(petServiceOf(tiger, wolf), fake.store, events)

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
    fun `owned means level 1 or more`() {
        assertFalse(ownership().hasPet(player, tiger))
        fake.levels[tiger.keys] = 1
        assertTrue(ownership().hasPet(player, tiger))
    }

    @Test
    fun `owned pets sort by level`() {
        fake.levels[tiger.keys] = 2
        fake.levels[wolf.keys] = 5

        assertEquals(listOf(wolf, tiger), ownership().owned(player))
    }

    @Test
    fun `adopt fires and gives level 1`() {
        val events = RecordingEvents()

        assertTrue(ownership(events).adopt(player, tiger))
        assertEquals(1, fake.levels[tiger.keys])
        assertEquals(1, events.fired.count { it is PetAdoptEvent })
    }

    @Test
    fun `cancelled adopt gives nothing`() {
        assertFalse(ownership(RecordingEvents { it is PetAdoptEvent }).adopt(player, tiger))
        assertEquals(null, fake.levels[tiger.keys])
    }

    @Test
    fun `release takes level and xp`() {
        val events = RecordingEvents()
        fake.levels[tiger.keys] = 3
        fake.xp[tiger.keys] = 4.0

        ownership(events).release(player, tiger)

        assertEquals(1, events.fired.count { it is PetReleaseEvent })

        assertEquals(0, fake.levels[tiger.keys])
        assertEquals(0.0, fake.xp[tiger.keys])
    }

    @Test
    fun `redeem clamps the level`() {
        ownership().redeem(player, tiger, 99, 2.5)

        assertEquals(tiger.maxLevel, fake.levels[tiger.keys])
        assertEquals(2.5, fake.xp[tiger.keys])
    }
}
