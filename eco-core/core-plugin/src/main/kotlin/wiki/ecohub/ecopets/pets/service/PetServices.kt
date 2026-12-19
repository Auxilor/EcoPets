package wiki.ecohub.ecopets.pets.service

/** What the commands and libreforge nodes read and change. */
class PetServices(
    val pets: PetService,
    val ownership: OwnershipService,
    val activation: ActivationService,
    val progress: ProgressService,
    val eggs: EggService
)
