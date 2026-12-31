package wiki.ecohub.ecopets.api.menu

import wiki.ecohub.ecopets.api.pet.Pet
import org.bukkit.entity.Player

/** Opening the pet menus. */
interface PetMenusManager {
    /** The pets menu, as `/pets` opens. */
    fun openPets(player: Player)

    /** [pet]'s level menu. */
    fun openLevels(player: Player, pet: Pet)

    /** [pet]'s withdraw confirmation menu. */
    fun openWithdrawConfirm(player: Player, pet: Pet)
}
