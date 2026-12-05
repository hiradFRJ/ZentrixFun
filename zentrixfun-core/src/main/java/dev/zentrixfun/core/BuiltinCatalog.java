package dev.zentrixfun.core;

import dev.zentrixfun.api.ItemDefinition;
import dev.zentrixfun.api.ItemRegistry;
import org.bukkit.Material;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.HashSet;

/** Data-driven catalog with 12,000 unique namespaced IDs and vanilla item models. */
final class BuiltinCatalog {
    static final int EXPECTED_ITEMS = 12_000;
    private static final List<String> FORMS = List.of(
            "chunk", "dust", "shard", "crystal", "ingot",
            "plate", "gear", "core", "powder", "block"
    );

    private static final List<Family> FAMILIES = List.of(
        new Family("ores", List.of("iron","copper","tin","silver","gold","platinum","titanium","uranium","osmium","mythril")),
        new Family("gems", List.of("ruby","sapphire","emerald","topaz","amethyst","opal","onyx","jade","peridot","moonstone")),
        new Family("crystals", List.of("ember","frost","storm","void","solar","lunar","arcane","prism","echo","astral")),
        new Family("alloys", List.of("bronze","brass","steel","damascus","invar","electrum","constantan","rose_gold","stainless","celestial")),
        new Family("flora", List.of("aether_leaf","glowroot","moon_blossom","sunpetal","crystal_moss","ember_fern","frost_bloom","star_lichen","wind_orchid","void_vine")),
        new Family("fauna", List.of("phoenix","griffin","wyrm","kraken","roc","hydra","unicorn","basilisk","pegasus","leviathan")),
        new Family("machinery", List.of("cogwheel","piston","rotor","capacitor","coil","servo","turbine","actuator","regulator","transmitter")),
        new Family("components", List.of("circuit","processor","transistor","resistor","diode","inductor","conductor","insulator","filter","antenna")),
        new Family("arcana", List.of("rune","sigil","glyph","totem","relic","charm","orb","seal","tablet","focus")),
        new Family("food", List.of("wheat","apple","carrot","potato","berry","cocoa","vanilla","honey","mushroom","melon")),
        new Family("building", List.of("marble","granite","basalt","slate","limestone","quartzite","obsidian","travertine","sandstone","shale")),
        new Family("energy", List.of("redstone","steam","solar","wind","kinetic","thermal","hydro","geothermal","plasma","quantum"))
    );

    private BuiltinCatalog() {}

    static int register(ItemRegistry registry) {
        int registered = 0;
        Set<String> generatedIds = new HashSet<>();
        for (Family family : FAMILIES) {
            for (String materialName : family.materials()) {
                for (String form : FORMS) {
                    for (int tier = 1; tier <= 10; tier++) {
                        String id = createId(family.category(), materialName, form, tier);
                        if (!generatedIds.add(id)) {
                            throw new IllegalStateException("Duplicate built-in catalog ID: " + id);
                        }
                        String display = title(materialName) + " " + title(form) + " &8(Tier " + tier + ")";
                        String rarity = rarity(tier);
                        ItemDefinition definition = new ItemDefinition(
                                id, vanillaMaterialFor(family.category(), materialName, form),
                                display, family.category(), rarity,
                                List.of("&8ZentrixFun Catalog", "&7Category: &f" + family.category(),
                                        "&7Family: &f" + materialName.replace('_', ' '),
                                        "&7Form: &f" + form, "&7Tier: &f" + tier,
                                        "&7Rarity: &f" + rarity,
                                        "&8Vanilla Minecraft model"),
                                0, 64
                        );
                        if (registry.register(definition)) {
                            registered++;
                        } else {
                            throw new IllegalStateException("Catalog ID already registered: " + id);
                        }
                    }
                }
            }
        }
        if (registered != EXPECTED_ITEMS || generatedIds.size() != EXPECTED_ITEMS) {
            throw new IllegalStateException("Expected " + EXPECTED_ITEMS + " unique built-in items, got "
                    + registered + " registered and " + generatedIds.size() + " unique IDs.");
        }
        return registered;
    }

    static String createId(String category, String family, String form, int tier) {
        return "zentrixfun:" + category + "_" + family + "_" + form + "_tier_" + String.format(Locale.ROOT, "%02d", tier);
    }

    private static Material vanillaMaterialFor(String category, String family, String form) {
        return switch (form) {
            case "chunk" -> switch (family) {
                case "iron" -> Material.RAW_IRON;
                case "copper" -> Material.RAW_COPPER;
                case "gold" -> Material.RAW_GOLD;
                case "coal" -> Material.COAL;
                default -> Material.RAW_GOLD;
            };
            case "dust" -> switch (family) {
                case "redstone" -> Material.REDSTONE;
                case "coal" -> Material.COAL;
                case "blaze" -> Material.BLAZE_POWDER;
                default -> Material.GLOWSTONE_DUST;
            };
            case "shard" -> switch (category) {
                case "gems" -> switch (family) {
                    case "ruby", "topaz" -> Material.REDSTONE;
                    case "emerald", "jade", "peridot" -> Material.EMERALD;
                    case "sapphire", "lapis" -> Material.LAPIS_LAZULI;
                    default -> Material.DIAMOND;
                };
                case "crystals" -> Material.AMETHYST_SHARD;
                default -> Material.PRISMARINE_SHARD;
            };
            case "crystal" -> switch (category) {
                case "gems" -> Material.DIAMOND;
                case "crystals", "arcana" -> Material.AMETHYST_SHARD;
                default -> Material.ECHO_SHARD;
            };
            case "ingot" -> switch (family) {
                case "iron" -> Material.IRON_INGOT;
                case "copper" -> Material.COPPER_INGOT;
                case "gold" -> Material.GOLD_INGOT;
                case "platinum", "titanium", "osmium", "mythril" -> Material.NETHERITE_INGOT;
                case "bronze", "brass", "steel", "damascus", "invar", "electrum" -> Material.IRON_INGOT;
                default -> Material.GOLD_INGOT;
            };
            case "plate" -> Material.IRON_NUGGET;
            case "gear" -> Material.CHAIN;
            case "core" -> switch (category) {
                case "arcana", "crystals" -> Material.ECHO_SHARD;
                case "energy" -> Material.NETHER_STAR;
                default -> Material.HEART_OF_THE_SEA;
            };
            case "powder" -> switch (category) {
                case "energy" -> Material.BLAZE_POWDER;
                case "arcana" -> Material.GLOWSTONE_DUST;
                default -> Material.SUGAR;
            };
            case "block" -> switch (family) {
                case "iron", "steel" -> Material.IRON_BLOCK;
                case "copper" -> Material.COPPER_BLOCK;
                case "gold" -> Material.GOLD_BLOCK;
                case "diamond" -> Material.DIAMOND_BLOCK;
                case "emerald" -> Material.EMERALD_BLOCK;
                case "quartz" -> Material.QUARTZ_BLOCK;
                default -> Material.AMETHYST_BLOCK;
            };
            default -> Material.STONE;
        };
    }

    private static String rarity(int tier) {
        if (tier >= 9) return "LEGENDARY";
        if (tier >= 7) return "EPIC";
        if (tier >= 5) return "RARE";
        if (tier >= 3) return "UNCOMMON";
        return "COMMON";
    }

    private static String title(String input) {
        StringBuilder result = new StringBuilder();
        for (String part : input.replace('_', ' ').split(" ")) {
            if (part.isEmpty()) continue;
            if (!result.isEmpty()) result.append(' ');
            result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return result.toString();
    }

    private record Family(String category, List<String> materials) {}
}
