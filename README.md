# Kits

**A simple, open-source kits plugin for Minecraft 1.8.8.**

[![Minecraft](https://img.shields.io/badge/Minecraft-1.8.8-59A869.svg)](https://github.com/stevanoac/Kits)
[![Java](https://img.shields.io/badge/Java-8-ED8B00.svg)](pom.xml)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Kits is a small Spigot/Paper plugin that lets players select and equip predefined loadouts, while giving server owners an in-game editor for creating and modifying them.

I made this as a public project that anyone can use as-is, learn from, or build upon. It's intended to be a straightforward starting point for kit-based PvP servers and other minigames rather than an all-in-one kits solution.

[Showcase](#showcase) · [Getting Started](#getting-started) · [Commands](#commands) · [Configuration](#configuration) · [Building from Source](#building-from-source)

<p align="center">
  <img src="docs/media/kit-selector.png" alt="The in-game kit selector opened with /kit" width="800">
</p>

<p align="center"><sub>The player-facing kit selector.</sub></p>

## Features

- Customizable kit selector with available and locked kits.
- In-game editor for inventory contents, armor, and kit icons.
- Quick imports for inventory items, equipped armor, and active potion effects.
- Individual kit permissions and direct kit commands.
- Automatic saving when closing the inventory or armor editor.
- YAML-based kit storage, configurable menus, and chat messages.

## Showcase

### In-game editor

Create a kit from your inventory, rearrange its contents, and equip it to test your changes — all without leaving the game.

<p align="center">
  <img src="docs/media/visual-editor.gif" alt="Editing, saving and equipping a kit in-game" width="800">
</p>

### Kit selection

Players can see which kits are available to them and view a kit's description, item count, armor count, and effect count before equipping it.

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/media/locked-kits.png" alt="Available and locked kits" width="400"><br><sub>Available and locked kits</sub></td>
    <td align="center" width="50%"><img src="docs/media/kit-tooltip.png" alt="Kit tooltip showing loadout details" width="400"><br><sub>Kit information</sub></td>
  </tr>
</table>

### Quick imports

Copy your current inventory, armor, or potion effects into a kit using the editor's import buttons.

<p align="center">
  <img src="docs/media/quick-import.gif" alt="Importing the player's current loadout" width="720">
</p>

### Armor editor

Edit helmet, chestplate, leggings, and boots in dedicated equipment slots.

<p align="center">
  <img src="docs/media/armor-editor.png" alt="Helmet, chestplate, leggings and boots editor" width="640">
</p>

### Changing a kit icon

Hold an item and use the **Kit Info & Icon** control in the editor to change the kit's display icon.

<p align="center">
  <img src="docs/media/change-icon.gif" alt="Changing a kit's display icon" width="720">
</p>

## Getting Started

### Installation

Requires a **Spigot or Paper 1.8.8 server** running a compatible Java runtime (Java 8 baseline).

1. Download the plugin JAR from [GitHub Releases](https://github.com/stevanoac/Kits/releases), if available, or [build it from source](#building-from-source).
2. Place the JAR in your server's `plugins/` directory.
3. Start the server to generate the configuration files.
4. Run `/kit` to open the selector. Use `/kit edit` to open the editor as an administrator.

Commando and MenuAPI are bundled in the shaded plugin JAR, so you do not need to install them separately. An example Archer kit is generated on a fresh installation.

### Creating a kit

Arrange your inventory, equip armor, and apply any potion effects you want to include. Then run:

```text
/kit create warrior
```

Use a new kit name to avoid replacing an existing loadout. You can edit your new kit at any time:

```text
/kit edit warrior
```

Grant players `kit.warrior` through your permission plugin to let them equip it. They can select it using `/kit` or equip it directly:

```text
/kit warrior
```

> [!IMPORTANT]
> Equipping a kit (including testing one in the editor) replaces the player's existing inventory, armor, and active potion effects. Kits is intended for environments where replacing loadouts is expected, such as KitPvP or minigames. Test with items you do not need to keep.

## Commands

| Command | Description | Permission |
| :--- | :--- | :--- |
| `/kit` | Open the kit selector. | `kit.command` |
| `/kit <name>` | Equip a kit directly. | `kit.command` + kit permission |
| `/kit list` | List available and locked kits. | `kit.command` |
| `/kit help` | Show available commands. | `kit.command` |
| `/kit create <name>` | Create a kit from your current loadout. | `kit.admin` |
| `/kit edit [kit]` | Open the kit editor. | `kit.admin` |
| `/kit delete <name>` | Delete a kit. | `kit.admin` |
| `/kit give <player> <kit>` | Equip a kit on an online player. | `kit.admin` |
| `/kit reload` | Reload kits and configuration. | `kit.admin` |

`kit.command` is granted to players by default, while `kit.admin` is granted to operators. Newly created kits use `kit.<name>` by default. Individual kit permissions can be changed or removed in the kit's YAML file.

### Command previews

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/media/kit-command.png" alt="Kit command in chat" width="400"><br><sub>Kit command</sub></td>
    <td align="center" width="50%"><img src="docs/media/help-command.png" alt="Help command in chat" width="400"><br><sub>/kit help</sub></td>
  </tr>
</table>

## Configuration

Configuration files are generated in the plugin's data folder:

```text
plugins/Kits/
├── config.yml       # Chat messages and editor titles
├── menus.yml        # Kit selector layout and appearance
└── kits/
    └── archer.yml   # Example kit
```

You can manage most loadout changes through the in-game editor, or edit the YAML files directly. For example, a small kit file could look like this:

```yaml
name: warrior
displayName: "&cWarrior"
permission: "kit.warrior"
description: "A simple melee loadout."

icon:
  material: IRON_SWORD

armor:
  helmet:
    material: IRON_HELMET

contents:
  0:
    material: IRON_SWORD
  1:
    material: COOKED_BEEF
    amount: 16
```

Set `permission: ""` to remove the additional kit-specific permission requirement. The base command permission still applies. After editing files manually, run `/kit reload`.

For more examples, see the bundled [Archer kit](src/main/resources/kits/archer.yml), [menu configuration](src/main/resources/menus.yml), and [message configuration](src/main/resources/config.yml).

## Building from Source

If you'd like to modify the plugin or use it as the base for your own project, clone the repository and build it with Maven using a Java 8-compatible JDK:

```bash
git clone https://github.com/stevanoac/Kits.git
cd Kits
mvn clean package
```

The plugin JAR is generated in `target/`. Use the shaded JAR rather than the `original-` JAR.

Kits uses [Commando](https://github.com/stevanoac/Commando), my annotation-driven command framework, alongside [MenuAPI](https://github.com/nadir-gg/MenuAPI) and the [Spigot API](https://www.spigotmc.org/).

## License

Kits is released under the [MIT License](LICENSE). Feel free to use, modify, fork, or build upon the project in accordance with the license.

If you find a bug or have something to contribute, feel free to open an [issue](https://github.com/stevanoac/Kits/issues) or submit a [pull request](https://github.com/stevanoac/Kits/pulls).
