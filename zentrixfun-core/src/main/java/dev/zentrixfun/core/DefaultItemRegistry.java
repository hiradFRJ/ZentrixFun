package dev.zentrixfun.core;

import dev.zentrixfun.api.ItemDefinition;
import dev.zentrixfun.api.ItemRegistry;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

final class DefaultItemRegistry implements ItemRegistry {
    private final NamespacedKey itemIdKey;
    private final ConcurrentMap<String, ItemDefinition> definitions = new ConcurrentHashMap<>();

    DefaultItemRegistry(Plugin plugin) {
        this.itemIdKey = new NamespacedKey(plugin, "item_id");
    }

    @Override public boolean register(ItemDefinition definition) {
        return definitions.putIfAbsent(definition.id(), definition) == null;
    }
    @Override public boolean unregister(String id) {
        return id != null && definitions.remove(normalize(id)) != null;
    }
    @Override public Optional<ItemDefinition> find(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(definitions.get(normalize(id)));
    }
    @Override public Collection<ItemDefinition> all() {
        return definitions.values().stream().sorted(Comparator.comparing(ItemDefinition::id)).toList();
    }
    @Override public Collection<String> categories() {
        return definitions.values().stream().map(ItemDefinition::category).collect(Collectors.toCollection(TreeSet::new));
    }
    @Override public Collection<ItemDefinition> byCategory(String category) {
        if (category == null || category.equalsIgnoreCase("all")) return all();
        return definitions.values().stream().filter(item -> item.category().equalsIgnoreCase(category))
                .sorted(Comparator.comparing(ItemDefinition::id)).toList();
    }
    @Override public ItemStack createItemStack(String id) { return createItemStack(id, 1); }
    @Override public ItemStack createItemStack(String id, int amount) {
        ItemDefinition definition = find(id).orElseThrow(() -> new IllegalArgumentException("Unknown ZentrixFun item: " + id));
        int safeAmount = Math.max(1, Math.min(amount, definition.maxStackSize()));
        ItemStack stack = new ItemStack(definition.material(), safeAmount);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(color(definition.displayName()));
        meta.setLore(definition.lore().stream().map(DefaultItemRegistry::color).toList());
        if (definition.customModelData() > 0) meta.setCustomModelData(definition.customModelData());
        meta.setMaxStackSize(definition.maxStackSize());
        meta.getPersistentDataContainer().set(itemIdKey, PersistentDataType.STRING, definition.id());
        stack.setItemMeta(meta);
        return stack;
    }
    @Override public boolean isZentrixItem(ItemStack item) { return getId(item).isPresent(); }
    @Override public Optional<String> getId(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return Optional.empty();
        String id = item.getItemMeta().getPersistentDataContainer().get(itemIdKey, PersistentDataType.STRING);
        return id == null ? Optional.empty() : Optional.of(id);
    }
    @Override public int size() { return definitions.size(); }

    private static String normalize(String id) { return id.toLowerCase(Locale.ROOT).trim(); }
    private static String color(String text) { return ChatColor.translateAlternateColorCodes('&', text); }
}
