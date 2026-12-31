package wiki.ecohub.ecopets.core.api

import wiki.ecohub.ecopets.api.EcoPetsApi
import wiki.ecohub.ecopets.api.activation.PetActivationManager
import wiki.ecohub.ecopets.api.egg.PetEggsManager
import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.api.ownership.PetOwnershipManager
import wiki.ecohub.ecopets.api.pet.PetsManager
import wiki.ecohub.ecopets.api.progress.PetProgressManager

/** The API, as registered with the services manager. */
class EcoPetsServices(
    override val pets: PetsManager,
    override val ownership: PetOwnershipManager,
    override val activation: PetActivationManager,
    override val progress: PetProgressManager,
    override val eggs: PetEggsManager,
    override val menus: PetMenusManager
) : EcoPetsApi
