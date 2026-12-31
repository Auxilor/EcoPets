<div align="center">

# EcoPets

**Pets that follow players, level up and give buffs.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoPets?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecopets)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoPets/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoPets/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/15502?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoPets/15502)
[![Players](https://img.shields.io/bstats/players/15502?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoPets/15502)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecopets) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Pets from config.** Copy a file, edit it and reload to make a new pet.
- **XP from anything.** Melee, mining, fishing or any other eco trigger, with multipliers and conditions.
- **Buffs from effects.** A pet can do anything the eco effects system can, and grows stronger as it levels.
- **Levels your way.** Use a fixed list of levels or an endless formula.
- **Custom models.** Works with ModelEngine and BetterModel.

## Buy

| | |
| --- | --- |
| **EcoPets** | [EcoHub](https://ecohub.wiki/resources/ecopets), [SpigotMC](https://www.spigotmc.org/resources/102693/), [BuiltByBit](https://builtbybit.com/resources/24165/), [VoxelShop](https://polymart.org/resource/2534) or [McModels](https://mcmodels.net/products/18027/ecopets/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoPets and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecopets) covers everything. Good places to start:

- [How to Make a Pet](ecohub/ecopets/how-to-make-a-custom-pet.md)
- [PlaceholderAPI](ecohub/ecopets/placeholderapi.md)
- [Commands and Permissions](ecohub/ecopets/commands-and-permissions.md)
- [Plugin Config](ecohub/ecopets/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoPets
cd EcoPets
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoPets:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoPets is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
