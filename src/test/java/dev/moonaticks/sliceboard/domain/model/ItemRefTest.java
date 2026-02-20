package dev.moonaticks.sliceboard.domain.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemRefTest {
    @Test
    void shouldKeepVanillaFields() {
        ItemRef ref = ItemRef.vanilla("CARROT", 101, Map.of("sliceboard:test", "ok"));

        assertEquals(ItemRefType.VANILLA, ref.type());
        assertEquals("CARROT", ref.material());
        assertEquals(101, ref.customModelData());
        assertEquals("ok", ref.pdcTags().get("sliceboard:test"));
        assertTrue(ref.iaId() == null);
    }

    @Test
    void shouldKeepIaFields() {
        ItemRef ref = ItemRef.ia("custom:knife");

        assertEquals(ItemRefType.IA, ref.type());
        assertEquals("custom:knife", ref.iaId());
    }
}
