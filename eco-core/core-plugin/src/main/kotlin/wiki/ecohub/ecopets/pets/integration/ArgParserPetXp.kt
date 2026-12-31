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

/** `pet-xp:<xp>` on a spawn egg lookup: the XP the egg holds. */
@LookupArg(
    usage = "pet-xp:<xp>",
    description = "Sets the XP of the pet in the egg.",
    example = "ecopets:tiger_spawn_egg pet-xp:250",
    appliesTo = "Pet spawn eggs"
)
class ArgParserPetXp(
    private val keys: PetDataKeys,
    private val pets: PetService,
    private val eggs: EggService
) : LookupArgParser {
    override fun parseArguments(args: Array<out String>, item: ItemStack): Predicate<ItemStack>? {
        val xp = args.firstOrNull { it.startsWith("pet-xp:") }
            ?.run { substringAfter(":").toDoubleOrNull() }
            ?: return null

        item.editItemMeta<ItemMeta> { meta ->
            meta.persistentDataContainer.set(keys.eggXp, PersistentDataType.DOUBLE, xp)
            eggs.refreshText(meta, keys, pets)
        }

        return Predicate { eggs.xpOf(it) == xp }
    }

    override fun serializeBack(item: ItemStack): String? =
        item.getPersistentData(keys.eggXp, PersistentDataType.DOUBLE)?.let { "pet-xp:$it" }
}
