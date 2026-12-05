package dev.zentrixfun.api;

import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Map;

/** API for registering namespaced shaped crafting recipes. */
public interface RecipeRegistry {
    boolean registerShaped(String id, List<String> shape, Map<Character, ItemStack> ingredients, ItemStack result);
    boolean unregister(String id);
    int size();
}
