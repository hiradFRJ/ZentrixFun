# Item catalog

## Built-in size

The first catalog has exactly 12,000 generated definitions:

- 12 categories
- 10 material families per category (120 families total)
- 10 item forms per family
- 10 tiers per form

Formula: `12 × 10 × 10 × 10 = 12,000`.

IDs are stable, namespaced, and category-qualified. Example: `zentrixfun:ores_iron_shard_tier_01`.

The catalog is generated during startup from a fixed source list, rather than represented as 12,000 source files. This keeps the project fast to build and easy to extend.

## Visual appearance

Every item is a real ItemStack based on a vanilla Material and carries its ZentrixFun ID in the PersistentDataContainer. A CustomModelData number is assigned to built-in definitions. A resource pack is required to map those model values to unique textures/models. Without a resource pack, each item still has its own identity, name, lore, category, rarity and recipe behavior.

## Server-defined items

Edit `plugins/ZentrixFun/items.yml`:

```yaml
items:
  myserver:ancient_fragment:
    material: PRISMARINE_SHARD
    display-name: "&dAncient Fragment"
    category: relics
    rarity: EPIC
    custom-model-data: 310001
    max-stack-size: 16
    lore:
      - "&7A fragment from an older age."
```

Run `/zfun reload` to reload this file. Custom IDs cannot replace built-in items or items already registered by addons.
