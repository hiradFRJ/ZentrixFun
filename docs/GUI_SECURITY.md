# GUI security model

Every ZentrixFun menu is created with a private `MenuHolder` that stores the UUID of the player who opened it and a server-side map of allowed button actions.

## Inventory interaction policy

The menu listener runs at high priority and cancels all clicks as soon as it recognizes a ZentrixFun menu. This applies to both the top menu inventory and the player's lower inventory while that menu is open.

The listener only dispatches a button action when all conditions are met:

1. The top inventory is a ZentrixFun-owned menu.
2. The clicker is the menu owner.
3. The raw slot belongs to the top inventory.
4. The click is a normal left or right click (not a shift click or keyboard action).
5. The clicked slot has an explicit server-side action registered for it.

Drag events and creative inventory clicks are cancelled. Dropping items and swapping hands while a ZentrixFun menu is open are also cancelled. Double-click collection, hotbar swapping, offhand swapping, shift transfer, cursor placement and pickup are never implemented as menu actions.

## Intentional actions

A normal guide menu only navigates to categories and item details. It never gives the displayed item to the player. The administrator-only `/zfun cheat` browser has an explicit left-click grant action, guarded by `zentrixfun.cheat.items`; the GUI icon itself is still never extracted.

## Duplicate prevention

- Built-in IDs are generated from category, family, form and tier.
- A temporary set detects any duplicate generated ID before registration.
- Startup fails if the built-in catalog does not contain exactly 12,000 unique registrations.
- The item registry uses atomic `putIfAbsent`; duplicate addon or server-defined IDs are rejected.
- Item identity is stored in PersistentDataContainer, not inferred from display names or lore.

## Limits

This protection secures ZentrixFun-owned menus against normal client inventory interactions. As with any Bukkit/Paper plugin, a separate malicious server plugin with permissions to modify/cancel events or directly edit player inventories is outside ZentrixFun's control.
