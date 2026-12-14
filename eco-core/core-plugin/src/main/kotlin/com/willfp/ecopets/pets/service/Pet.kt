package com.willfp.ecopets.pets.service

import com.willfp.ecopets.api.pet.Pet as PetApi
import com.willfp.ecopets.core.persistence.PetKeys
import wiki.ecohub.core.registry.KRegistrable
import java.util.Objects
import java.util.concurrent.ConcurrentHashMap

/** One loaded pet config. */
class Pet(
    override val id: String,
    override val name: String,
    val looks: PetLooks,
    val progression: PetProgression,
    val effects: PetEffects,
    val egg: PetEgg
) : PetApi, KRegistrable {
    private val levels = ConcurrentHashMap<Int, PetLevel>()

    override val description: String
        get() = looks.description

    override val maxLevel: Int
        get() = progression.curve.maxLevel

    val keys: PetKeys
        get() = progression.keys

    /** The effects holder for [level] of this pet. */
    fun getLevel(level: Int): PetLevel = levels.computeIfAbsent(level) {
        PetLevel(this, it, effects.effects, effects.conditions, progression.holderKey(it))
    }

    override fun equals(other: Any?): Boolean = other is Pet && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)
}
