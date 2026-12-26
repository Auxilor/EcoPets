package wiki.ecohub.ecopets.pets.integration

import wiki.ecohub.ecopets.core.error.LoadContext
import wiki.ecohub.ecopets.core.persistence.PetDataKeys
import wiki.ecohub.ecopets.core.persistence.PetKeys
import wiki.ecohub.ecopets.core.registry.ConfigLoader
import wiki.ecohub.ecopets.pets.service.EggRecipe
import wiki.ecohub.ecopets.pets.service.Pet
import wiki.ecohub.ecopets.pets.service.PetEffects
import wiki.ecohub.ecopets.pets.service.PetEgg
import wiki.ecohub.ecopets.pets.service.PetLooks
import wiki.ecohub.ecopets.pets.service.PetProgression
import wiki.ecohub.ecopets.pets.service.PetStore
import wiki.ecohub.ecopets.pets.service.PetTrail
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.particle.Particles
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurves
import wiki.ecohub.modules.progression.level.LevelInjectable
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.placeholder.type.PlayerStaticPlaceholder

class PetLoader(
    private val plugin: EcoPlugin,
    private val keys: PetDataKeys,
    private val store: PetStore
) : ConfigLoader<Pet> {
    override fun load(id: String, config: Config, context: LoadContext): Pet {
        val name = config.getFormattedString("name")
        val description = config.getFormattedString("description")
        val progression = progression(id, config, keys.forPet(id), context)
        val egg = egg(config)

        injectPlaceholders(config, name, description, progression, egg)

        val looks = PetLooks(
            description = description,
            icon = Items.lookup(config.getString("icon")).getItem(),
            entityTexture = config.getString("entity-texture"),
            trail = trail(config.getSubsection("trail")),
            lore = PetLore(config),
            levelTitle = config.getStringOrNull("level-title")
        )

        return Pet(id, name, looks, progression, effects(config, context.violationContext), egg)
    }

    private fun progression(id: String, config: Config, petKeys: PetKeys, context: LoadContext): PetProgression {
        val parsed = LevelCurves.parse(
            config.getStringOrNull("xp-formula"),
            config.getDoublesOrNull("level-xp-requirements"),
            config.getIntOrNull("max-level"),
            startLevel = 0,
            freeFirstLevel = true
        ) { expression, level ->
            evaluateExpression(expression, placeholderContext(injectable = LevelInjectable(level - 1)))
        }

        for (problem in parsed.problems) {
            context.violation(param = problem.path, message = problem.message)
        }

        return PetProgression(
            curve = parsed.curve,
            brokenLevelWarnings = BrokenLevelWarnings(plugin.logger) { level ->
                "Pet $id: xp requirement for level $level is not usable - progression stopped there"
            },
            xpGainMethods = config.getSubsections("xp-gain-methods").mapNotNull {
                Counters.compile(it, context.violationContext.with("xp-gain-methods"))
            },
            keys = petKeys,
            holderKey = { level -> plugin.createNamespacedKey("${id}_$level") }
        )
    }

    private fun egg(config: Config): PetEgg {
        val baseItem = if (config.getBool("spawn-egg.enabled")) {
            Items.lookup(config.getString("spawn-egg.item"))
                .takeIf { it !is EmptyTestableItem }
                ?.run { getItem().clone() }
        } else {
            null
        }
        val shape = config.getStrings("spawn-egg.recipe")
        val recipe = if (baseItem != null && config.getBool("spawn-egg.craftable") && shape.isNotEmpty()) {
            EggRecipe(
                shape = shape,
                permission = config.getStringOrNull("spawn-egg.recipe-permission"),
                isShapeless = config.getBool("spawn-egg.shapeless")
            )
        } else {
            null
        }

        return PetEgg(
            baseItem = baseItem,
            name = config.getFormattedStringOrNull("spawn-egg.name"),
            lore = config.getFormattedStrings("spawn-egg.lore"),
            isWithdrawable = config.getBool("spawn-egg.withdrawable"),
            recipe = recipe
        ) {
            config.getSubsection("spawn-egg.withdraw-price")
                .takeIf { it.getBoolOrNull("enabled") != false }
                ?.let { ConfiguredPrice.create(it) }
                ?: ConfiguredPrice.FREE
        }
    }

    private fun injectPlaceholders(
        config: Config,
        name: String,
        description: String,
        progression: PetProgression,
        egg: PetEgg
    ) {
        val petKeys = progression.keys

        config.injectPlaceholders(
            PlayerStaticPlaceholder("percentage_progress") { player ->
                val progress = progression.progress(store.level(player, petKeys), store.xpOf(player, petKeys))
                (progress * PERCENT).toNiceString()
            },
            PlayerStaticPlaceholder("current_xp") { player -> store.xpOf(player, petKeys).toNiceString() },
            PlayerStaticPlaceholder("required_xp") { player ->
                progression.curve.formatXpToReach(store.level(player, petKeys) + 1, plugin)
            },
            PlayerStaticPlaceholder("description") { description },
            PlayerStaticPlaceholder("pet") { name },
            PlayerStaticPlaceholder("level") { player -> store.level(player, petKeys).toString() },
            PlayerStaticPlaceholder("level_numeral") { player -> store.level(player, petKeys).toNumeral() },
            PlayerStaticPlaceholder("withdraw_price") { player -> egg.withdrawPrice.getDisplay(player) }
        )
    }

    private fun effects(config: Config, context: ViolationContext) = PetEffects(
        effects = Effects.compile(config.getSubsections("effects"), context),
        conditions = Conditions.compile(config.getSubsections("conditions"), context),
        activateConditions = Conditions.compile(
            config.getSubsections("activate-conditions"),
            context.with("activate-conditions")
        ),
        levelUp = Effects.compileChain(
            config.getSubsections("level-up-effects"),
            NormalExecutorFactory.create(),
            context.with("level-up-effects")
        )
    )

    private fun trail(config: Config): PetTrail? = if (config.getBool("enabled")) {
        PetTrail(
            particle = Particles.lookup(config.getString("particle")),
            gap = (config.getIntOrNull("gap") ?: DEFAULT_TRAIL_GAP).coerceAtLeast(1),
            amount = (config.getIntOrNull("amount") ?: 1).coerceAtLeast(1),
            yOffset = config.getDoubleOrNull("y-offset") ?: 0.0
        )
    } else {
        null
    }
}

private const val PERCENT = 100

private const val DEFAULT_TRAIL_GAP = 2
