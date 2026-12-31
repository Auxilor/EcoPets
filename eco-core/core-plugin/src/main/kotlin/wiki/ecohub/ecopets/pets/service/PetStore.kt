package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.ecopets.core.persistence.PetDataKeys
import wiki.ecohub.ecopets.core.persistence.PetKeys
import org.bukkit.OfflinePlayer
import wiki.ecohub.game.entity.player.profile

/** Reads and writes players' active pets, levels and XP. */
class PetStore(private val keys: PetDataKeys) {
    /** The ID of [player]'s active pet, or empty when none is active. */
    fun activeId(player: OfflinePlayer): String = player.profile.read(keys.activePet)

    fun setActiveId(player: OfflinePlayer, id: String) {
        player.profile.write(keys.activePet, id)
    }

    fun isHidden(player: OfflinePlayer): Boolean = player.profile.read(keys.hidePet)

    fun setHidden(player: OfflinePlayer, hidden: Boolean) {
        player.profile.write(keys.hidePet, hidden)
    }

    fun level(player: OfflinePlayer, petKeys: PetKeys): Int = player.profile.read(petKeys.level)

    fun setLevel(player: OfflinePlayer, petKeys: PetKeys, level: Int) {
        player.profile.write(petKeys.level, level)
    }

    fun xpOf(player: OfflinePlayer, petKeys: PetKeys): Double = player.profile.read(petKeys.xp)

    fun setXp(player: OfflinePlayer, petKeys: PetKeys, xp: Double) {
        player.profile.write(petKeys.xp, xp)
    }
}
