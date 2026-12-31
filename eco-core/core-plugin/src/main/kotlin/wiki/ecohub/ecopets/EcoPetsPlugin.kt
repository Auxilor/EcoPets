package wiki.ecohub.ecopets

import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecopets.api.EcoPetsApi
import wiki.ecohub.ecopets.api.menu.PetMenusManager
import wiki.ecohub.ecopets.commands.ecoPetsCommand
import wiki.ecohub.ecopets.commands.petsCommand
import wiki.ecohub.ecopets.core.api.EcoPetsServices
import wiki.ecohub.ecopets.core.error.LoadReport
import wiki.ecohub.ecopets.core.event.BukkitEventDispatcher
import wiki.ecohub.ecopets.core.lifecycle.LifecycleManager
import wiki.ecohub.ecopets.core.persistence.PetDataKeys
import wiki.ecohub.ecopets.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecopets.core.registry.CategoryOptions
import wiki.ecohub.ecopets.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecopets.display.DisplayConfig
import wiki.ecohub.ecopets.display.PetDisplay
import wiki.ecohub.ecopets.display.PetDisplayListener
import wiki.ecohub.ecopets.display.PetDisplayTick
import wiki.ecohub.ecopets.display.entity.ModelPetEntityProvider
import wiki.ecohub.ecopets.display.entity.PetEntityFactory
import wiki.ecohub.ecopets.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.ecopets.pets.integration.ArgParserPetLevel
import wiki.ecohub.ecopets.pets.integration.ArgParserPetXp
import wiki.ecohub.ecopets.pets.integration.AutoDeactivate
import wiki.ecohub.ecopets.pets.integration.PetHolders
import wiki.ecohub.ecopets.pets.integration.PetLevelling
import wiki.ecohub.ecopets.pets.integration.PetLoader
import wiki.ecohub.ecopets.pets.integration.PetPlaceholders
import wiki.ecohub.ecopets.pets.integration.PetRegistrations
import wiki.ecohub.ecopets.pets.integration.PetSettings
import wiki.ecohub.ecopets.pets.integration.SpawnEggListener
import wiki.ecohub.ecopets.pets.service.ActivationService
import wiki.ecohub.ecopets.pets.service.EggService
import wiki.ecohub.ecopets.pets.service.OwnershipService
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetActivationService
import wiki.ecohub.ecopets.pets.service.PetEggsService
import wiki.ecohub.ecopets.pets.service.PetOwnershipService
import wiki.ecohub.ecopets.pets.service.PetProgressService
import wiki.ecohub.ecopets.pets.service.PetService
import wiki.ecohub.ecopets.pets.service.PetServices
import wiki.ecohub.ecopets.pets.service.PetStore
import wiki.ecohub.ecopets.pets.service.ProgressService
import wiki.ecohub.ecopets.pets.service.WithdrawService
import wiki.ecohub.ecopets.pets.service.XpBindingService
import wiki.ecohub.ecopets.pets.ui.PetExperienceBar
import wiki.ecohub.ecopets.pets.ui.PetIcons
import wiki.ecohub.ecopets.pets.ui.PetLevelMenus
import wiki.ecohub.ecopets.pets.ui.PetMenuSlots
import wiki.ecohub.ecopets.pets.ui.PetText
import wiki.ecohub.ecopets.pets.ui.PetWithdrawals
import wiki.ecohub.ecopets.pets.ui.PetsMenu
import wiki.ecohub.ecopets.pets.ui.WithdrawConfirmMenu
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.progression.xp.XpMultipliers
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerSpecificHolderProvider
import wiki.ecohub.ecopets.api.pet.Pet as PetApi

