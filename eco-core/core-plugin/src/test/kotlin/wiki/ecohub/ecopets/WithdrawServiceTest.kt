package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.event.PlayerPetDeactivateEvent
import wiki.ecohub.ecopets.api.event.PlayerPetWithdrawEvent
import wiki.ecohub.ecopets.pets.model.WithdrawResult
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.EggService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.WithdrawService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.util.concurrent.CopyOnWriteArrayList
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.ConfiguredPrice

class WithdrawServiceTest {
    private val player = mockk<Player>()
    private val egg = mockk<ItemStack>()
    private val price = mockk<ConfiguredPrice>(relaxed = true) { every { canAfford(any()) } returns true }
    private val tiger = pet("tiger", baseItem = mockk(), withdrawPrice = price)
    private val fake = FakeStore().apply {
        levels[tiger.keys] = 3
        xp[tiger.keys] = 4.0
        activeId = "tiger"
    }
    private val given = CopyOnWriteArrayList<ItemStack>()

    private fun withdrawals(
        events: RecordingEvents = RecordingEvents(),
        vararg pets: Pet = arrayOf(tiger)
    ): WithdrawService {
        val service = petServiceOf(*pets)
        val eggs = mockk<EggService> { every { make(any(), 3, 4.0) } returns egg }
        val activation = ActivationService(service, fake.store, OwnershipService(service, fake.store, events), events)

        return WithdrawService(activation, eggs, fake.store, events) { _, item -> given += item }
    }

    @Test
    fun `withdraw gives the egg`() {
        assertEquals(WithdrawResult.OK, withdrawals().withdraw(player, tiger))
        assertEquals(listOf(egg), given)
        assertEquals(0, fake.levels[tiger.keys])
        assertEquals(0.0, fake.xp[tiger.keys])
        assertEquals("", fake.activeId)
        verify { price.pay(player) }
    }

    @Test
    fun `no active pet is refused`() {
        assertEquals(WithdrawResult.NO_ACTIVE, withdrawals().check(player, null))
    }

    @Test
    fun `eggless pets are refused`() {
        val plain = pet("plain", withdrawPrice = price)

        assertEquals(WithdrawResult.NOT_WITHDRAWABLE, withdrawals(RecordingEvents(), plain).check(player, plain))
    }

    @Test
    fun `unaffordable is refused`() {
        every { price.canAfford(player) } returns false

        assertEquals(WithdrawResult.CANNOT_AFFORD, withdrawals().withdraw(player, tiger))
        assertTrue(given.isEmpty())
    }

    @Test
    fun `inactive pet is refused`() {
        fake.activeId = ""

        assertEquals(WithdrawResult.NO_ACTIVE, withdrawals().withdraw(player, tiger))
    }

    @Test
    fun `cancelled deactivate keeps it`() {
        val events = RecordingEvents { it is PlayerPetDeactivateEvent }

        assertEquals(WithdrawResult.CANCELLED, withdrawals(events).withdraw(player, tiger))
        assertEquals(3, fake.levels[tiger.keys])
        assertTrue(given.isEmpty())
    }

    @Test
    fun `cancelled withdraw keeps it`() {
        val events = RecordingEvents { it is PlayerPetWithdrawEvent }

        assertEquals(WithdrawResult.CANCELLED, withdrawals(events).withdraw(player, tiger))
        assertEquals("tiger", fake.activeId)
        assertTrue(given.isEmpty())
    }
}
