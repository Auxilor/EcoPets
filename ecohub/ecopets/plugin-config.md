---
title: "Plugin Config"
sidebar_position: 4
---

This is the main `config.yml` for EcoPets, found at `/plugins/EcoPets/config.yml`. It controls the pet GUIs, the floating pet entity, the experience bar, level-up messages, and storage. Apply changes by running `/ecopets reload`.

:::warning
Changing `use-local-storage` switches the storage backend, so it needs a full server restart to take effect, not just a reload.
:::

## Withdrawing pets

The `gui.withdraw-pet` section sets the **Withdraw Pet** button in `/pets`, which turns the player's active pet into a spawn egg. Set `enabled: false` to hide the button. `confirm` sets the menu that asks the player to confirm first; set `confirm.enabled: false` to withdraw on the first click. Use `%withdraw_price%` in the button lore to show the cost.

`pet-egg.redeem-conflict` sets what happens when a player uses an egg for a pet they already own:

| Value | Behaviour |
| --- | --- |
| `keep-higher` | The egg replaces the owned pet only if its level is higher, or the same level with more XP |
| `reject` | The egg is never used if the pet is already owned |

Which pets can be withdrawn, and the cost, are set per pet. See [How to Make a Pet](how-to-make-a-custom-pet#withdrawing).

## Default config.yml

```yaml
#
# EcoPets
# by Auxilor
#

# Even if eco is set up to use a database, you can
# force EcoPets to save to local storage to disable
# cross-server sync.
use-local-storage: false

# Worlds that EcoPets should be disabled in.
disabled-in-worlds: []

# XP only applies to pets a player has actually adopted. Granting XP for a pet a player has
# not adopted - through the give_pet_xp effect or the API - does nothing and logs a warning;
# it does not silently adopt the pet.

discover-recipes: true

# How redeeming a pet egg behaves when the player ALREADY owns that pet:
# keep-higher - overwrite only if the egg's level is higher than the owned level, or the same level with more XP, else reject
# reject - never redeem if the pet is already owned (player must withdraw theirs first)
pet-egg:
  redeem-conflict: keep-higher

# If a pet should be automatically deactivated when its activate-conditions are no longer met.
auto-deactivate-on-condition-fail: true

gui:

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - black_stained_glass_pane
    pattern:
      - "111101111"
      - "111111111"
      - "100000001"
      - "100000001"
      - "100000001"
      - "101000111"

  pet-area:
    top-left:
      row: 3
      column: 2
    bottom-right:
      row: 5
      column: 8

  pet-info:
    row: 1
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    no-active:
      name: "&cNo Active Pet"
      lore:
        - ""
        - "&cYou do not currently have a pet active"
        - "&fPick one from the options below!"
        - ""
      item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19

    active:
      name: "%pet% &fLvl. &a%level%"
      lore:
        - "%description%"
        - "&f"
        - "&fEffects:"
        - "%effects%"
        - ""
        - "&fProgress:"
        - "&8» &e%percentage_progress%%"
        - "&8» &e%current_xp%&8/&7%required_xp% &fXP"
        - ""
        - "&eClick to view Level Progression!"

      # By default, the lore for the max level is the same,
      # but you can change this if you want.
      max-level-lore:
        - "%description%"
        - "&f"
        - "&fEffects:"
        - "%effects%"
        - ""
        - "&fProgress:"
        - "&8» &e%percentage_progress%%"
        - "&8» &e%current_xp%&8/&7%required_xp% &fXP"
        - ""
        - "&eClick to view Level Progression!"

  pet-icon:
    name: "%pet% &fLvl. &a%level%"
    lore:
      - "%description%"
      - "&f"
      - "&fEffects:"
      - "%effects%"
      - ""
      - "&fProgress:"
      - "&8» &e%percentage_progress%%"
      - "&8» &e%current_xp%&8/&7%required_xp% &fXP"

    # By default, the lore for the max level is the same,
    # but you can change this if you want.
    max-level-lore:
      - "%description%"
      - "&f"
      - "&fEffects:"
      - "%effects%"
      - ""
      - "&fProgress:"
      - "&8» &e%percentage_progress%%"
      - "&8» &e%current_xp%&8/&7%required_xp% &fXP"

    active-lore:
      - ""
      - "&cThis pet is already active!"

    not-active-lore:
      - ""
      - "&eClick to activate this pet!"

    click:
      enabled: true
      sound: ui_button_click
      pitch: 1
      volume: 1
      category: UI

  page-change-sound:
    enabled: true
    sound: ui_button_click
    pitch: 1
    volume: 1
    category: UI

  prev-page:
    item: arrow
    name: "&fPrevious Page"
    location:
      row: 6
      column: 4
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  next-page:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    location:
      row: 6
      column: 6
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  close:
    enabled: true
    item: barrier
    name: "&cClose"
    location:
      row: 6
      column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  deactivate-pet:
    item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTRiZDlhNDViOTY4MWNlYTViMjhjNzBmNzVhNjk1NmIxZjU5NGZlYzg0MGI5NjA3Nzk4ZmIxZTcwNzc2NDQzMCJ9fX0=
    name: "&cDeactivate Pet"
    location:
      row: 6
      column: 2
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  withdraw-pet:
    enabled: true
    item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19
    name: "&cWithdraw Pet"
    lore:
      - "&7Withdraw your active pet into an egg"
      - "&7you can trade or give to others."
      - ""
      - "&cYou will lose all progress on this pet!"
      - "&7Cost: &e%withdraw_price%"
    location:
      row: 6
      column: 3
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    confirm:
      enabled: true
      title: "&cConfirm Withdrawal"

      mask:
        materials:
          - black_stained_glass_pane
        pattern:
          - "111111111"
          - "100000001"
          - "111111111"

      confirm:
        item: lime_stained_glass_pane
        name: "&aConfirm Withdrawal"
        lore:
          - "&7Withdraw your active pet into an egg."
        row: 2
        column: 3
        locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
        sound:
          enabled: true
          sound: ui_button_click
          pitch: 1
          volume: 1
          category: UI
      cancel:
        item: red_stained_glass_pane
        name: "&cCancel"
        lore: [ ]
        row: 2
        column: 7
        locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
        sound:
          enabled: true
          sound: ui_button_click
          pitch: 1
          volume: 1
          category: UI

      # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
      custom-slots: [ ]

  toggle:
    hide-pet:
      item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTI1YjhlZWQ1YzU2NWJkNDQwZWM0N2M3OWMyMGQ1Y2YzNzAxNjJiMWQ5YjVkZDMxMDBlZDYyODNmZTAxZDZlIn19fQ==
      name: "&cHide Pet"
      lore:
        - "&f"
        - "&eClick to hide your pet"
    show-pet:
      item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjNmNzliMjA3ZDYxZTEyMjUyM2I4M2Q2MTUwOGQ5OWNmYTA3OWQ0NWJmMjNkZjJhOWE1MTI3ZjkwNzFkNGIwMCJ9fX0=
      name: "&aShow Pet"
      lore:
        - "&f"
        - "&eClick to show your pet"
    location:
      row: 6
      column: 8
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    # Minimum time between toggles, in milliseconds. Prevents lag from spam-clicking.
    cooldown: 500

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

level-gui:

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"

  progression-slots:
    # To set the order of the pattern,
    # Use 1-9 and then a-z: a goes after 9.
    pattern:
      - "109ab0jkl"
      - "2080c0i0m"
      - "3070d0h0n"
      - "4560efg0o"
      - "00000000p"
      - "00000000q"

    # If the amount of the item should be the level.
    level-as-amount: true

    page-change-sound:
      enabled: true
      sound: ui_button_click
      pitch: 1
      volume: 1
      category: UI

    prev-page:
      item: arrow
      name: "&fPrevious Page"
      location:
        row: 6
        column: 4
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    next-page:
      item:
        active: arrow
        inactive: gray_dye
      name:
        active: "&fNext Page"
        inactive: "&7Next Page"
      location:
        row: 6
        column: 6
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    close:
      enabled: true
      item: barrier
      name: "&cClose"
      location:
        row: 6
        column: 5
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    unlocked:
      item: lime_stained_glass_pane
      name: "%pet% &fLvl. &a%level%"
      lore:
        - "&f"
        - "&fRewards:"
        - "%rewards%"
        - "&f"
        - "&aUNLOCKED"
    in-progress:
      item: yellow_stained_glass_pane
      name: "%pet% &fLvl. &a%level%"
      lore:
        - "&f"
        - "&fRewards:"
        - "%rewards%"
        - "&f"
        - "&fProgress:"
        - "&8» &e%percentage_progress%%"
        - "&8» &e%current_xp%&8/&7%required_xp% &fXP"

      # By default, the lore for the max level is the same,
      # but you can change this if you want.
      max-level-lore:
        - "&f"
        - "&fRewards:"
        - "%rewards%"
        - "&f"
        - "&fProgress:"
        - "&8» &e%percentage_progress%%"
        - "&8» &e%current_xp%&8/&7%required_xp% &fXP"
    locked:
      item: red_stained_glass_pane
      name: "%pet% &fLvl. &a%level%"
      lore:
        - "&f"
        - "&fRewards:"
        - "%rewards%"

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

pet-entity:
  enabled: true # If you disable this, there will be no floating pets.
  show-hologram: true # If the pet's name should be shown above the pet.
  name: "%player%&f's %pet%&f (Lvl. %level%)"
  location-x-offset: 0.75 # How far the pet should be from the player on the X axis (Default: 0.75).
  location-y-offset: 0.0 # How far the pet should be from the player on the Y axis (Default: 0.0).
  location-z-offset: 0.75 # How far the pet should be from the player on the Z axis (Default: 0.75).
  bobbing: true # If the pet should bob up and down.
  bobbing-intensity: 1 # How much the pet should bob up and down (Default: 0.15).
  rotation: true # If the pet should rotate/spin.
  rotation-intensity: 20 # How fast the pet should rotate/spin (Default: 20).
  scale: 1 # Scale of the pet head entity only. (Default: 1, Min: 0.0625, Max: 16).
  item-display:
    enabled: false
    teleport-duration: 3 # Client-side movement and squash smoothing in ticks (0-59).
    playful-animations:
      enabled: true # Enable all ItemDisplay pet animations.
      chance: 25 # Chance per second to start a playful animation (0-100).


# Show pet progress and level on the vanilla experience bar.
# This is display only: real experience and levels are not changed.
exp-bar:
  # If the experience bar should be overridden.
  enabled: false
  # permanent: always show the active pet.
  # temporary: show the pet for a short time after gaining pet xp.
  mode: temporary
  # How long the pet is shown for in temporary mode (in milliseconds).
  duration: 2500
  # The priority against experience bars from other plugins. The highest priority active bar is shown.
  priority: 30

level-up:
  message:
    enabled: true
    message:
      - "&f"
      - " &#d977c2You levelled up your %pet%&#d977c2 pet to &eLevel %level%&#d977c2!"
      - "&f"
      - " &#d977c2&lREWARDS:"
      - " %level_up_messages%"
      - "&f"
  sound:
    enabled: true
    sound: entity_player_levelup
    pitch: 1.3
    volume: 0.8
    category: PLAYER
```

## Showing pets on the experience bar

Set `exp-bar.enabled: true` to show pet progress and level on the vanilla experience bar. The bar shows the player's active pet.

| Mode | What it does |
|---|---|
| `permanent` | Always shows the active pet. Players see their real experience when they have no active pet. |
| `temporary` | Shows the pet for `duration` after each pet XP gain, then goes back to real experience. |

This is display only, so real experience and levels never change. Players see their real level while an enchanting table or anvil is open, because those menus use it for costs.

If EcoSkills or EcoJobs also use the experience bar, the one with the highest `priority` shows. A permanent bar hides every bar with a lower priority, so give a temporary bar the higher number.

:::warning
While the pet shows, it also hides experience bar values sent by other plugins, such as countdowns.
:::

<hr/>

## Where to go next

- **Make a pet:** [How to Make a Pet](how-to-make-a-custom-pet) for per-pet config.
- **Custom GUI slots:** [Custom GUI Slots](https://hub.auxilor.io/wiki/eco/pages) to add your own slots to the menus.
- **Commands:** [Commands and Permissions](commands-and-permissions) for reloading, giving, and resetting pets.
