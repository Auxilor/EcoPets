package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.core.plugin.EcoPlugin

/** The config.yml values the pets slice reads. */
class PetSettings(private val plugin: EcoPlugin) {
    /** `auto-deactivate-on-condition-fail`. */
    val autoDeactivate: Boolean
        get() = plugin.configYml.getBool("auto-deactivate-on-condition-fail")

    /** If `pet-egg.redeem-conflict` is `reject`: an owned pet is never replaced by an egg. */
    val rejectsEggConflicts: Boolean
        get() = plugin.configYml.getString("pet-egg.redeem-conflict").lowercase() == "reject"

    /** `gui.toggle.cooldown`, in milliseconds. */
    val toggleCooldown: Int
        get() = plugin.configYml.getIntOrNull("gui.toggle.cooldown") ?: DEFAULT_TOGGLE_COOLDOWN

    /** `gui.withdraw-pet.enabled`. */
    val withdrawEnabled: Boolean
        get() = plugin.configYml.getBoolOrNull("gui.withdraw-pet.enabled") != false

    /** `gui.withdraw-pet.confirm.enabled`. */
    val withdrawConfirm: Boolean
        get() = plugin.configYml.getBoolOrNull("gui.withdraw-pet.confirm.enabled") != false
}

private const val DEFAULT_TOGGLE_COOLDOWN = 500
