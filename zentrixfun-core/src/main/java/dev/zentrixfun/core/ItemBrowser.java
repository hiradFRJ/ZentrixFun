package dev.zentrixfun.core;

import dev.zentrixfun.api.ItemDefinition;
import dev.zentrixfun.api.ItemRegistry;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.List;

final class ItemBrowser implements Listener {
    private static final int PAGE_SIZE = 45;
    private final ItemRegistry registry;

    ItemBrowser(ItemRegistry registry) { this.registry = registry; }

    void open(Player player, String category, int page) {
        String selectedCategory = category == null || category.isBlank() ? "all" : category;
        List<ItemDefinition> entries = registry.byCategory(selectedCategory).stream().toList();
        int maxPage = Math.max(0, (entries.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        BrowserHolder holder = new BrowserHolder();
        Inventory inventory = Bukkit.createInventory(holder, 54,
                ChatColor.DARK_GREEN + "ZentrixFun | " + selectedCategory + " | " + (safePage + 1));
        holder.inventory = inventory;
        holder.category = selectedCategory;
        holder.page = safePage;
        int start = safePage * PAGE_SIZE;
        for (int slot = 0; slot < PAGE_SIZE && start + slot < entries.size(); slot++)
            inventory.setItem(slot, registry.createItemStack(entries.get(start + slot).id()));
        inventory.setItem(45, button(Material.ARROW, "&ePrevious page"));
        inventory.setItem(49, button(Material.BOOK, "&a" + entries.size() + " items &7| &f" + (safePage + 1) + "/" + (maxPage + 1)));
        inventory.setItem(53, button(Material.ARROW, "&eNext page"));
        player.openInventory(inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof BrowserHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        int slot = event.getRawSlot();
        if (slot == 45) { open(player, holder.category, holder.page - 1); return; }
        if (slot == 53) { open(player, holder.category, holder.page + 1); return; }
        if (slot >= 0 && slot < PAGE_SIZE) {
            registry.getId(event.getCurrentItem()).flatMap(registry::find).ifPresent(definition -> {
                player.sendMessage(ChatColor.GREEN + definition.displayName() + ChatColor.GRAY + " [" + definition.id() + "]");
                player.sendMessage(ChatColor.GRAY + "Category: " + definition.category() + " | Rarity: " + definition.rarity());
            });
        }
    }

    private static ItemStack button(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        item.setItemMeta(meta);
        return item;
    }

    private static final class BrowserHolder implements InventoryHolder {
        private Inventory inventory;
        private String category;
        private int page;
        @Override public Inventory getInventory() { return inventory; }
    }
}
