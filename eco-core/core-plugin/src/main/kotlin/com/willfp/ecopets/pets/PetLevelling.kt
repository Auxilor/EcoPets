package com.willfp.ecopets.pets

import com.willfp.ecopets.api.event.PlayerPetExpGainEvent
import com.willfp.ecopets.api.event.PlayerPetLevelUpEvent
import com.willfp.ecopets.plugin
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.LevelledKind
import wiki.ecohub.modules.progression.XpMultipliers

/**
 * EcoPets's pets as a levelled kind: `has_pet_level`, `level_up_pet`, `gain_pet_xp`,
 * `give_pet_xp` and `pet_xp_multiplier`.
 */
internal object PetLevelling : LevelledKind<Pet>(
    name = "pet",
    plural = "pets",
    levelUpEvent = PlayerPetLevelUpEvent::class.java,
    xpGainEvent = PlayerPetExpGainEvent::class.java
) {
    override fun get(id: String): Pet? = Pets.getByID(id)

    override fun all(): Collection<Pet> = Pets.values()

    override fun levelOf(player: Player, levelled: Pet): Int = player.getPetLevel(levelled)

    override fun giveXp(player: Player, levelled: Pet, amount: Double) = player.givePetExperience(levelled, amount)
}

/** This player's pet XP multiplier from permissions. */
val Player.petExperienceMultiplier: Double
    get() = XpMultipliers.multiplierOf(this, plugin)
