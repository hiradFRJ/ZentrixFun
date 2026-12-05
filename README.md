# ZentrixFun

**A data-driven industrial and magic item framework for Paper 26.3.**

ZentrixFun is a Slimefun-inspired, addon-friendly framework. It ships with a generated catalog of **12,000 unique item IDs**, a public addon API, custom item persistence, recipes, a browser GUI, and an example addon.

> Version 1.0.0 · Minecraft/Paper 26.3 · Java 25

## Modules

| Module | Purpose |
| --- | --- |
| `zentrixfun-api` | Public API contracts for item and recipe registration |
| `zentrixfun-core` | Main Paper plugin, item registry, catalog, commands, GUI and config |
| `zentrixfun-example-addon` | A small independently installable addon demonstrating the API |

## Features

- 12,000 generated catalog entries (120 families × 10 forms × 10 tiers).
- Item IDs stored in Persistent Data Containers; items remain identifiable after relogs and restarts.
- Configurable custom items in `plugins/ZentrixFun/items.yml`.
- Shaped recipes and addon registration through Bukkit's service manager.
- `/zfun` command, item browser, category filtering, admin give and reload commands.
- Permission checks and duplicate/invalid-ID validation.
- Maven multi-module build and GitHub Actions artifact publishing.
- Addons are regular Paper plugins and can be developed without modifying ZentrixFun Core.

The catalog entries use vanilla materials as their base item. A server resource pack can map their CustomModelData values to unique models; without a matching pack, their names, lore, IDs and recipes still work.

## Requirements

- Paper 26.3
- Java 25
- Maven 3.9+

## Build

```bash
mvn -B clean verify
```

Artifacts:
- `zentrixfun-core/target/ZentrixFun-1.0.0.jar`
- `zentrixfun-api/target/zentrixfun-api-1.0.0.jar`
- `zentrixfun-example-addon/target/ZentrixFun-ExampleAddon-1.0.0.jar`

## Install

1. Copy `ZentrixFun-1.0.0.jar` into the server's `plugins/` directory.
2. Start the Paper server once to create the config and custom item files.
3. Restart the server after changing `plugins/ZentrixFun/items.yml`.
4. Optional: install the example addon jar to see addon-provided items and a recipe.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/zfun` | `zentrixfun.use` | Help and status |
| `/zfun browse [category]` | `zentrixfun.use` | Browse the catalog |
| `/zfun info <item-id>` | `zentrixfun.use` | Inspect an item |
| `/zfun give <player> <item-id> [amount]` | `zentrixfun.admin` | Give a registered item |
| `/zfun reload` | `zentrixfun.admin` | Reload custom item definitions |

## Addon development

Add the ZentrixFun API and Paper API as `provided` dependencies. In your addon's `plugin.yml`, declare `depend: [ZentrixFun]`. Load the service from Bukkit's service manager and register your namespaced definitions through `api.items()`. See [Addon Development](docs/ADDON_DEVELOPMENT.md) and `zentrixfun-example-addon`.

## Custom item configuration

The core creates `plugins/ZentrixFun/items.yml`. Example:

```yaml
items:
  myserver:ancient_fragment:
    material: PRISMARINE_SHARD
    display-name: "&dAncient Fragment"
    category: relics
    rarity: EPIC
    custom-model-data: 310001
    max-stack-size: 64
    lore:
      - "&7A fragment from an older age."
```

IDs must be lowercase namespaced keys (`namespace:key`). Custom IDs cannot replace built-in or already registered addon IDs.

## Permissions

- `zentrixfun.use` (default: true)
- `zentrixfun.admin` (default: op)

## Compatibility and resources

The plugin targets Paper 26.3 and Java 25. Unique visuals require a resource pack whose item models match the generated or configured CustomModelData values. The IDs are not new vanilla Material constants.

## License

MIT. See [LICENSE](LICENSE).
