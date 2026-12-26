package wiki.ecohub.ecopets.pets.service

import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.counter.Counter

/** Binds each pet's XP gain methods, so the triggers they listen for give XP. */
class XpBindingService(private val accumulatorFor: (Pet) -> Accumulator) {
    @Volatile
    private var bound = emptyList<Counter>()

    /** Unbinds what was bound before, then binds [pets]' XP gain methods. */
    fun bind(pets: List<Pet>) {
        unbindAll()

        bound = pets.flatMap { pet ->
            val accumulator = accumulatorFor(pet)
            pet.progression.xpGainMethods.onEach { it.bind(accumulator) }
        }
    }

    fun unbindAll() {
        bound.forEach(Counter::unbind)
        bound = emptyList()
    }
}
