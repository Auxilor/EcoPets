package com.willfp.ecopets.core.api

import com.willfp.ecopets.api.EcoPetsApi
import com.willfp.ecopets.api.activation.PetActivationManager
import com.willfp.ecopets.api.egg.PetEggsManager
import com.willfp.ecopets.api.menu.PetMenusManager
import com.willfp.ecopets.api.ownership.PetOwnershipManager
import com.willfp.ecopets.api.pet.PetsManager
import com.willfp.ecopets.api.progress.PetProgressManager

/** The API, as registered with the services manager. */
class EcoPetsServices(
    override val pets: PetsManager,
    override val ownership: PetOwnershipManager,
    override val activation: PetActivationManager,
    override val progress: PetProgressManager,
    override val eggs: PetEggsManager,
    override val menus: PetMenusManager
) : EcoPetsApi
