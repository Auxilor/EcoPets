package wiki.ecohub.ecopets.display.entity

import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.ecopets.pets.service.Pet
import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.provider.content.ExternalModelService
import wiki.ecohub.provider.content.ModelAnimation

/**
 * A pet drawn by a model from the model plugin [integrationId], from `<prefix>:<id>` with the
 * optional `idle-animation:<name>` and `move-animation:<name>` keys after it.
 */
class ModelPetEntity(
    pet: Pet,
    private val integrationId: String,
    texture: String,
    private val config: DisplayConfig
) : PetEntity(pet) {
    private val args = texture.trim().split(" ").filter { it.isNotBlank() }

    private val modelID = args.firstOrNull().orEmpty()

    private val idleAnimation = argument("idle-animation")

    private val moveAnimation = argument("move-animation")

    private var playingAnimation: String? = null

    override fun spawn(location: Location): Entity {
        val stand = emptyArmorStandAt(location, pet, isSkull = false, config)

        ExternalModelService.attachModel(entity = stand, providerId = integrationId, modelId = modelID)

        return stand
    }

    override fun tick(entity: Entity, isOwnerMoving: Boolean) {
        val next = if (isOwnerMoving) moveAnimation else idleAnimation
        if (next == playingAnimation) {
            return
        }

        playingAnimation?.let { ExternalModelService.stopAnimation(entity, null, it, true) }
        next?.let { ExternalModelService.playAnimation(entity, null, it, LOOP) }
        playingAnimation = next
    }

    private fun argument(key: String): String? =
        args.drop(1)
            .firstOrNull { it.startsWith("$key:", ignoreCase = true) }
            ?.run { substringAfter(":").takeIf { it.isNotBlank() } }

    private companion object {
        val LOOP: ModelAnimation = ModelAnimation.builder().loopMode(ModelAnimation.LoopMode.LOOP).build()
    }
}
