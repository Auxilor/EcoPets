package com.willfp.ecopets.pets.ui

import com.willfp.ecopets.pets.service.Pet
import org.bukkit.entity.Player

/** Moving between the pet menus, so each menu can open the others without holding them. */
interface PetNavigation {
    /** The pets menu, as `/pets` opens. */
    fun openPets(player: Player)

    /** [pet]'s level menu. */
    fun openLevels(player: Player, pet: Pet)

    /** The menu confirming [pet] is withdrawn into a spawn egg. */
    fun openWithdrawConfirm(player: Player, pet: Pet)
}
