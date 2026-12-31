package wiki.ecohub.ecopets.pets.service

import org.bukkit.NamespacedKey
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.holder.Holder

/** The effects a player gets from one level of their active pet. */
class PetLevel(
    val pet: Pet,
    val level: Int,
    override val effects: EffectList,
    override val conditions: ConditionList,
    override val id: NamespacedKey
) : Holder
