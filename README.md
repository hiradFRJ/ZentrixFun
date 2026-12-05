# ZentrixFun

**A data-driven industrial and magic item framework for Paper 26.3.**

ZentrixFun is a Slimefun-inspired, addon-friendly framework. Version 1.0.0 includes a catalog of **12,000 unique item IDs**, a public addon API, persistent custom items, shaped recipe registration, protected guide menus and an independently installable example addon.

> Paper 26.3 · Java 25 · ZentrixFun 1.0.0

## Modules

| Module | Purpose |
| --- | --- |
| `zentrixfun-api` | Public addon API for custom items and shaped recipes |
| `zentrixfun-core` | Catalog, persistent item registry, commands, menus and config |
| `zentrixfun-example-addon` | A working independent addon |

## No resource pack required

Catalog items use existing vanilla Minecraft item models (ore, ingot, shard, crystal, block and other built-in materials). Their identity, translated display name, lore and namespace ID are stored in item metadata and PersistentDataContainer. The catalog does **not** rely on CustomModelData or custom textures.

Menu navigation icons use Minecraft player heads resolved asynchronously by known account names (for example MHF utility heads). When a profile is unavailable/offline, a vanilla item icon is used instead.

## 12,000 unique built-in items

The built-in catalog is generated deterministically:

`12 categories × 10 families × 10 forms × 10 tiers = 12,000`.

IDs are category-qualified and collision-checked before registration. Duplicate IDs are rejected by the registry; a duplicate built-in catalog ID fails startup rather than silently reducing the catalog.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/zfun help` | `zentrixfun.use` | List commands |
| `/zfun guide` | `zentrixfun.command.guide` | Open the main guide menu |
| `/zfun open_guide` | `zentrixfun.command.open_guide` | Open the guide directly (admin) |
| `/zfun search <query>` | `zentrixfun.command.search` | Search IDs, names, categories and lore |
| `/zfun info <item-id>` | `zentrixfun.command.search` | Show item details |
| `/zfun versions` | `zentrixfun.command.versions` | List Core and installed addons |
| `/zfun stats [player]` | `zentrixfun.command.stats` | Count ZentrixFun items in inventory |
| `/zfun cheat` | `zentrixfun.cheat.items` | Open admin item browser; click to grant |
| `/zfun give <player> <item-id> [amount]` | `zentrixfun.cheat.items` | Give registered items |
| `/zfun reload` | `zentrixfun.command.reload` | Reload config and custom item definitions |

The command layout follows the familiar Slimefun command pattern: guide, open_guide, search, versions, stats, cheat and give. See [Commands](docs/COMMANDS.md).

## GUI safety

Every menu is a virtual, owner-bound inventory. All click events are cancelled before button actions are evaluated, including shift-click, number-key swaps, offhand swaps, double-click collection, cursor actions, drops and creative inventory clicks. All drag events are cancelled while a ZentrixFun menu is open. Drops and hand swaps are also blocked during menu use. Menu items are never extracted: registered button actions (such as page navigation or an explicitly permission-gated cheat grant) are the only interactions.

See [GUI Security](docs/GUI_SECURITY.md).

## Build

Requirements: Java 25, Maven 3.9+.

```bash
mvn --batch-mode clean verify
```

Artifacts:
- `zentrixfun-core/target/ZentrixFun-1.0.0.jar`
- `zentrixfun-api/target/zentrixfun-api-1.0.0.jar`
- `zentrixfun-example-addon/target/ZentrixFun-ExampleAddon-1.0.0.jar`

## Install

1. Place `ZentrixFun-1.0.0.jar` in the Paper server's `plugins/` directory.
2. Start the server once.
3. Use `/zfun guide` to open the catalog.

## Addons

Add `zentrixfun-api` and Paper API as Maven `provided` dependencies, declare `depend: [ZentrixFun]` in `plugin.yml`, and register namespaced `ItemDefinition` values via `ZentrixFunAPI`. See [Addon Development](docs/ADDON_DEVELOPMENT.md).

## License

MIT. See [LICENSE](LICENSE).
