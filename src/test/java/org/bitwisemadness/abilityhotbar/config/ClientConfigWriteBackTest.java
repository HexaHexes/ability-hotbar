//? if 1.21.1 && fabric {
/*package org.bitwisemadness.abilityhotbar.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

/^*
 * The 2h-3h disk write-back's pure half: the session values apply onto a
 * parsed tree through the read walker inverted, and everything the menu
 * does not own survives untouched - the unknown-key preservation the
 * hand-edited override layer's amended contract (2h-3b) now depends on.
 * The file-atomicity half (temp + move over the target) rides the real
 * config dir through the loader, which does not boot in a unit test, so
 * it stays verified by reading - the pure apply half is what a refactor
 * could silently break.
 ^/
class ClientConfigWriteBackTest {

    @Test
    void applyWritesTheLeafAndCreatesNothingElse() {
        JsonObject root = new JsonObject();
        assertTrue(HotbarClientConfig.applyOverride(root, "menu.lastTab", "combat"));
        assertEquals("combat", root.getAsJsonObject("menu").get("lastTab").getAsString());
        assertEquals(1, root.entrySet().size(),
                "the apply created more than the written key's own path");
    }

    @Test
    void applyPreservesUnknownKeysAndUntouchedSections() {
        JsonObject display = new JsonObject();
        display.addProperty("opacity", 0.5d);
        JsonObject custom = new JsonObject();
        custom.addProperty("foreign", "value");
        JsonObject root = new JsonObject();
        root.add("display", display);
        root.add("custom", custom);

        assertTrue(HotbarClientConfig.applyOverride(root, "menu.lastSubCategory", "skills;x"));

        assertEquals(0.5d, root.getAsJsonObject("display").get("opacity").getAsDouble(), 0.0d,
                "an untouched section was changed by the write-back apply");
        assertEquals("value", root.getAsJsonObject("custom").get("foreign").getAsString(),
                "an unknown key was destroyed by the write-back apply");
        assertEquals("skills;x",
                root.getAsJsonObject("menu").get("lastSubCategory").getAsString());
    }

    @Test
    void applyOverwritesOnlyTheOwnedLeaf() {
        JsonObject menu = new JsonObject();
        menu.addProperty("lastTab", "old");
        menu.addProperty("style", "kept");
        JsonObject root = new JsonObject();
        root.add("menu", menu);

        assertTrue(HotbarClientConfig.applyOverride(root, "menu.lastTab", "new"));

        assertEquals("new", root.getAsJsonObject("menu").get("lastTab").getAsString());
        assertEquals("kept", root.getAsJsonObject("menu").get("style").getAsString(),
                "a sibling preference was claimed by the write-back apply");
    }

    @Test
    void applyRefusesANonObjectIntermediate() {
        JsonObject root = new JsonObject();
        root.addProperty("menu", "hand-edited");

        assertFalse(HotbarClientConfig.applyOverride(root, "menu.lastTab", "new"));
        assertEquals("hand-edited", root.get("menu").getAsString(),
                "a non-object section was destroyed by the write-back apply");
    }
}

*///?}
