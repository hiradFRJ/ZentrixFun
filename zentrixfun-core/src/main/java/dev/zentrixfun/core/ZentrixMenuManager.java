package dev.zentrixfun.core;

import dev.zentrixfun.api.ItemDefinition;
import dev.zentrixfun.api.ItemRegistry;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * All ZentrixFun menus are virtual, owner-bound menus.
 *
 * Every click while one is open is denied (including clicks in the player's own
 * inventory). Only explicitly registered button actions are executed. No menu item
 * is ever moved to a cursor or player inventory by an InventoryClick/Drag action.
 */
final class ZentrixMenuManager implements Listener {
    private static final int PAGE_SIZE = 45;
    private static final int[] CATEGORY_SLOTS = {10, 12, 14, 16, 19, 21, 23, 25, 28, 30, 32, 34};

    private final ZentrixFunPlugin plugin;
    private final ItemRegistry registry;
    private final HeadIconService heads;

    ZentrixMenuManager(ZentrixFunPlugin plugin, ItemRegistry registry, HeadIconService heads) {
        this.plugin = plugin;
        this.registry = registry;
        this.heads = heads;
    }

    boolean isMenuOpen(Player player) {
        return player.getOpenInventory().getTopInventory().getHolder() instanceof MenuHolder;
    }

    void openMain(Player player) {
        MenuHolder holder = create(player, 54, "&2&lZentrixFun &8» &aMain Menu");
        fillBorder(holder, Material.BLACK_STAINED_GLASS_PANE);

        button(holder, 20, heads.create("MHF_Chest", Material.BOOK, "&a&lItem Guide",
                List.of("&7Browse every registered item", "&eClick to open")), p -> openCategories(p, false));
        button(holder, 22, heads.create("MHF_Star", Material.ENDER_CHEST, "&b&lAll Items",
                List.of("&7Open the complete 12,000+ item catalog", "&eClick to browse")),
                p -> openItems(p, "all", "", 0, false));
        button(holder, 24, heads.create("MHF_Question", Material.COMPASS, "&e&lSearch Items",
                List.of("&7Search by name, ID, category or rarity", "&f/zfun search <query>")),
                p -> p.sendMessage(color("&eUse &f/zfun search <query> &eto search the catalog.")));

        button(holder, 30, item(Material.WRITABLE_BOOK, "&d&lCommands",
                "&7/zfun help", "&7/zfun guide", "&7/zfun search <query>", "&7/zfun versions"),
                ZentrixFunPlugin::sendHelp);
        button(holder, 32, item(Material.KNOWLEDGE_BOOK, "&b&lPlugin Information",
                "&7Version: &f" + plugin.getDescription().getVersion(),
                "&7Registered items: &f" + registry.size(),
                "&7Categories: &f" + registry.categories().size()),
                p -> plugin.sendInfo(p));

        if (player.hasPermission("zentrixfun.cheat.items")) {
            button(holder, 40, heads.create("MHF_Exclamation", Material.NETHER_STAR, "&c&lCheat Browser",
                    List.of("&7Admin-only item granting", "&eClick to open")),
                    p -> openItems(p, "all", "", 0, true));
        }
        player.openInventory(holder.inventory);
    }

    void openCategories(Player player, boolean cheatMode) {
        MenuHolder holder = create(player, 54, cheatMode
                ? "&4&lZentrixFun &8» &cCheat Categories"
                : "&2&lZentrixFun &8» &aCategories");
        fillBorder(holder, Material.GRAY_STAINED_GLASS_PANE);

        List<String> categories = registry.categories().stream().sorted().toList();
        for (int i = 0; i < categories.size() && i < CATEGORY_SLOTS.length; i++) {
            String category = categories.get(i);
            Material fallback = categoryMaterial(category);
            String headName = categoryHead(category);
            long count = registry.byCategory(category).size();
            int slot = CATEGORY_SLOTS[i];
            button(holder, slot, heads.create(headName, fallback, "&a&l" + title(category),
                    List.of("&7Registered items: &f" + count,
                            cheatMode ? "&cClick to grant items" : "&eClick to browse")),
                    p -> openItems(p, category, "", 0, cheatMode));
        }

        button(holder, 45, heads.create("MHF_ArrowLeft", Material.ARROW, "&eBack",
                List.of("&7Return to the main menu")), this::openMain);
        button(holder, 49, item(Material.CHEST, "&aAll Items", "&7Browse the full catalog"),
                p -> openItems(p, "all", "", 0, cheatMode));
        if (player.hasPermission("zentrixfun.cheat.items")) {
            button(holder, 53, heads.create("MHF_Exclamation", Material.NETHER_STAR, "&cCheat Browser",
                    List.of("&7Admin-only item granting")), p -> openItems(p, "all", "", 0, true));
        }
        player.openInventory(holder.inventory);
    }

