package dev.zentrixfun.core;

import dev.zentrixfun.api.ItemDefinition;
import dev.zentrixfun.api.ItemRegistry;
import org.bukkit.Material;
import java.util.List;
import java.util.Locale;

/** Deterministic catalog: 12 categories × 10 families × 10 forms × 10 tiers. */
final class BuiltinCatalog {
    static final int EXPECTED_ITEMS = 12_000;
    private static final List<String> FORMS = List.of("chunk", "dust", "shard", "crystal", "ingot", "plate", "gear", "core", "powder", "block");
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
        int familyIndex = 0;
        for (Family family : FAMILIES) {
            for (String materialName : family.materials()) {
                for (int formIndex = 0; formIndex < FORMS.size(); formIndex++) {
                    String form = FORMS.get(formIndex);
                    for (int tier = 1; tier <= 10; tier++) {
                        // Category is part of the key so repeated names (e.g. "solar") never collide.
                        String id = "zentrixfun:" + family.category() + "_" + materialName + "_" + form + "_tier_" + String.format(Locale.ROOT, "%02d", tier);
                        String display = title(materialName) + " " + title(form) + " &8(Tier " + tier + ")";
                        String rarity = rarity(tier);
                        int modelData = 100_000 + (familyIndex * FORMS.size() * 10) + (formIndex * 10) + tier;
                        ItemDefinition definition = new ItemDefinition(id, materialFor(form), display, family.category(), rarity,
                            List.of("&8ZentrixFun Catalog", "&7Category: &f" + family.category(),
                                "&7Family: &f" + materialName.replace('_', ' '), "&7Tier: &f" + tier, "&7Rarity: &f" + rarity),
                            modelData, 64);
                        if (registry.register(definition)) registered++;
                    }
                }
                familyIndex++;
            }
        }
        return registered;
    }

    private static Material materialFor(String form) {
        return switch (form) {
            case "chunk" -> Material.RAW_IRON;
            case "dust", "powder" -> Material.GLOWSTONE_DUST;
            case "shard", "crystal" -> Material.AMETHYST_SHARD;
            case "ingot" -> Material.IRON_INGOT;
            case "plate", "gear" -> Material.IRON_NUGGET;
            case "core" -> Material.HEART_OF_THE_SEA;
            case "block" -> Material.IRON_BLOCK;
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
