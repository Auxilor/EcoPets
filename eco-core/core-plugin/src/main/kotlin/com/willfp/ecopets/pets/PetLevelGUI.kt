package com.willfp.ecopets.pets

import com.willfp.ecopets.plugin
import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.progression.ConfiguredLevelComponent
import wiki.ecohub.modules.progression.levelMenu

class PetLevelGUI(
    private val pet: Pet
) {
    private val menu: Menu = levelMenu(
        plugin.configYml,
        levelTitle().replace(oldValue = "%pet%", newValue = pet.name),
        ConfiguredLevelComponent(
            plugin.configYml,
            pet.maxLevel,
            "pet" to pet.name,
            levelOf = { it.getPetLevel(pet) }
        ) { lines, player, level -> pet.injectPlaceholdersInto(lines, player, forceLevel = level) }
    ) { PetsGUI.open(it) }

    fun open(player: Player) {
        menu.open(player)
    }

    private fun levelTitle(): String = plugin.langYml.getString("menu.level-title").takeIf { it.isNotEmpty() } ?: run {
        plugin.langYml["menu.level-title"] = "%pet% (%page%/%max_page%)"
        plugin.langYml.save()
        plugin.langYml.getString("menu.level-title")
    }
}
