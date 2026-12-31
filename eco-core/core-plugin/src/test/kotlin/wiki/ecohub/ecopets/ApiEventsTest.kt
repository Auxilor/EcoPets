package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.event.PetAdoptEvent
import wiki.ecohub.ecopets.api.event.PetReleaseEvent
import wiki.ecohub.ecopets.api.event.PlayerPetActivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetDeactivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetExpGainEvent
import wiki.ecohub.ecopets.api.event.PlayerPetLevelUpEvent
import wiki.ecohub.ecopets.api.event.PlayerPetResetEvent
import wiki.ecohub.ecopets.api.event.PlayerPetSwapEvent
import wiki.ecohub.ecopets.api.event.PlayerPetWithdrawEvent
import wiki.ecohub.ecopets.pets.service.PetLevelUpEvent
import wiki.ecohub.ecopets.pets.service.PetXpGainEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ApiEventsTest {
    private val player = mockk<Player>()
    private val tiger = pet("tiger")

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
    fun `withdraw is cancellable`() {
        val event = PlayerPetWithdrawEvent(player, tiger)

        event.isCancelled = true

        assertTrue(event.isCancelled)
        assertSame(tiger, event.pet)
        assertSame(player, event.player)
    }

    @Test
    fun `reset and release carry pet`() {
        val reset = PlayerPetResetEvent(player, tiger, isAsync = false)
        val release = PetReleaseEvent(player, tiger, isAsync = false)

        assertSame(tiger, reset.pet)
        assertSame(player, reset.who)
        assertSame(tiger, release.pet)
        assertSame(player, release.who)
        assertSame(PlayerPetResetEvent.handlerList, reset.handlers)
        assertSame(PetReleaseEvent.handlerList, release.handlers)
    }

    @Test
    fun `off thread reset is async`() {
        assertTrue(PlayerPetResetEvent(player, tiger, isAsync = true).isAsynchronous)
        assertTrue(PetReleaseEvent(player, tiger, isAsync = true).isAsynchronous)
    }
}
