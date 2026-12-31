package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.core.persistence.PetDataKeys
import wiki.ecohub.ecopets.pets.service.EggService
import wiki.ecohub.ecopets.pets.service.PetService
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.editItemMeta
import wiki.ecohub.game.item.getPersistentData
import wiki.ecohub.game.item.lookup.LookupArgParser
import wiki.ecohub.game.lookup.LookupArg
import java.util.function.Predicate

/** `pet-level:<level>` on a spawn egg lookup: the level the egg holds. */
@LookupArg(
    usage = "pet-level:<level>",
    description = "Sets the level of the pet in the egg.",
    example = "ecopets:tiger_spawn_egg pet-level:10",
    appliesTo = "Pet spawn eggs"
)
class ArgParserPetLevel(
    private val keys: PetDataKeys,
    private val pets: PetService,
    private val eggs: EggService
) : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val level = args.firstOrNull { it.startsWith("pet-level:") }
            ?.run { substringAfter(":").toIntOrNull() }
            ?: return null

        item.editItemMeta<ItemMeta> { meta ->
            meta.persistentDataContainer.set(keys.eggLevel, PersistentDataType.INTEGER, level)
            eggs.refreshText(meta, keys, pets)
        }

        return Predicate { eggs.levelOf(it) == level }
    }

    override fun serializeBack(item: ItemStack): String? =
        item.getPersistentData(keys.eggLevel, PersistentDataType.INTEGER)?.let { "pet-level:$it" }
}