/** Composition root: wiring only. */
class EcoPetsPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val keys = PetDataKeys(this)
    private val settings = PetSettings(this)
    private val store = PetStore(keys)

    private val petRegistry = ConfigDrivenRegistry<Pet>(
        id = "pet",
        directory = "pets",
        displayName = "pets",
        loader = PetLoader(this, keys, store),
        report = report,
        options = CategoryOptions(
            legacyLocation = LegacyLocation(filename = "pets.yml", section = "pets"),
            onBeforeReload = ::unregister
        )
    )

    private val pets = PetService(petRegistry)
    private val ownership = OwnershipService(pets, store, BukkitEventDispatcher)
    private val activation = ActivationService(pets, store, ownership, BukkitEventDispatcher)
    private val progress = ProgressService(
        store = store,
        ownership = ownership,
        events = BukkitEventDispatcher,
        multiplierOf = { XpMultipliers.multiplierOf(it, this) },
        logger = logger
    )
    private val experienceBar = PetExperienceBar(this, pets, activation, store, progress)
    private val eggs = EggService(keys, pets)
    private val services = PetServices(pets, ownership, activation, progress, eggs)
    private val levelling = PetLevelling(pets, store, progress)
    private val xpBindings = XpBindingService { pet ->
        levelling.accumulatorFor(this, pet) { activation.isActive(it, pet) }
    }
    private val registrations = PetRegistrations(this, store, eggs)

    private val displayConfig = DisplayConfig(this)
    private val entities = PetEntityFactory(displayConfig)
    private val display = PetDisplay(this, displayConfig, activation, store, entities)

    private val text = PetText(this, store, progress)
    private val navigation = Navigation()
    private val icons = PetIcons(this, store, activation, text)
    private val withdrawService = WithdrawService(activation, eggs, store, BukkitEventDispatcher) { player, egg ->
        player.giveOrDrop(egg)
    }
    private val withdrawals = PetWithdrawals(this, withdrawService)
    private val petsMenu = PetsMenu(
        plugin = this,
        ownership = ownership,
        activation = activation,
        icons = icons,
        slots = PetMenuSlots(this, activation, icons, settings, withdrawals, navigation),
        settings = settings
    )
    private val levelMenus = PetLevelMenus(this, store, text, navigation)
    private val withdrawConfirmMenu = WithdrawConfirmMenu(this, withdrawals, navigation)

    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val lifecycle = LifecycleManager(
        this,
        listOf(AutoDeactivate(this, activation, settings), PetDisplayTick(display, displayConfig))
    )

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(petRegistry)

    override fun handleEnable() {
        EffectsSystemRegistrations(this, levelling, text, services, display::get).register()

        Items.registerArgParser(ArgParserPetLevel(keys, pets, eggs))
        Items.registerArgParser(ArgParserPetXp(keys, pets, eggs))

        registerSpecificHolderProvider<Player>(PetHolders(activation, ::isDisabledIn)::holders)

        server.servicesManager.register(
            EcoPetsApi::class.java,
            EcoPetsServices(
                pets = pets,
                ownership = PetOwnershipService(pets, ownership, activation),
                activation = PetActivationService(pets, ownership, activation),
                progress = PetProgressService(pets, store, ownership, progress),
                eggs = PetEggsService(pets, eggs, activation, withdrawService),
                menus = navigation
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        xpBindings.bind(pets.getPets())
        registrations.register(pets.getPets())
        petsMenu.rebuild()
        levelMenus.rebuild(pets.getPets())
        display.reload()
        experienceBar.reload()
        placeholderRegistrar.registerAll(listOf(PetPlaceholders(pets, store, ownership, activation, progress)))
        lifecycle.restart()

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun handleDisable() {
        lifecycle.stop()
        display.shutdown()
    }

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> = listOf(
        @IntegrationInfo(description = "EcoPets pet models", category = "models")
        ExternalProviderLoader("ModelEngine") {
            ModelPetEntityProvider(
                prefix = "modelengine",
                integrationId = "model-engine",
                entities = entities,
                config = displayConfig
            )
        },
        @IntegrationInfo(description = "EcoPets pet models", category = "models")
        ExternalProviderLoader("BetterModel") {
            ModelPetEntityProvider(
                prefix = "bettermodel",
                integrationId = "better-model",
                entities = entities,
                config = displayConfig
            )
        }
    )

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoPetsCommand(services),
        petsCommand(services, navigation)
    )

    override fun loadListeners(): List<Listener> = listOf(
        SpawnEggListener(this, eggs, store, ownership, settings),
        PetDisplayListener(display),
        experienceBar
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_pets") { petRegistry.all().size },
        EcoMetricsChart.SimplePie("pet_entity_enabled") { enabled("pet-entity.enabled") },
        EcoMetricsChart.SimplePie("pet_hologram_enabled") { enabled("pet-entity.show-hologram") },
        EcoMetricsChart.SimplePie("auto_deactivate_on_fail") { enabled("auto-deactivate-on-condition-fail") },
        EcoMetricsChart.SimplePie("level_up_messages") { enabled("level-up.message.enabled") }
    )

    private fun enabled(path: String): String = if (configYml.getBool(path)) "enabled" else "disabled"

    private fun unregister() {
        xpBindings.unbindAll()
        registrations.unregisterAll()
    }

    private inner class Navigation : PetMenusManager {
        override fun openPets(player: Player) {
            petsMenu.open(player)
        }

        override fun openLevels(player: Player, pet: PetApi) {
            pets.loaded(pet)?.let { levelMenus.open(player, it) }
        }

        override fun openWithdrawConfirm(player: Player, pet: PetApi) {
            pets.loaded(pet)?.let { withdrawConfirmMenu.open(player, it) }
        }
    }
}
