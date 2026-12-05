# Item catalog

## Built-in size

The first catalog has exactly 12,000 generated definitions:

- 12 categories
- 10 families per category (120 families)
- 10 forms per family
- 10 tiers per form

Formula: `12 × 10 × 10 × 10 = 12,000`.

IDs include the category to prevent collision when a family name appears in more than one category. Example: `zentrixfun:ores_iron_shard_tier_01`.

## Vanilla models

All catalog definitions use existing vanilla item Materials. No custom texture, resource pack or CustomModelData override is required. Items remain individually identifiable because their namespaced ID is stored in PersistentDataContainer and their display name/lore are set from the definition.

The icon material is a representative vanilla item for the material family and form; it is not a new vanilla Material constant.

## Named player heads

Navigation buttons use player heads for known names such as `MHF_Chest`, `MHF_Star`, `MHF_Question`, `MHF_ArrowLeft` and `MHF_ArrowRight`. Profiles are looked up asynchronously. If the skin profile cannot be resolved, a regular vanilla Material icon is displayed so the menu remains usable offline.

## Server-defined items

Edit `plugins/ZentrixFun/items.yml`:

```yaml
items:
  myserver:ancient_fragment:
    material: PRISMARINE_SHARD
    display-name: "&dAncient Fragment"
    category: relics
    rarity: EPIC
    max-stack-size: 16
    lore:
      - "&7A fragment from an older age."
```

The `custom-model-data` option remains available for servers that intentionally use their own pack, but the built-in catalog does not set it.