    void openItems(Player player, String category, String query, int page, boolean cheatMode) {
        String selectedCategory = category == null || category.isBlank() ? "all" : category;
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<ItemDefinition> entries = registry.all().stream()
                .filter(item -> selectedCategory.equalsIgnoreCase("all")
                        || item.category().equalsIgnoreCase(selectedCategory))
                .filter(item -> matches(item, normalizedQuery))
                .sorted(Comparator.comparing(ItemDefinition::id))
                .toList();

        int maxPage = Math.max(0, (entries.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));
        String mode = cheatMode ? " &8[&cCHEAT&8]" : "";
        String title = "&2&lZentrixFun &8» &a" + title(selectedCategory) + mode
                + " &8(" + (safePage + 1) + "/" + (maxPage + 1) + ")";
        MenuHolder holder = create(player, 54, title);
        fillBottom(holder, Material.GRAY_STAINED_GLASS_PANE);

        int start = safePage * PAGE_SIZE;
        for (int slot = 0; slot < PAGE_SIZE && start + slot < entries.size(); slot++) {
            ItemDefinition definition = entries.get(start + slot);
            ItemStack icon = registry.createItemStack(definition.id());
            int capturedSlot = slot;
            button(holder, capturedSlot, icon, (p, click) -> {
                if (cheatMode && click == ClickType.LEFT) {
                    if (!p.hasPermission("zentrixfun.cheat.items")) {
                        p.sendMessage(color("&cYou no longer have permission to use the cheat browser."));
                        return;
                    }
                    plugin.giveToPlayer(p, definition, 1);
                    p.sendMessage(color("&aGranted &f" + definition.id() + "&a."));
                } else {
                    openDetail(p, definition, selectedCategory, normalizedQuery, safePage, cheatMode);
                }
            });
        }

        button(holder, 45, heads.create("MHF_ArrowLeft", Material.ARROW, "&ePrevious Page",
                List.of("&7Go to the previous page")), p -> openItems(p, selectedCategory, normalizedQuery, safePage - 1, cheatMode));
        button(holder, 49, item(Material.PAPER, "&a&lCatalog",
                "&7Items found: &f" + entries.size(),
                "&7Category: &f" + selectedCategory,
                normalizedQuery.isEmpty() ? "&7Filter: &fNone" : "&7Search: &f" + normalizedQuery),
                p -> openCategories(p, cheatMode));
        button(holder, 53, heads.create("MHF_ArrowRight", Material.ARROW, "&eNext Page",
                List.of("&7Go to the next page")), p -> openItems(p, selectedCategory, normalizedQuery, safePage + 1, cheatMode));
        player.openInventory(holder.inventory);
    }

    private void openDetail(Player player, ItemDefinition definition, String category,
                            String query, int page, boolean cheatMode) {
        MenuHolder holder = create(player, 36, "&2&lZentrixFun &8» &aItem Details");
        fillBorder(holder, Material.BLACK_STAINED_GLASS_PANE);

        ItemStack preview = registry.createItemStack(definition.id());
        ItemMeta previewMeta = preview.getItemMeta();
        if (previewMeta != null) {
            List<String> lore = new ArrayList<>(previewMeta.getLore() == null ? List.of() : previewMeta.getLore());
            lore.add(color("&8&m----------------"));
            lore.add(color("&7ID: &f" + definition.id()));
            lore.add(color("&7Base model: &f" + definition.material().name()));
            lore.add(color("&7Category: &f" + definition.category()));
            lore.add(color("&7Rarity: &f" + definition.rarity()));
            previewMeta.setLore(lore);
            preview.setItemMeta(previewMeta);
        }
        holder.inventory.setItem(13, preview);

        button(holder, 10, heads.create("MHF_ArrowLeft", Material.ARROW, "&eBack to Items",
                List.of("&7Return to the previous page")),
                p -> openItems(p, category, query, page, cheatMode));
        button(holder, 16, item(Material.BOOK, "&b&lItem Information",
                "&7Name: &f" + ChatColor.stripColor(color(definition.displayName())),
                "&7Material: &f" + definition.material().name(),
                "&7Max stack: &f" + definition.maxStackSize(),
                "&7Custom Model Data: &f" + (definition.customModelData() == 0 ? "Not required" : definition.customModelData())),
                p -> p.sendMessage(color("&bItem ID: &f" + definition.id())));
        if (cheatMode && player.hasPermission("zentrixfun.cheat.items")) {
            button(holder, 22, item(Material.GIFT, "&c&lGive One Item",
                    "&7Grants one item directly to your inventory",
                    "&8This is an explicit admin action"),
                    p -> plugin.giveToPlayer(p, definition, 1));
        } else {
            holder.inventory.setItem(22, item(Material.CRAFTING_TABLE, "&aVanilla Model",
                    "&7Uses the built-in Minecraft item model",
                    "&7No resource pack is required."));
        }
        button(holder, 31, item(Material.BOOK, "&aMain Menu", "&7Return to ZentrixFun"),
                this::openMain);
        button(holder, 32, item(Material.BARRIER, "&cClose", "&7Close this menu"),
                Player::closeInventory);
        player.openInventory(holder.inventory);
    }

