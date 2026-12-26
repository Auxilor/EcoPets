package wiki.ecohub.ecopets

import wiki.ecohub.ecopets.core.event.EventDispatcher
import wiki.ecohub.ecopets.core.persistence.PetKeys
import wiki.ecohub.ecopets.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetEffects
import wiki.ecohub.ecopets.pets.service.PetEgg
import wiki.ecohub.ecopets.pets.service.PetLooks
import wiki.ecohub.ecopets.pets.service.PetProgression
import wiki.ecohub.ecopets.pets.service.PetService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.rules.condition.ConditionList
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Logger

fun pet(
    id: String = "tiger",
    requirements: List<Double> = listOf(10.0, 20.0),
    baseItem: ItemStack? = null,
    withdrawPrice: ConfiguredPrice = mockk(),
    activateConditions: ConditionList = mockk { every { isEmpty() } returns true }
): Pet = Pet(
    id = id,
    name = id.replaceFirstChar { it.uppercase() },
    looks = PetLooks(description = "A pet", icon = mockk(), entityTexture = "texture", trail = null, lore = mockk()),
    progression = PetProgression(
        curve = LevelCurve.Requirements(requirements, startLevel = 0, freeFirstLevel = true),
        brokenLevelWarnings = BrokenLevelWarnings(Logger.getAnonymousLogger()) { "broken $it" },
        xpGainMethods = emptyList(),
        keys = PetKeys(mockk(), mockk()),
        holderKey = { mockk() }
    ),
    effects = PetEffects(mockk(), mockk(), activateConditions, null),
    egg = PetEgg(baseItem, null, emptyList(), isWithdrawable = true, recipe = null) { withdrawPrice }
)

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}

/** A registry mock holding [values], found by ID. */
fun <T : KRegistrable> registryOf(vararg values: T): ConfigDrivenRegistry<T> = mockk {
    every { all() } returns values.toList()
    every { find(any()) } answers { values.firstOrNull { value -> value.id == firstArg<String?>() } }
    every { ids() } returns values.map { it.id }
}

fun petServiceOf(vararg pets: Pet): PetService = PetService(registryOf(*pets))
