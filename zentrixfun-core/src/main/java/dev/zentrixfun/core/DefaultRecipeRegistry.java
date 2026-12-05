package dev.zentrixfun.core;

import dev.zentrixfun.api.RecipeRegistry;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class DefaultRecipeRegistry implements RecipeRegistry {
    private final Set<NamespacedKey> registered = new HashSet<>();

    @Override
    public boolean registerShaped(String id, List<String> shape, Map<Character, ItemStack> ingredients, ItemStack result) {
        if (id == null || shape == null || ingredients == null || result == null || result.getType().isAir())
            throw new IllegalArgumentException("Recipe ID, shape, ingredients and result are required.");
        NamespacedKey key = NamespacedKey.fromString(id);
        if (key == null) throw new IllegalArgumentException("Invalid recipe namespaced key: " + id);
        if (registered.contains(key)) return false;
        if (shape.isEmpty() || shape.size() > 3) throw new IllegalArgumentException("Recipe shape must contain 1..3 rows.");
        int width = shape.getFirst().length();
        if (width < 1 || width > 3) throw new IllegalArgumentException("Recipe rows must be 1..3 characters wide.");
        Set<Character> used = new HashSet<>();
        for (String row : shape) {
            if (row.length() != width) throw new IllegalArgumentException("All recipe rows must have equal width.");
            for (char symbol : row.toCharArray()) if (symbol != ' ') used.add(symbol);
        }
        if (!ingredients.keySet().containsAll(used)) throw new IllegalArgumentException("Every non-space recipe symbol needs an ingredient.");

        ShapedRecipe recipe = new ShapedRecipe(key, result.clone());
        recipe.shape(shape.toArray(String[]::new));
        for (Map.Entry<Character, ItemStack> entry : ingredients.entrySet()) {
            if (entry.getValue() == null || entry.getValue().getType().isAir())
                throw new IllegalArgumentException("Recipe ingredient cannot be null or air.");
            recipe.setIngredient(entry.getKey(), new RecipeChoice.ExactChoice(entry.getValue().clone()));
        }
        boolean added = Bukkit.addRecipe(recipe);
        if (added) registered.add(key);
        return added;
    }

    @Override public boolean unregister(String id) {
        NamespacedKey key = NamespacedKey.fromString(id);
        if (key == null || !registered.remove(key)) return false;
        Bukkit.removeRecipe(key);
        return true;
    }
    @Override public int size() { return registered.size(); }
    void clear() {
        for (NamespacedKey key : Set.copyOf(registered)) Bukkit.removeRecipe(key);
        registered.clear();
    }
}
