---
title: "Commands and Permissions"
sidebar_position: 3
---

Every EcoPets command and permission node, for giving, resetting and managing pets. Admin commands sit under `/ecopets`; player-facing ones under `/pets`.

| Command | Description | Permission |
| --- | --- | --- |
| `/ecopets` | The base command | `ecopets.command.ecopets` |
| `/ecopets reload` | Reloads the plugin | `ecopets.command.reload` |
| `/ecopets give <player> <pet>` | Give a pet | `ecopets.command.give` |
| `/ecopets giveegg <player> <pet> [level] [xp]` | Give a pet egg, optionally at a level and XP | `ecopets.command.giveegg` |
| `/ecopets reset <player> <pet>` | Reset a pet the player owns to level 1 with 0 XP | `ecopets.command.reset` |
| `/ecopets take <player> <pet>` | Take a pet away, also from offline players | `ecopets.command.take` |
| `/ecopets givexp <player> <pet> <amount>` | Give xp to a pet | `ecopets.command.givexp` |
| `/ecopets givecurrentxp <player> <amount>` | Give xp to the player's active pet | `ecopets.command.givecurrentxp` |
| `/ecopets activate <player> <pet>` | Activate a pet for another player | `ecopets.command.activateother` |
| `/ecopets deactivate <player>` | Deactivate another player's pet | `ecopets.command.deactivateother` |
| `/pets` (alias `/pet`) | Open the pets menu | `ecopets.command.pets` |
| `/pets activate <pet>` | Activate a pet | `ecopets.command.activate` |
| `/pets deactivate` | Deactivate a pet | `ecopets.command.deactivate` |

`ecopets.command.*` grants every command, and `ecopets.*` every permission.

### Additional permissions

| Permission                         | Description                                                                                         |
|------------------------------------|-----------------------------------------------------------------------------------------------------|
| `ecopets.xpmultiplier.<%increase>` | Multiply pet XP gain. The math is `1 + (<%increase> / 100)`. Example: `200` = 3x XP, `50` = 1.5x XP |
| `ecopets.xpmultiplier.50percent`   | Gives 50% more pet XP (1.5x multiplier)                                                             |
| `ecopets.xpmultiplier.double`      | Gives double pet XP (2x multiplier)                                                                 |
| `ecopets.xpmultiplier.triple`      | Gives triple pet XP (3x multiplier)                                                                 |
| `ecopets.xpmultiplier.quadruple`   | Gives quadruple pet XP (4x multiplier)                                                              |

<hr/>

## Where to go next

- **Make a pet:** [How to Make a Pet](how-to-make-a-custom-pet) to create the pets you give out.
- **Plugin config:** [Plugin Config](plugin-config) to customise the GUIs and pet entity.
