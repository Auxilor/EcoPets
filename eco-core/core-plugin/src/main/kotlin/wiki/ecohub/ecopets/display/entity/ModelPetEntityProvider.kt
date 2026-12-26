package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.ExternalProvider

/** Registers `<prefix>:<id>` pet entities drawn by the model plugin [integrationId]. */
class ModelPetEntityProvider(
    private val prefix: String,
    private val integrationId: String,
    private val entities: PetEntityFactory,
    private val config: DisplayConfig
) : ExternalProvider {
    override fun getID(): String = prefix

    override fun onLoad(plugin: BaseEcoPlugin) {
        entities.register(prefix) { pet, texture -> ModelPetEntity(pet, integrationId, texture, config) }
    }
}
