package dev.zentrixfun.core;

import dev.zentrixfun.api.ItemDefinition;
import dev.zentrixfun.api.ItemRegistry;
import dev.zentrixfun.api.RecipeRegistry;
import dev.zentrixfun.api.ZentrixFunAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class ZentrixFunPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {
    private DefaultItemRegistry itemRegistry;
    private DefaultRecipeRegistry recipeRegistry;
    private ItemBrowser browser;
    private final List<String> customItemIds = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!new File(getDataFolder(), "items.yml").exists()) saveResource("items.yml", false);
        itemRegistry = new DefaultItemRegistry(this);
        recipeRegistry = new DefaultRecipeRegistry();

        int builtIns = getConfig().getBoolean("catalog.generate-defaults", true) ? BuiltinCatalog.register(itemRegistry) : 0;
        if (builtIns != 0 && builtIns != BuiltinCatalog.EXPECTED_ITEMS)
            getLogger().warning("Expected " + BuiltinCatalog.EXPECTED_ITEMS + " built-in items, but registered " + builtIns + ".");
        loadCustomItems();

        browser = new ItemBrowser(itemRegistry);
        getServer().getPluginManager().registerEvents(browser, this);
        ZentrixFunAPI api = new ZentrixFunAPI() {
            @Override public org.bukkit.plugin.Plugin plugin() { return ZentrixFunPlugin.this; }
            @Override public ItemRegistry items() { return itemRegistry; }
            @Override public RecipeRegistry recipes() { return recipeRegistry; }
            @Override public String version() { return getDescription().getVersion(); }
        };
        getServer().getServicesManager().register(ZentrixFunAPI.class, api, this, ServicePriority.Normal);

        PluginCommand command = getCommand("zfun");
        if (command == null) {
            getLogger().severe("Command 'zfun' is missing from plugin.yml; disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor(this);
        command.setTabCompleter(this);
        getLogger().info("ZentrixFun " + getDescription().getVersion() + " enabled with " + itemRegistry.size() + " registered items.");
        getLogger().info("Addon API service is ready.");
    }

    @Override public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (recipeRegistry != null) recipeRegistry.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("zentrixfun.use")) {
            sender.sendMessage(color("&cYou do not have permission to use ZentrixFun."));
            return true;
        }
        if (args.length == 0) { sendHelp(sender); return true; }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "help" -> sendHelp(sender);
            case "browse" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(color("&cOnly players can open the item browser."));
                    return true;
                }
                String category = args.length > 1 ? args[1] : "all";
                if (!category.equalsIgnoreCase("all") && itemRegistry.categories().stream().noneMatch(value -> value.equalsIgnoreCase(category))) {
                    sender.sendMessage(color("&cUnknown category. &7Available: &f" + String.join(", ", itemRegistry.categories())));
                    return true;
                }
                browser.open(player, category, 0);
            }
            case "info" -> {
                if (args.length < 2) { sender.sendMessage(color("&cUsage: /zfun info <namespace:item>")); return true; }
                Optional<ItemDefinition> found = itemRegistry.find(args[1]);
                if (found.isEmpty()) sender.sendMessage(color("&cUnknown item: &f" + args[1]));
                else {
                    ItemDefinition item = found.get();
                    sender.sendMessage(color("&a" + item.displayName() + " &8(" + item.id() + ")"));
                    sender.sendMessage(color("&7Material: &f" + item.material().name() + " &7| Category: &f" + item.category()));
                    sender.sendMessage(color("&7Rarity: &f" + item.rarity() + " &7| CustomModelData: &f" + item.customModelData()));
                    sender.sendMessage(color("&7Lore lines: &f" + item.lore().size()));
                }
            }
            case "give" -> giveItem(sender, args);
            case "reload" -> {
                if (!sender.hasPermission("zentrixfun.admin")) {
                    sender.sendMessage(color("&cYou need zentrixfun.admin for this command."));
                    return true;
                }
                reloadConfig();
                customItemIds.forEach(itemRegistry::unregister);
                customItemIds.clear();
                loadCustomItems();
                sender.sendMessage(color("&aReloaded configuration. &7Registered items: &f" + itemRegistry.size()));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void giveItem(CommandSender sender, String[] args) {
        if (!sender.hasPermission("zentrixfun.admin")) {
            sender.sendMessage(color("&cYou need zentrixfun.admin for this command."));
            return;
        }
        if (args.length < 3) { sender.sendMessage(color("&cUsage: /zfun give <player> <namespace:item> [amount]")); return; }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { sender.sendMessage(color("&cPlayer is not online.")); return; }
        Optional<ItemDefinition> definition = itemRegistry.find(args[2]);
        if (definition.isEmpty()) { sender.sendMessage(color("&cUnknown item ID: &f" + args[2])); return; }
        int amount = 1;
        if (args.length >= 4) {
            try { amount = Integer.parseInt(args[3]); }
            catch (NumberFormatException exception) { sender.sendMessage(color("&cAmount must be a number.")); return; }
        }
        amount = Math.max(1, Math.min(99, amount));
        int remaining = amount;
        while (remaining > 0) {
            int stackAmount = Math.min(remaining, definition.get().maxStackSize());
            Map<Integer, ItemStack> leftovers = target.getInventory().addItem(itemRegistry.createItemStack(args[2], stackAmount));
            leftovers.values().forEach(item -> target.getWorld().dropItemNaturally(target.getLocation(), item));
            remaining -= stackAmount;
        }
        sender.sendMessage(color("&aGave &f" + amount + "x " + definition.get().id() + " &ato " + target.getName() + "."));
    }

    private void loadCustomItems() {
        if (!getConfig().getBoolean("catalog.load-custom-items", true)) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "items.yml"));
        ConfigurationSection section = yaml.getConfigurationSection("items");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            ConfigurationSection item = section.getConfigurationSection(id);
            if (item == null) continue;
            try {
                Material material = Material.matchMaterial(item.getString("material", "STONE"));
                if (material == null || material.isAir()) { getLogger().warning("Skipping " + id + ": invalid material."); continue; }
                ItemDefinition definition = new ItemDefinition(id, material, item.getString("display-name", id),
                        item.getString("category", "custom"), item.getString("rarity", "COMMON"), item.getStringList("lore"),
                        item.getInt("custom-model-data", 0), item.getInt("max-stack-size", 64));
                if (itemRegistry.register(definition)) customItemIds.add(definition.id());
                else getLogger().warning("Skipping duplicate item ID: " + definition.id());
            } catch (RuntimeException exception) {
                getLogger().warning("Could not load item '" + id + "': " + exception.getMessage());
            }
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(color("&8&m---------------- &aZentrixFun &7v" + getDescription().getVersion() + " &8&m----------------"));
        sender.sendMessage(color("&a/zfun browse [category] &7- Browse registered items"));
        sender.sendMessage(color("&a/zfun info <namespace:item> &7- Inspect an item definition"));
        sender.sendMessage(color("&a/zfun give <player> <namespace:item> [amount] &7- Give an item (admin)"));
        sender.sendMessage(color("&a/zfun reload &7- Reload custom item definitions (admin)"));
        sender.sendMessage(color("&7Registered items: &f" + itemRegistry.size() + " &8| &7Categories: &f" + itemRegistry.categories().size()));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return startsWith(List.of("help", "browse", "info", "give", "reload"), args[0]);
        if (args.length == 2 && args[0].equalsIgnoreCase("browse")) {
            List<String> categories = new ArrayList<>(itemRegistry.categories()); categories.add("all");
            return startsWith(categories, args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give"))
            return startsWith(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        if ((args.length == 2 && args[0].equalsIgnoreCase("info")) || (args.length == 3 && args[0].equalsIgnoreCase("give")))
            return startsWith(itemRegistry.all().stream().map(ItemDefinition::id).toList(), args[args.length - 1]);
        return List.of();
    }

    private static List<String> startsWith(List<String> values, String prefix) {
        String normalized = prefix.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(normalized)).limit(100).collect(Collectors.toList());
    }
    private static String color(String message) { return ChatColor.translateAlternateColorCodes('&', message); }
}
