package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList

/** The effects a pet gives while active, what it needs to be activated, and its level-up chain. */
class PetEffects(
    val effects: EffectList,
    val conditions: ConditionList,
    val activateConditions: ConditionList,
    val levelUp: Chain?
)
