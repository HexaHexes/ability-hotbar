//? if neoforge {
package org.bitwisemadness.abilityhotbar.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-authoritative configuration (REQ-CFG-01/02).
 *
 * <p>SERVER configs are loaded on both sides, synced to clients automatically,
 * and can be overridden per-world via {@code <world>/serverconfig/}. Clients
 * can never write these values - they are the hard ceiling.</p>
 */
public final class HotbarServerConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    /**
     * The maximum number of slots any hotbar may have. The client's
     * {@code slotsPerBar} preference is clamped to this value. This is the
     * non-bypassable safety constraint (layer 1 in the precedence model).
     */
    public static final ModConfigSpec.IntValue MAX_HOTBAR_SLOTS =
            BUILDER.comment("Maximum slots per hotbar bar (server ceiling - clients cannot exceed this)")
                    .defineInRange("hotbar.maxSlots", 10, 1, 18);

    /**
     * The server ceiling for <b>built-in</b> cyclable bars (REQ-HOT-22):
     * how many built-in bars a state may allocate and a client's
     * {@code display.hotbarCount} preference may never exceed. Registered
     * bars are not built-ins and never count against it - the ceiling gates
     * the window, never the cycle set's registered tail (ADR-012 Â§4,
     * hotbar#102). The client preference defaults lower (3); this ceiling
     * defaults to the configured maximum of 10 (ADR-011).
     */
    public static final ModConfigSpec.IntValue MAX_HOTBAR_COUNT =
            BUILDER.comment("Maximum built-in hotbars in the cycle set (server ceiling; "
                            + "mod-registered bars always ride along and are never clipped)")
                    .defineInRange("hotbar.maxBars", 10, 1, 10);

    /**
     * The server ceiling for a saved loadout preset's name length: a
     * longer name is refused at the payload boundary (server policy,
     * synced - clients cannot widen it).
     */
    public static final ModConfigSpec.IntValue MAX_PRESET_NAME_LENGTH =
            BUILDER.comment("Maximum characters in a saved loadout preset's name "
                            + "(longer names are refused)")
                    .defineInRange("hotbar.maxPresetNameLength", 32, 8, 64);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private HotbarServerConfig() {
    }
}

//?} elif forge {
/*
package org.bitwisemadness.abilityhotbar.config;

import net.minecraftforge.common.ForgeConfigSpec;

/^*
 * Server-authoritative configuration (REQ-CFG-01/02).
 *
 * <p>SERVER configs are loaded on both sides, synced to clients automatically,
 * and can be overridden per-world via {@code <world>/serverconfig/}. Clients
 * can never write these values - they are the hard ceiling.</p>
 ^/
public final class HotbarServerConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    /^*
     * The maximum number of slots any hotbar may have. The client's
     * {@code slotsPerBar} preference is clamped to this value. This is the
     * non-bypassable safety constraint (layer 1 in the precedence model).
     ^/
    public static final ForgeConfigSpec.IntValue MAX_HOTBAR_SLOTS =
            BUILDER.comment("Maximum slots per hotbar bar (server ceiling - clients cannot exceed this)")
                    .defineInRange("hotbar.maxSlots", 10, 1, 18);

    /^*
     * The server ceiling for <b>built-in</b> cyclable bars (REQ-HOT-22):
     * how many built-in bars a state may allocate and a client's
     * {@code display.hotbarCount} preference may never exceed. Registered
     * bars are not built-ins and never count against it - the ceiling gates
     * the window, never the cycle set's registered tail (ADR-012 Â§4,
     * hotbar#102). The client preference defaults lower (3); this ceiling
     * defaults to the configured maximum of 10 (ADR-011).
     ^/
    public static final ForgeConfigSpec.IntValue MAX_HOTBAR_COUNT =
            BUILDER.comment("Maximum built-in hotbars in the cycle set (server ceiling; "
                            + "mod-registered bars always ride along and are never clipped)")
                    .defineInRange("hotbar.maxBars", 10, 1, 10);

    /^*
     * The server ceiling for a saved loadout preset's name length: a
     * longer name is refused at the payload boundary (server policy,
     * synced - clients cannot widen it).
     ^/
    public static final ForgeConfigSpec.IntValue MAX_PRESET_NAME_LENGTH =
            BUILDER.comment("Maximum characters in a saved loadout preset's name "
                            + "(longer names are refused)")
                    .defineInRange("hotbar.maxPresetNameLength", 32, 8, 64);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private HotbarServerConfig() {
    }
}

*/
//?} elif fabric {
/*
package org.bitwisemadness.abilityhotbar.config;


/^*
 * Server-authoritative configuration (REQ-CFG-01/02) - the fabric arm:
 * the same three ceilings as the spec arms, backed by
 * {@code config/ability_hotbar.json} - read once at init from the
 * entrypoint, the dotted TOML keys mapped to nested JSON objects, every
 * key optional, an absent or unreadable file leaving the shipped
 * defaults standing. There is no spec on this loader, so the readers
 * answer directly - the JSON accessors are null-safe by construction,
 * and a wrong-typed value logs at WARN and falls back.
 *
 * <p>The client arm's menu write-back (2h-3h) commits to this same
 * file, but the ceilings are never session-owned: a commit only ever
 * writes the client's four menu preferences, so this arm's keys are
 * untouched by it and a relaunch re-reads the file fresh. The spec
 * loaders differ by design - their write-backs persist through the
 * loader's TOML machinery, not this JSON layer.</p>
 ^/
public final class HotbarServerConfig {

    private HotbarServerConfig() {
    }

    /^* Whether the override file was loaded (the entrypoint logs once). ^/
    private static com.google.gson.JsonObject fabricOverrides;

    /^* Called from the fabric entrypoint at init. ^/
    public static void register() {
        try {
            var path = net.fabricmc.loader.api.FabricLoader.getInstance()
                    .getConfigDir().resolve("ability_hotbar.json");
            if (!java.nio.file.Files.exists(path)) {
                return;
            }
            try (var reader = java.nio.file.Files.newBufferedReader(path)) {
                fabricOverrides = com.google.gson.JsonParser.parseReader(reader)
                        .getAsJsonObject();
            }
        } catch (Exception configNoise) {
            System.err.println("[ability_hotbar] the fabric config overrides"
                    + " are unreadable; the defaults stand: " + configNoise);
        }
    }

    private static Integer intOverride(String dottedKey) {
        if (fabricOverrides == null) {
            return null;
        }
        com.google.gson.JsonElement value = fabricOverrides;
        for (String part : dottedKey.split("\\.")) {
            value = value != null && value.isJsonObject()
                    ? value.getAsJsonObject().get(part) : null;
        }
        if (value == null || !value.isJsonPrimitive()) {
            return null;
        }
        try {
            return Integer.valueOf(value.getAsInt());
        } catch (RuntimeException badType) {
            System.err.println("[ability_hotbar] config key " + dottedKey
                    + " held an invalid value (" + badType + "); using the default");
            return null;
        }
    }

    private static int ceiling(String dottedKey, int fallback) {
        Integer override = intOverride(dottedKey);
        return override != null ? override : fallback;
    }

    /^* The maximum slots per hotbar bar: read live, default 10. ^/
    public static int maxSlots() {
        return ceiling("hotbar.maxSlots", 10);
    }

    /^* The maximum built-in hotbars in the cycle set: read live, default 10. ^/
    public static int maxHotbarCount() {
        return ceiling("hotbar.maxBars", 10);
    }

    /^* The maximum saved preset name length: read live, default 32. ^/
    public static int maxPresetNameLength() {
        return ceiling("hotbar.maxPresetNameLength", 32);
    }
}
*/
//?}
