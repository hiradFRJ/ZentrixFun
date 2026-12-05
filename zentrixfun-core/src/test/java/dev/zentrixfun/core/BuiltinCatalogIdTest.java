package dev.zentrixfun.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BuiltinCatalogIdTest {
    private static final List<String> CATEGORIES = List.of(
            "ores", "gems", "crystals", "alloys", "flora", "fauna",
            "machinery", "components", "arcana", "food", "building", "energy"
    );

    @Test
    void createsExactlyTwelveThousandUniqueIds() {
        List<String> families = List.of(
                "iron", "copper", "tin", "silver", "gold", "platinum", "titanium", "uranium", "osmium", "mythril"
        );
        List<String> forms = List.of(
                "chunk", "dust", "shard", "crystal", "ingot", "plate", "gear", "core", "powder", "block"
        );
        Set<String> ids = new HashSet<>();
        for (String category : CATEGORIES) {
            for (String family : families) {
                for (String form : forms) {
                    for (int tier = 1; tier <= 10; tier++) {
                        assertTrue(ids.add(BuiltinCatalog.createId(category, family, form, tier)));
                    }
                }
            }
        }
        assertEquals(12_000, ids.size());
    }

    @Test
    void categoryIsPartOfIdToAvoidCrossCategoryCollisions() {
        assertNotEquals(
                BuiltinCatalog.createId("crystals", "solar", "chunk", 1),
                BuiltinCatalog.createId("energy", "solar", "chunk", 1)
        );
    }
}
