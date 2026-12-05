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
import org.bukkit.plugin.Plugin;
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
    private ZentrixMenuManager menus;
    private final List<String> customItemIds = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!new File(getDataFolder(), "items.yml").exists()) saveResource("items.yml", false);

        itemRegistry = new DefaultItemRegistry(this);
        recipeRegistry = new DefaultRecipeRegistry();
        int builtIns = getConfig().getBoolean("catalog.generate-defaults", true)
                ? BuiltinCatalog.register(itemRegistry) : 0;
        loadCustomItems();

        HeadIconService heads = new HeadIconService();
        heads.preload("MHF_Chest", "MHF_Star", "MHF_Question", "MHF_Exclamation",
                "MHF_ArrowLeft", "MHF_ArrowRight", "MHF_Pig", "MHF_Squid", "MHF_Golem", "MHF_Blaze");
        menus = new ZentrixMenuManager(this, itemRegistry, heads);
        getServer().getPluginManager().registerEvents(menus, this);

        ZentrixFunAPI api = new ZentrixFunAPI() {
            @Override public Plugin plugin() { return ZentrixFunPlugin.this; }
            @Override public ItemRegistry items() { return itemRegistry; }
            @Override public RecipeRegistry recipes() { return recipeRegistry; }
            @Override public String version() { return getDescription().getVersion(); }
        };
        getServer().getServicesManager().register(ZentrixFunAPI.class, api, this, ServicePriority.Normal);

        PluginCommand command = getCommand("zfun");
        if (command == null) {
            getLogger().severe("Missing /zfun command in plugin.yml; disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor(this);
        command.setTabCompleter(this);

        getLogger().info("ZentrixFun " + getDescription().getVersion() + " enabled: "
                + builtIns + " unique built-in items, " + itemRegistry.size() + " total registered items.");
        getLogger().info("All ZentrixFun menus use click/drag protection. No resource pack is required.");
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (recipeRegistry != null) recipeRegistry.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help" -> sendHelp(sender);
            case "guide", "browse" -> {
                if (!require(sender, "zentrixfun.command.guide")) return true;
                Player player = requirePlayer(sender);
                if (player != null) menus.openMain(player);
            }
            case "open_guide" -> {
                if (!require(sender, "zentrixfun.command.open_guide")) return true;
                Player player = requirePlayer(sender);
                if (player != null) menus.openMain(player);
            }
            case "search" -> {
                if (!require(sender, "zentrixfun.command.search")) return true;
                if (args.length < 2) {
                    sender.sendMessage(color("&cUsage: /zfun search <query>"));
                    return true;
                }
                Player player = requirePlayer(sender);
                if (player != null) menus.openItems(player, "all", String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)), 0, false);
            }
            case "cheat" -> {
                if (!require(sender, "zentrixfun.cheat.items")) return true;
                Player player = requirePlayer(sender);
                if (player != null) menus.openItems(player, "all", "", 0, true);
            }
            case "give" -> giveCommand(sender, args);
            case "info" -> showItemInfo(sender, args);
            case "versions" -> showVersions(sender);
            case "stats" -> showStats(sender, args);
            case "reload" -> {
                if (!require(sender, "zentrixfun.command.reload")) return true;
                reloadConfig();
                customItemIds.forEach(itemRegistry::unregister);
                customItemIds.clear();
                loadCustomItems();
                sender.sendMessage(color("&aZentrixFun configuration reloaded. &7Registered items: &f" + itemRegistry.size()));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void giveCommand(CommandSender sender, String[] args) {
        if (!require(sender, "zentrixfun.cheat.items")) return;
        if (args.length < 3) {
            sender.sendMessage(color("&cUsage: /zfun give <player> <item-id> [amount]"));
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(color("&cPlayer is not online."));
            return;
        }
        ItemDefinition definition = itemRegistry.find(args[2]).orElse(null);
        if (definition == null) {
            sender.sendMessage(color("&cUnknown item ID: &f" + args[2]));
            return;
        }
        int amount = parseAmount(sender, args.length >= 4 ? args[3] : "1");
        if (amount < 1) return;
        giveToPlayer(target, definition, amount);
        sender.sendMessage(color("&aGave &f" + amount + "x " + definition.id() + " &ato &f" + target.getName() + "&a."));
    }

    void giveToPlayer(Player target, ItemDefinition definition, int amount) {
        int remaining = Math.max(1, Math.min(2304, amount));
        while (remaining > 0) {
            int stackAmount = Math.min(remaining, definition.maxStackSize());
            Map<Integer, ItemStack> leftovers = target.getInventory().addItem(itemRegistry.createItemStack(definition.id(), stackAmount));
            leftovers.values().forEach(item -> target.getWorld().dropItemNaturally(target.getLocation(), item));
            remaining -= stackAmount;
        }
    }

    private int parseAmount(CommandSender sender, String raw) {
        try {
            int amount = Integer.parseInt(raw);
            if (amount < 1 || amount > 2304) {
                sender.sendMessage(color("&cAmount must be between 1 and 2304."));
                return -1;
            }
            return amount;
        } catch (NumberFormatException exception) {
            sender.sendMessage(color("&cAmount must be a whole number."));
            return -1;
        }
    }

    private void showItemInfo(CommandSender sender, String[] args) {
        if (!require(sender, "zentrixfun.command.search")) return;
        if (args.length < 2) {
            sender.sendMessage(color("&cUsage: /zfun info <item-id>"));
            return;
        }
        Optional<ItemDefinition> found = itemRegistry.find(args[1]);
        if (found.isEmpty()) {
            sender.sendMessage(color("&cUnknown item: &f" + args[1]));
            return;
        }
        ItemDefinition item = found.get();
        sender.sendMessage(color("&8&m---------------- &aZentrixFun Item &8&m----------------"));
        sender.sendMessage(color("&aName: &f" + item.displayName()));
        sender.sendMessage(color("&aID: &f" + item.id()));
        sender.sendMessage(color("&aMaterial: &f" + item.material().name()));
        sender.sendMessage(color("&aCategory: &f" + item.category() + " &8| &aRarity: &f" + item.rarity()));
        sender.sendMessage(color("&aMax stack: &f" + item.maxStackSize()));
    }

    private void showVersions(CommandSender sender) {
        if (!require(sender, "zentrixfun.command.versions")) return;
        sender.sendMessage(color("&8&m---------------- &aZentrixFun Versions &8&m----------------"));
        sender.sendMessage(color("&aZentrixFun &f" + getDescription().getVersion() + " &7| Minecraft/Paper 26.3"));
        List<String> addons = new ArrayList<>();
        for (Plugin plugin : getServer().getPluginManager().getPlugins()) {
            if (plugin == this) continue;
            if (plugin.getDescription().getDepend().contains("ZentrixFun")) {
                addons.add(plugin.getName() + " " + plugin.getDescription().getVersion());
            }
        }
        if (addons.isEmpty()) sender.sendMessage(color("&7Installed addons: &fNone"));
        else {
            sender.sendMessage(color("&aInstalled addons:"));
            addons.forEach(addon -> sender.sendMessage(color("&7- &f" + addon)));
        }
    }

    private void showStats(CommandSender sender, String[] args) {
        if (!require(sender, "zentrixfun.command.stats")) return;
        Player target;
        if (args.length >= 2) {
            if (!sender.hasPermission("zentrixfun.stats.others")) {
                sender.sendMessage(color("&cYou cannot view another player's stats."));
                return;
            }
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(color("&cPlayer is not online."));
                return;
            }
        } else {
            target = requirePlayer(sender);
            if (target == null) return;
        }

        int uniqueTypes = 0;
        int totalItems = 0;
        for (ItemStack stack : target.getInventory().getContents()) {
            if (stack == null || stack.getType().isAir()) continue;
            if (itemRegistry.isZentrixItem(stack)) {
                uniqueTypes++;
                totalItems += stack.getAmount();
            }
        }
        sender.sendMessage(color("&8&m---------------- &aZentrixFun Stats &8&m----------------"));
        sender.sendMessage(color("&aPlayer: &f" + target.getName()));
        sender.sendMessage(color("&aZentrixFun item stacks: &f" + uniqueTypes));
        sender.sendMessage(color("&aTotal ZentrixFun items held: &f" + totalItems));
        sender.sendMessage(color("&aCatalog size: &f" + itemRegistry.size()));
    }

    void sendInfo(Player player) {
        player.sendMessage(color("&aZentrixFun &fv" + getDescription().getVersion()
                + " &7| Items: &f" + itemRegistry.size()
                + " &7| Categories: &f" + itemRegistry.categories().size()));
        player.sendMessage(color("&7Use &f/zfun help &7to see available commands."));
    }

    static void sendHelp(CommandSender sender) {
        sender.sendMessage(color("&8&m---------------- &aZentrixFun Commands &8&m----------------"));
        sender.sendMessage(color("&a/zfun guide &7- Open the ZentrixFun guide"));
        sender.sendMessage(color("&a/zfun search <query> &7- Search the item catalog"));
        sender.sendMessage(color("&a/zfun info <item-id> &7- Show item details"));
        sender.sendMessage(color("&a/zfun versions &7- List ZentrixFun and installed addons"));
        sender.sendMessage(color("&a/zfun stats [player] &7- Show ZentrixFun inventory stats"));
        sender.sendMessage(color("&c/zfun cheat &7- Open the admin item browser"));
        sender.sendMessage(color("&c/zfun give <player> <item-id> [amount] &7- Give a registered item"));
        sender.sendMessage(color("&c/zfun reload &7- Reload custom item definitions"));
        sender.sendMessage(color("&7Item catalog: &f12,000 built-in unique IDs"));
    }

    private boolean require(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) return true;
        sender.sendMessage(color("&cYou do not have permission: &f" + permission));
        return false;
    }

    private Player requirePlayer(CommandSender sender) {
        if (sender instanceof Player player) return player;
        sender.sendMessage(color("&cThis command must be used by a player."));
        return null;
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
                if (material == null || material.isAir()) {
                    getLogger().warning("Skipping " + id + ": invalid material.");
                    continue;
                }
                ItemDefinition definition = new ItemDefinition(id, material,
                        item.getString("display-name", id),
                        item.getString("category", "custom"),
                        item.getString("rarity", "COMMON"),
                        item.getStringList("lore"),
                        item.getInt("custom-model-data", 0),
                        item.getInt("max-stack-size", 64));
                if (itemRegistry.register(definition)) {
                    customItemIds.add(definition.id());
                } else {
                    getLogger().warning("Skipping duplicate item ID: " + definition.id());
                }
            } catch (RuntimeException exception) {
                getLogger().warning("Could not load item '" + id + "': " + exception.getMessage());
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return startsWith(List.of("help", "guide", "open_guide", "search", "info",
                    "versions", "stats", "give", "cheat", "reload"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("stats")) {
            return startsWith(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            return startsWith(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return startsWith(itemRegistry.all().stream().map(ItemDefinition::id).collect(Collectors.toList()), args[2]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("info")) {
            return startsWith(itemRegistry.all().stream().map(ItemDefinition::id).collect(Collectors.toList()), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("browse")) {
            List<String> categories = new ArrayList<>(itemRegistry.categories());
            categories.add("all");
            return startsWith(categories, args[1]);
        }
        return List.of();
    }

    private static List<String> startsWith(List<String> values, String prefix) {
        String normalized = prefix.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(normalized))
                .limit(100).collect(Collectors.toList());
    }

    private static String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
