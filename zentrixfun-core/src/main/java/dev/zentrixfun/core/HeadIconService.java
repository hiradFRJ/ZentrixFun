package dev.zentrixfun.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Uses real Minecraft player-head skins identified by their Mojang account names.
 * Profile lookups are asynchronous; vanilla Material icons are used until a profile
 * has been resolved (or whenever the server cannot reach the profile service).
 */
final class HeadIconService {
    private final Map<String, PlayerProfile> profiles = new ConcurrentHashMap<>();

    void preload(String... names) {
        for (String name : names) {
            try {
                CompletableFuture<? extends PlayerProfile> update = Bukkit.createProfile(name).update();
                update.whenComplete((profile, error) -> {
                    if (error == null && profile != null) {
                        profiles.put(name.toLowerCase(java.util.Locale.ROOT), profile);
                    }
                });
            } catch (RuntimeException ignored) {
                // Offline mode / unavailable profile service: vanilla icon fallback remains valid.
            }
        }
    }

    ItemStack create(String playerName, Material fallback, String title, List<String> lore) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta rawMeta = item.getItemMeta();
        if (rawMeta instanceof SkullMeta skullMeta) {
            PlayerProfile profile = profiles.get(playerName.toLowerCase(java.util.Locale.ROOT));
            if (profile != null) {
                try {
                    skullMeta.setPlayerProfile(profile);
                    item.setItemMeta(skullMeta);
                    applyText(item, title, lore);
                    return item;
                } catch (RuntimeException ignored) {
                    // A stale/invalid skin profile should never make a menu unavailable.
                }
            }
        }
        item = new ItemStack(fallback);
        applyText(item, title, lore);
        return item;
    }

    private static void applyText(ItemStack item, String title, List<String> lore) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.setDisplayName(color(title));
        meta.setLore(lore.stream().map(HeadIconService::color).toList());
        item.setItemMeta(meta);
    }

    private static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
