package dev.zentrixfun.api;

import org.bukkit.plugin.Plugin;

/** Main service exposed by the ZentrixFun Core plugin. */
public interface ZentrixFunAPI {
    Plugin plugin();
    ItemRegistry items();
    RecipeRegistry recipes();
    String version();
}
