package dev.zentrixfun.api;

import org.bukkit.Material;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** Immutable definition of a ZentrixFun item. */
public record ItemDefinition(String id, Material material, String displayName, String category,
                             String rarity, List<String> lore, int customModelData, int maxStackSize) {
    private static final Pattern ID_PATTERN = Pattern.compile("[a-z0-9._-]{1,64}:[a-z0-9/._-]{1,128}");

    public ItemDefinition {
        Objects.requireNonNull(id, "id");
        id = id.toLowerCase(Locale.ROOT).trim();
        if (!ID_PATTERN.matcher(id).matches()) throw new IllegalArgumentException("Invalid namespaced item ID: " + id);
        Objects.requireNonNull(material, "material");
        // Avoid Material.isAir() here: Paper's runtime registry is not initialized in plain unit tests.
        if (material.name().equals("AIR") || material.name().endsWith("_AIR"))
            throw new IllegalArgumentException("Air cannot be used as an item material.");
        Objects.requireNonNull(displayName, "displayName");
        if (displayName.isBlank()) throw new IllegalArgumentException("displayName cannot be blank.");
        Objects.requireNonNull(category, "category");
        if (category.isBlank()) throw new IllegalArgumentException("category cannot be blank.");
        Objects.requireNonNull(rarity, "rarity");
        lore = List.copyOf(lore == null ? List.of() : lore);
        if (customModelData < 0) throw new IllegalArgumentException("customModelData cannot be negative.");
        if (maxStackSize < 1 || maxStackSize > 99) throw new IllegalArgumentException("maxStackSize must be between 1 and 99.");
    }
}