    private MenuHolder create(Player player, int size, String title) {
        MenuHolder holder = new MenuHolder(player.getUniqueId());
        holder.inventory = Bukkit.createInventory(holder, size, color(title));
        return holder;
    }

    private void button(MenuHolder holder, int slot, ItemStack icon,
                        java.util.function.Consumer<Player> action) {
        button(holder, slot, icon, (player, click) -> action.accept(player));
    }

    private void button(MenuHolder holder, int slot, ItemStack icon,
                        BiConsumer<Player, ClickType> action) {
        holder.inventory.setItem(slot, icon);
        holder.actions.put(slot, action);
    }

    private void fillBorder(MenuHolder holder, Material material) {
        ItemStack pane = item(material, " ", "");
        for (int slot = 0; slot < holder.inventory.getSize(); slot++) {
            int row = slot / 9;
            int column = slot % 9;
            if (row == 0 || row == holder.inventory.getSize() / 9 - 1 || column == 0 || column == 8) {
                holder.inventory.setItem(slot, pane);
            }
        }
    }

    private void fillBottom(MenuHolder holder, Material material) {
        ItemStack pane = item(material, " ", "");
        for (int slot = 45; slot < 54; slot++) holder.inventory.setItem(slot, pane);
    }

    private static ItemStack item(Material material, String displayName, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(displayName));
            meta.setLore(java.util.Arrays.stream(lore).map(ZentrixMenuManager::color).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    private static boolean matches(ItemDefinition item, String query) {
        if (query.isBlank()) return true;
        String searchable = (item.id() + " " + item.displayName() + " " + item.category()
                + " " + item.rarity() + " " + String.join(" ", item.lore())).toLowerCase(Locale.ROOT);
        return searchable.contains(query);
    }

    private static String categoryHead(String category) {
        return switch (category.toLowerCase(Locale.ROOT)) {
            case "ores", "alloys", "building" -> "MHF_Chest";
            case "gems", "arcana" -> "MHF_Star";
            case "crystals", "components" -> "MHF_Question";
            case "flora", "food" -> "MHF_Pig";
            case "fauna" -> "MHF_Squid";
            case "machinery" -> "MHF_Golem";
            case "energy" -> "MHF_Blaze";
            default -> "MHF_Exclamation";
        };
    }

    private static Material categoryMaterial(String category) {
        return switch (category.toLowerCase(Locale.ROOT)) {
            case "ores" -> Material.IRON_ORE;
            case "gems" -> Material.DIAMOND;
            case "crystals" -> Material.AMETHYST_SHARD;
            case "alloys" -> Material.IRON_INGOT;
            case "flora" -> Material.OAK_SAPLING;
            case "fauna" -> Material.BONE;
            case "machinery" -> Material.PISTON;
            case "components" -> Material.REDSTONE;
            case "arcana" -> Material.ENCHANTED_BOOK;
            case "food" -> Material.APPLE;
            case "building" -> Material.STONE_BRICKS;
            case "energy" -> Material.REDSTONE_BLOCK;
            default -> Material.CHEST;
        };
    }

    private static String title(String value) {
        if (value == null || value.equalsIgnoreCase("all")) return "All Items";
        return java.util.Arrays.stream(value.replace('_', ' ').split(" "))
                .filter(part -> !part.isBlank())
                .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                .collect(Collectors.joining(" "));
    }

    private static String color(String value) {
        return ChatColor.translateAlternateColorCodes('&', value == null ? "" : value);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;

        // Cancel first, before inspecting any click type or slot. This includes shift-click,
        // number keys, offhand swap, double click, collect-to-cursor, drop and creative actions.
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!player.getUniqueId().equals(holder.owner)) return;

        int rawSlot = event.getRawSlot();
        if (rawSlot < 0 || rawSlot >= event.getView().getTopInventory().getSize()) return;
        if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) return;
        if (event.getClick().isShiftClick() || event.getClick().isKeyboardClick()) return;

        BiConsumer<Player, ClickType> action = holder.actions.get(rawSlot);
        if (action != null) action.accept(player, event.getClick());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCreativeInventoryClick(InventoryCreativeEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrop(PlayerDropItemEvent event) {
        if (isMenuOpen(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        if (isMenuOpen(event.getPlayer())) event.setCancelled(true);
    }

    private static final class MenuHolder implements InventoryHolder {
        private final UUID owner;
        private final Map<Integer, BiConsumer<Player, ClickType>> actions = new java.util.HashMap<>();
        private Inventory inventory;

        private MenuHolder(UUID owner) {
            this.owner = owner;
        }

        @Override public Inventory getInventory() {
            return inventory;
        }
    }
}
