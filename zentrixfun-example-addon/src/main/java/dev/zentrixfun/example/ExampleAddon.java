package dev.zentrixfun.example;

import dev.zentrixfun.api.ItemDefinition;
import dev.zentrixfun.api.ZentrixFunAPI;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.List;
import java.util.Map;

public final class ExampleAddon extends JavaPlugin {
    private ZentrixFunAPI api;

    @Override
    public void onEnable() {
        api = getServer().getServicesManager().load(ZentrixFunAPI.class);
        if (api == null) {
            getLogger().severe("ZentrixFun API service is unavailable. Is ZentrixFun enabled?");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        boolean crystalRegistered = api.items().register(new ItemDefinition(
                "exampleaddon:compressed_crystal", Material.AMETHYST_SHARD, "&dCompressed Crystal",
                "example-addon", "RARE", List.of("&7An example item registered by an addon.", "&8No Core edits required."),
                210001, 64));
        boolean coreRegistered = api.items().register(new ItemDefinition(
                "exampleaddon:resonant_core", Material.HEART_OF_THE_SEA, "&bResonant Core",
                "example-addon", "EPIC", List.of("&7Crafted by the Example Addon."), 210002, 16));
        if (!crystalRegistered || !coreRegistered) getLogger().warning("One or more example item IDs were already registered.");

        ItemStack crystal = api.items().createItemStack("exampleaddon:compressed_crystal");
        ItemStack result = api.items().createItemStack("exampleaddon:resonant_core");
        boolean recipeRegistered = api.recipes().registerShaped("exampleaddon:resonant_core",
                List.of(" C ", "CDC", " D "),
                Map.of('C', crystal, 'D', new ItemStack(Material.DIAMOND)), result);
        getLogger().info("Example addon enabled. Recipe registered: " + recipeRegistered);
    }

    @Override
    public void onDisable() {
        if (api == null) return;
        api.recipes().unregister("exampleaddon:resonant_core");
        api.items().unregister("exampleaddon:resonant_core");
        api.items().unregister("exampleaddon:compressed_crystal");
    }
}
