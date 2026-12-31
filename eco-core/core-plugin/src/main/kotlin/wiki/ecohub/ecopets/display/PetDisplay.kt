package wiki.ecohub.ecopets.display

import wiki.ecohub.ecopets.display.animation.ITEM_DISPLAY_YAW_OFFSET
import wiki.ecohub.ecopets.display.animation.PetAnimation
import wiki.ecohub.ecopets.display.entity.PetEntityFactory
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetStore
import org.bukkit.Bukkit
import org.bukkit.Chunk
import org.bukkit.entity.Entity
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.isReachable
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.game.world.isInLoadedChunk
import wiki.ecohub.ui.text.formatEco
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI

/** The entity of each online player's active pet, following them every tick. */
class PetDisplay(
    private val plugin: EcoPlugin,
    private val config: DisplayConfig,
    private val activation: ActivationService,
    private val store: PetStore,
    private val entities: PetEntityFactory
) {
    @Volatile
    private var tick = 0L

    @Volatile
    private var settings = DisplaySettings()

    private val tracked = ConcurrentHashMap<UUID, TrackedPet>()

    /** Reads the settings again and removes every pet, as the entity type may have changed. */
    fun reload() {
        settings = config.snapshot()
        shutdown()
    }

    /**
     * Ticks the pet of every player. Reading the chunk of a location loads it, so players in
     * chunks that are not loaded yet are skipped.
     */
    fun tickAll() {
        val currentTick = tick

        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(plugin) {
                val location = player.location

                if (player.isOnline && location.isInLoadedChunk && location.chunk.isEntitiesLoaded) {
                    tickPlayer(player, currentTick)
                } else {
                    remove(player.uniqueId)
                }
            }
        }

        tick++
    }

    /** The entity of [player]'s pet; null when none is spawned. */
    fun get(player: Player): Entity? = tracked[player.uniqueId]?.entity

    /** Removes every pet entity, on its own region when it is not reachable here. */
    fun shutdown() {
        for ((uuid, pet) in tracked) {
            val entity = pet.entity

            if (entity.isReachable()) {
                entity.remove()
            } else if (plugin.isEnabled) {
                plugin.scheduler.onEntity(entity).run { entity.remove() }
            }

            tracked.remove(uuid, pet)
        }
    }

    fun remove(uuid: UUID) {
        tracked.remove(uuid)?.let { pet -> pet.entity.runOwned(plugin) { pet.entity.remove() } }
    }

    /** Removes the pets in [chunk], which is unloading. */
    fun unload(chunk: Chunk) {
        val iterator = tracked.iterator()

        while (iterator.hasNext()) {
            val entity = iterator.next().value.entity

            if (entity.isReachable() && chunk == entity.location.chunk) {
                entity.remove()
                iterator.remove()
            }
        }
    }

    private fun tickPlayer(player: Player, tick: Long) {
        val hidden = activation.isHidden(player) || plugin.isDisabledIn(player.world)
        val entity = if (hidden) null else getOrNew(player)
        val pet = entity?.let { activation.active(player) }
        val gone = player.isInvisible || player.isDead || !player.isOnline

        if (hidden || pet != null && gone) {
            remove(player.uniqueId)
        }

        val trackedPet = tracked[player.uniqueId]?.takeIf { pet != null && !gone }

        if (entity != null && pet != null && trackedPet != null) {
            updateHologram(player, pet, entity, trackedPet, tick)
            move(player, pet, entity, trackedPet, tick)
            trackedPet.petEntity.tick(entity, trackedPet.isOwnerMoving(player.location, tick))
        }
    }

    private fun updateHologram(player: Player, pet: Pet, entity: Entity, trackedPet: TrackedPet, tick: Long) {
        if (!settings.showHologram) {
            if (entity.isCustomNameVisible) {
                entity.isCustomNameVisible = false
            }
            return
        }

        if (trackedPet.lastHologramUpdate < 0 || tick - trackedPet.lastHologramUpdate >= TICKS_PER_SECOND) {
            @Suppress("DEPRECATION")
            entity.customName = settings.hologramName
                .replace(oldValue = "%player%", newValue = player.displayName)
                .replace(oldValue = "%pet%", newValue = pet.name)
                .replace(oldValue = "%level%", newValue = store.level(player, pet.keys).toString())
                .formatEco(player)
            trackedPet.lastHologramUpdate = tick
        }

        if (!entity.isCustomNameVisible) {
            entity.isCustomNameVisible = true
        }
    }

    private fun move(player: Player, pet: Pet, entity: Entity, trackedPet: TrackedPet, tick: Long) {
        val isAnimated = entity is ItemDisplay && settings.playfulAnimationsEnabled
        val location = anchorLocation(player, trackedPet, settings, includeHorizontalOffset = !isAnimated)
        val motion = if (isAnimated) {
            trackedPet.animation?.getMotion(tick, settings) ?: PetMotion()
        } else {
            PetMotion(vertical = legacyBob(tick, settings))
        }

        location.y += settings.yOffset + motion.vertical

        if (isAnimated && entity is ItemDisplay) {
            addLocalOffset(location = location, sideways = motion.sideways, forward = motion.forward)
            applyTransformation(entity, trackedPet, motion, settings)
        }

        val yaw = trackedPet.desiredYaw(playerYaw = location.yaw, tick, actionYaw = motion.yaw, settings)

        if (yaw != null) {
            location.yaw = yaw
            location.pitch = 0f
        }

        if (location.world != null && trackedPet.shouldTeleport(location)) {
            entity.teleportRegionAware(location)
            yaw?.let(trackedPet::recordYaw)
        } else if (yaw != null && trackedPet.shouldRotate(yaw)) {
            entity.setRotation(yaw, 0f)
        }

        val trail = pet.looks.trail

        if (trail != null && trail.shouldSpawnOn(tick)) {
            trail.spawn(location, trailAnchorY(entity, pet, settings))
        }
    }

    // Folia: a pet left in another region by a teleport cannot be moved from here, so a new one replaces it.
    private fun getOrNew(player: Player): Entity? {
        val existing = tracked[player.uniqueId]?.takeIf { it.entity.isReachable() }
        val pet = activation.active(player)

        if (pet != existing?.pet) {
            existing?.run { entity.runOwned(plugin) { entity.remove() } }
        }

        if (existing == null || existing.entity.isDead || pet == null) {
            remove(player.uniqueId)

            if (pet == null) {
                return null
            }

            val petEntity = entities.create(pet)
            val entity = petEntity.spawn(anchorLocation(player, null, settings))
            val animation = if (entity is ItemDisplay) {
                PetAnimation(player.uniqueId, settings.playfulAnimationChance)
            } else {
                null
            }

            tracked[player.uniqueId] = TrackedPet(entity, pet, petEntity, targetYOffset(player), animation)
        }

        return tracked[player.uniqueId]?.entity
    }
}

private const val TICKS_PER_SECOND = 20L

// Null when the pet keeps the way it is already facing.
private fun TrackedPet.desiredYaw(playerYaw: Float, tick: Long, actionYaw: Float, settings: DisplaySettings): Float? =
    when {
        !settings.rotation || entity !is ItemDisplay && !pet.looks.isPlayerHead -> null
        entity is ItemDisplay && settings.playfulAnimationsEnabled ->
            animation?.getFacingYaw(playerYaw, tick, actionYaw) ?: playerYaw + ITEM_DISPLAY_YAW_OFFSET
        else -> (settings.rotationIntensity * tick / (2 * PI)).toFloat()
    }
