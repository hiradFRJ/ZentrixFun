# ZentrixFun Commands

Command syntax is intentionally familiar to Slimefun users.

## Player commands

- `/zfun help` — list all commands.
- `/zfun guide` — open the guide's main menu.
- `/zfun search <query>` — search item names, IDs, categories, rarity and lore.
- `/zfun info <item-id>` — inspect an item definition.
- `/zfun versions` — show ZentrixFun and detected addon versions.
- `/zfun stats [player]` — display the number of ZentrixFun item stacks and total quantity in an online player's inventory.

## Administrator commands

- `/zfun open_guide` — directly open the item guide.
- `/zfun cheat` — open the catalog in cheat mode. Left-clicking an item grants one item to the admin. Right-clicking opens its detail view.
- `/zfun give <player> <item-id> [amount]` — give a registered item. Amount is limited to 1..2304.
- `/zfun reload` — reload config and custom item definitions.

## Examples

```text
/zfun guide
/zfun search amethyst
/zfun search zentrixfun:ores_iron_ingot_tier_01
/zfun info zentrixfun:ores_iron_ingot_tier_01
/zfun give Steve zentrixfun:ores_iron_ingot_tier_01 16
/zfun cheat
/zfun versions
/zfun stats
```

## Permissions

- `zentrixfun.command.guide`: default true
- `zentrixfun.command.search`: default true
- `zentrixfun.command.versions`: default true
- `zentrixfun.command.stats`: default true
- `zentrixfun.command.open_guide`: default op
- `zentrixfun.cheat.items`: default op
- `zentrixfun.stats.others`: default op
- `zentrixfun.command.reload`: default op
