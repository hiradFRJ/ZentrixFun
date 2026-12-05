package dev.zentrixfun.api;

import org.bukkit.inventory.ItemStack;
import java.util.Collection;
import java.util.Optional;

/** Public registry for built-in and addon-provided item definitions. */
public interface ItemRegistry {
    boolean register(ItemDefinition definition);
    boolean unregister(String id);
    Optional<ItemDefinition> find(String id);
    Collection<ItemDefinition> all();
    Collection<String> categories();
    Collection<ItemDefinition> byCategory(String category);
    ItemStack createItemStack(String id);
    ItemStack createItemStack(String id, int amount);
    boolean isZentrixItem(ItemStack item);
    Optional<String> getId(ItemStack item);
    int size();
}
