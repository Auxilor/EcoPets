package com.willfp.ecopets.core.api

import com.willfp.ecopets.api.EcoPetsApi
import com.willfp.ecopets.api.pet.PetsManager

/** The API, as registered with the services manager. */
class EcoPetsServices(
    override val pets: PetsManager
) : EcoPetsApi
