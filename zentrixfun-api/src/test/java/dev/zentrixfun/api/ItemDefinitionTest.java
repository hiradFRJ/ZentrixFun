package dev.zentrixfun.api;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ItemDefinitionTest {
    @Test
    void normalizesIdAndCopiesLore() {
        List<String> lore = new ArrayList<>(List.of("&7A test item"));
        ItemDefinition item = new ItemDefinition("MyAddon:Test_Item", Material.AMETHYST_SHARD, "&dTest",
                "testing", "RARE", lore, 1001, 16);
        lore.add("changed");
        assertEquals("myaddon:test_item", item.id());
        assertEquals(List.of("&7A test item"), item.lore());
    }

    @Test
    void rejectsInvalidIds() {
        assertThrows(IllegalArgumentException.class, () -> new ItemDefinition(
                "Invalid ID", Material.STONE, "Bad", "test", "COMMON", List.of(), 0, 64));
    }
}
