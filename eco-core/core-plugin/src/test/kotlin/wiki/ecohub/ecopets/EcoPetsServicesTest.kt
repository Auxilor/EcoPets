package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.api.activation.PetActivationManager
import wiki.ecohub.ecopets.api.egg.PetEggsManager
import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.api.ownership.PetOwnershipManager
import wiki.ecohub.ecopets.api.progress.PetProgressManager
import wiki.ecohub.ecopets.core.api.EcoPetsServices
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class EcoPetsServicesTest {
    @Test
    fun `every manager is exposed`() {
        val pets = petServiceOf(pet("tiger"))
        val ownership = mockk<PetOwnershipManager>()
        val activation = mockk<PetActivationManager>()
        val progress = mockk<PetProgressManager>()
        val eggs = mockk<PetEggsManager>()
        val menus = mockk<PetMenusManager>()

        val api = EcoPetsServices(pets, ownership, activation, progress, eggs, menus)

        assertSame(pets, api.pets)
        assertSame(ownership, api.ownership)
        assertSame(activation, api.activation)
        assertSame(progress, api.progress)
        assertSame(eggs, api.eggs)
        assertSame(menus, api.menus)
    }

    @Test
    fun `pets are found by id`() {
        val tiger = pet("tiger")
        val pets = petServiceOf(tiger)

        assertEquals(listOf(tiger), pets.getPets())
        assertSame(tiger, pets.getPet("tiger"))
        assertNull(pets.getPet("wolf"))
    }

    @Test
    fun `loaded finds by id`() {
        val tiger = pet("tiger")
        val pets = petServiceOf(tiger)

        assertSame(tiger, pets.loaded(pet("tiger")))
        assertNull(pets.loaded(pet("wolf")))
    }
}
