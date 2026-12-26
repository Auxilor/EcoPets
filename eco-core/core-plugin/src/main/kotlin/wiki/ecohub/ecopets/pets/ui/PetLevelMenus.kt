package wiki.ecohub.ecopets.pets.ui

import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetStore
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.progression.menu.ConfiguredLevelComponent
import wiki.ecohub.modules.progression.menu.levelMenu

/** Each pet's level menu. Rebuilt on reload. */
class PetLevelMenus(
    private val plugin: EcoPlugin,
    private val store: PetStore,
    private val text: PetText,
    private val navigation: PetMenusManager
) {
    @Volatile
    private var menus = emptyMap<String, Menu>()

    fun rebuild(pets: List<Pet>) {
        val title = levelTitle()

        menus = pets.associate { it.id to build(it, it.looks.levelTitle ?: title) }
    }

    fun open(player: Player, pet: Pet) {
        menus[pet.id]?.open(player)
    }

    private fun build(pet: Pet, title: String): Menu = levelMenu(
        plugin.configYml,
        title.replace(oldValue = "%pet%", newValue = pet.name),
        ConfiguredLevelComponent(
            plugin.configYml,
            pet.maxLevel,
            "pet" to pet.name,
            levelOf = { store.level(it, pet.keys) }
        ) { lines, player, level -> text.inject(lines, player, pet, forceLevel = level) }
    ) { navigation.openPets(it) }

    private fun levelTitle(): String {
        val title = plugin.langYml.getString("menu.level-title")

        if (title.isNotEmpty()) {
            return title
        }

        plugin.langYml["menu.level-title"] = DEFAULT_LEVEL_TITLE
        plugin.langYml.save()

        return plugin.langYml.getString("menu.level-title")
    }
}

private const val DEFAULT_LEVEL_TITLE = "%pet% (%page%/%max_page%)"
