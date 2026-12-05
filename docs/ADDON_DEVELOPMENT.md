# Addon development

ZentrixFun addons are ordinary Paper plugins. They do not modify or fork Core.

## Maven dependencies

Use the ZentrixFun API and Paper API as provided dependencies:

```xml
<dependency>
  <groupId>dev.zentrixfun</groupId><artifactId>zentrixfun-api</artifactId>
  <version>1.0.0</version><scope>provided</scope>
</dependency>
<dependency>
  <groupId>io.papermc.paper</groupId><artifactId>paper-api</artifactId>
  <version>[26.3.build,)</version><scope>provided</scope>
</dependency>
```

Declare the Core dependency in your addon's `plugin.yml`:

```yaml
depend: [ZentrixFun]
```

## Register items

Load the service in your JavaPlugin's `onEnable`:

```java
ZentrixFunAPI api = getServer().getServicesManager().load(ZentrixFunAPI.class);
if (api == null) {
    getServer().getPluginManager().disablePlugin(this);
    return;
}
api.items().register(new ItemDefinition(
    "myaddon:charged_crystal", Material.AMETHYST_SHARD, "&dCharged Crystal",
    "materials", "EPIC", List.of("&7A crystal charged by your addon."), 220001, 16
));
```

An ID must be unique and use the `namespace:key` format. Registration returns false on duplicates.

## Register shaped recipes

```java
api.recipes().registerShaped(
    "myaddon:charged_crystal",
    List.of(" G ", "GEG", " G "),
    Map.of('G', new ItemStack(Material.GLOWSTONE_DUST), 'E', new ItemStack(Material.EMERALD)),
    api.items().createItemStack("myaddon:charged_crystal")
);
```

Ingredients use exact item choices, which permits recipes consuming ZentrixFun or addon items.

## Cleanup

On addon disable, unregister your recipes and items:

```java
api.recipes().unregister("myaddon:charged_crystal");
api.items().unregister("myaddon:charged_crystal");
```

See `zentrixfun-example-addon` for the working implementation.
