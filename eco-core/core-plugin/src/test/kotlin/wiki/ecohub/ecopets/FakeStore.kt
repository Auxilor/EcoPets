package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.core.persistence.PetKeys
import wiki.ecohub.ecopets.pets.service.PetStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import java.util.concurrent.ConcurrentHashMap

/** A [PetStore] mock that keeps one player's active pet, levels and XP in memory. */
class FakeStore {
    var activeId: String = ""
    var hidden: Boolean = false
    val levels = ConcurrentHashMap<PetKeys, Int>()
    val xp = ConcurrentHashMap<PetKeys, Double>()

    val store: PetStore = mockk {
        val idSlot = slot<String>()
        val hiddenSlot = slot<Boolean>()
        val keysSlot = slot<PetKeys>()
        val levelSlot = slot<Int>()
        val xpSlot = slot<Double>()

        every { activeId(any()) } answers { activeId }
        every { setActiveId(any(), capture(idSlot)) } answers { activeId = idSlot.captured }
        every { isHidden(any()) } answers { hidden }
        every { setHidden(any(), capture(hiddenSlot)) } answers { hidden = hiddenSlot.captured }
        every { level(any(), capture(keysSlot)) } answers { levels[keysSlot.captured] ?: 0 }
        every { setLevel(any(), capture(keysSlot), capture(levelSlot)) } answers {
            levels[keysSlot.captured] = levelSlot.captured
        }
        every { xpOf(any(), capture(keysSlot)) } answers { xp[keysSlot.captured] ?: 0.0 }
        every { setXp(any(), capture(keysSlot), capture(xpSlot)) } answers { xp[keysSlot.captured] = xpSlot.captured }
    }
}
