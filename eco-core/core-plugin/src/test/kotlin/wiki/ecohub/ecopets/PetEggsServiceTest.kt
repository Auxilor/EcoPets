package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.EggService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.PetEggsService
import wiki.ecohub.ecopets.pets.service.WithdrawService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.ConfiguredPrice
import java.util.concurrent.CopyOnWriteArrayList

class PetEggsServiceTest {
    private val player = mockk<Player>()
    private val item = mockk<ItemStack>()
    private val price = mockk<ConfiguredPrice>(relaxed = true) { every { canAfford(any()) } returns true }
    private val tiger = pet("tiger", baseItem = mockk(), withdrawPrice = price)
    private val removed = pet("removed")
    private val fake = FakeStore().apply { levels[tiger.keys] = 2 }
    private val given = CopyOnWriteArrayList<ItemStack>()
    private val eggs = mockk<EggService> {
        every { make(tiger, any(), any()) } returns item
        every { petOf(item) } returns tiger
        every { levelOf(item) } returns 3
        every { xpOf(item) } returns 4.0
    }

    private fun api(): PetEggsService {
        val events = RecordingEvents()
        val pets = petServiceOf(tiger)
        val activation = ActivationService(pets, fake.store, OwnershipService(pets, fake.store, events), events)
        val withdrawals = WithdrawService(activation, eggs, fake.store, events) { _, egg -> given += egg }

        return PetEggsService(pets, eggs, activation, withdrawals)
    }

    @Test
    fun `eggs are made and read`() {
        assertSame(item, api().makeEgg(tiger, 3, 4.0))
        assertNull(api().makeEgg(removed))
        assertSame(tiger, api().getPet(item))
        assertEquals(3, api().getLevel(item))
        assertEquals(4.0, api().getXp(item))
    }

    @Test
    fun `active pet is withdrawn`() {
        fake.activeId = "tiger"

        assertTrue(api().withdraw(player))
        assertEquals(listOf(item), given)
        assertEquals(0, fake.levels[tiger.keys])
    }

    @Test
    fun `no active pet no withdraw`() {
        assertFalse(api().withdraw(player))
        assertTrue(given.isEmpty())
    }
}
