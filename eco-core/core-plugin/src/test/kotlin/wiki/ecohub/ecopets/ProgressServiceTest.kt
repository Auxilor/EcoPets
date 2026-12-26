package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.event.PlayerPetExpGainEvent
import wiki.ecohub.ecopets.api.event.PlayerPetLevelUpEvent
import wiki.ecohub.ecopets.api.event.PlayerPetResetEvent
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.ProgressService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.util.logging.Logger
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ProgressServiceTest {
    private val player = mockk<Player>()
    private val tiger = pet("tiger")
    private val fake = FakeStore().apply { levels[tiger.keys] = 1 }

    private fun progress(events: RecordingEvents = RecordingEvents(), multiplier: Double = 1.0) = ProgressService(
        store = fake.store,
        ownership = OwnershipService(petServiceOf(tiger), fake.store, events),
        events = events,
        multiplierOf = { multiplier },
        logger = Logger.getAnonymousLogger()
    )

    private fun level(): Int = fake.levels[tiger.keys] ?: 0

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
    fun `xp is multiplied and fired`() {
        val events = RecordingEvents()

        progress(events, multiplier = 2.0).giveXp(player, tiger, 3.0)

        val event = events.fired.filterIsInstance<PlayerPetExpGainEvent>().single()
        assertEquals(6.0, event.amount)
        assertTrue(event.isMultiply)
        assertEquals(6.0, fake.xp[tiger.keys])
    }

    @Test
    fun `unmultiplied xp is marked`() {
        val events = RecordingEvents()

        progress(events, multiplier = 2.0).giveXp(player, tiger, 3.0, withMultipliers = false)

        val event = events.fired.filterIsInstance<PlayerPetExpGainEvent>().single()
        assertEquals(3.0, event.amount)
        assertFalse(event.isMultiply)
    }

    @Test
    fun `cancelled xp is not given`() {
        progress(RecordingEvents { it is PlayerPetExpGainEvent }).giveXp(player, tiger, 3.0)

        assertEquals(null, fake.xp[tiger.keys])
    }

    @Test
    fun `xp needs the pet owned`() {
        val events = RecordingEvents()
        fake.levels[tiger.keys] = 0

        progress(events).giveXp(player, tiger, 3.0)
        progress(events).giveExactXp(player, tiger, 3.0)

        assertTrue(events.fired.isEmpty())
        assertEquals(0, level())
    }

    @Test
    fun `non-positive xp is refused`() {
        val events = RecordingEvents()

        progress(events).giveXp(player, tiger, -5.0)
        progress(events).giveExactXp(player, tiger, 0.0)

        assertTrue(events.fired.isEmpty())
        assertEquals(1, level())
    }

    @Test
    fun `each level crossed fires once`() {
        val events = RecordingEvents()

        progress(events).giveExactXp(player, tiger, 35.0)

        assertEquals(3, level())
        assertEquals(listOf(2, 3), events.fired.filterIsInstance<PlayerPetLevelUpEvent>().map { it.level })
    }

    @Test
    fun `progress is a fraction`() {
        fake.xp[tiger.keys] = 5.0

        assertEquals(0.5, progress().progress(player, tiger))
        assertEquals(50.0, progress().percentage(player, tiger))
        assertEquals(10.0, progress().requiredXp(player, tiger))
    }

    @Test
    fun `reset goes back to level 1`() {
        fake.levels[tiger.keys] = 3
        fake.xp[tiger.keys] = 2.0

        val events = RecordingEvents()

        progress(events).reset(player, tiger)

        assertEquals(1, events.fired.count { it is PlayerPetResetEvent })
        assertEquals(1, level())
        assertEquals(0.0, fake.xp[tiger.keys])
    }
}
