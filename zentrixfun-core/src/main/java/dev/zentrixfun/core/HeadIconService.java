package dev.zentrixfun.core;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Uses real Minecraft player-head skins identified by their Mojang account names.
 * Profile lookups are asynchronous; vanilla Material icons are used until a profile
 * has been resolved (or whenever the server cannot reach the profile service).
 */
final class HeadIconService {
    private final Map<String, UUID> profileIds = new ConcurrentHashMap<>();

    void preload(String... names) {
        for (String name : names) {
            try {
                PlayerProfile unresolved = Bukkit.createProfile(name);
                unresolved.update().whenComplete((profile, error) -> {
                    if (error == null && profile != null && profile.getUniqueId() != null) {
                        profileIds.put(name.toLowerCase(java.util.Locale.ROOT), profile.getUniqueId());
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
        UUID profileId = profileIds.get(playerName.toLowerCase(java.util.Locale.ROOT));
        if (rawMeta instanceof SkullMeta skullMeta && profileId != null) {
            try {
                OfflinePlayer owner = Bukkit.getOfflinePlayer(profileId);
                if (skullMeta.setOwningPlayer(owner)) {
                    item.setItemMeta(skullMeta);
                    applyText(item, title, lore);
                    return item;
                }
            } catch (RuntimeException ignored) {
                // A stale/invalid skin profile should never make a menu unavailable.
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
