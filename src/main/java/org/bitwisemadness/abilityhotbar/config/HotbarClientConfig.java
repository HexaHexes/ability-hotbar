//? if neoforge {
package org.bitwisemadness.abilityhotbar.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-side display preferences (REQ-CFG-01/02).
 *
 * <p>CLIENT configs are loaded only on the physical client, are never synced
 * to the server, and can never widen server policy. These are pure display
 * and input preferences.</p>
 */
public final class HotbarClientConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    /**
     * The player's preferred number of slots per hotbar bar.
     * The effective value is {@code min(this, HotbarServerConfig.maxHotbarSlots)}.
     */
    public static final ModConfigSpec.IntValue SLOTS_PER_BAR =
            BUILDER.comment("Preferred slots per hotbar bar (clamped to the server's maxSlots)")
                    .defineInRange("display.slotsPerBar", 9, 1, 18);

    /**
     * How many <b>built-in</b> hotbars the client's cycle set includes. The
     * effective value is {@code min(this, HotbarServerConfig.maxBars)};
     * registered bars are appended after this window and are never clipped
     * by it (ADR-012).
     */
    public static final ModConfigSpec.IntValue HOTBAR_COUNT =
            BUILDER.comment("Built-in hotbars in the cycle set (clamped to the server's maxBars; "
                            + "mod-registered bars are always included)")
                    .defineInRange("display.hotbarCount", 3, 1, 10);

    /**
     * Whether wheel cycling skips bars where every slot is unassigned
     * (default on). Direct selection (Alt+digit) never skips - it always
     * lands where pressed.
     */
    public static final ModConfigSpec.BooleanValue SKIP_EMPTY_BARS =
            BUILDER.comment("Mouse-wheel bar cycling skips bars with no assigned abilities "
                            + "(direct selection always lands where pressed)")
                    .define("display.skipEmptyBars", true);

    /**
     * Whether switching bars shows the newly active bar's name briefly above
     * the bar (REQ-HOT-22's CLIENT-preference notification).
     */
    public static final ModConfigSpec.BooleanValue SWITCH_TOAST =
            BUILDER.comment("Show the bar's name briefly after switching hotbars")
                    .define("display.switchToast", true);

    /**
     * The ability menu's last registered tab; a persisted CLIENT
     * preference - search/filter state only, bar contents stay server
     * data.
     */
    public static final ModConfigSpec.ConfigValue<String> MENU_TAB =
            BUILDER.comment("Last menu tab chosen in the ability menu (empty = the All tab)")
                    .define("menu.lastTab", "");

    /**
     * The last subcategory tab; same rules as {@link #MENU_TAB} - saved as
     * the pair {@code <tab>;<filter>} since the filter became tab-scoped.
     */
    public static final ModConfigSpec.ConfigValue<String> MENU_SUBCATEGORY =
            BUILDER.comment("Last subcategory filter chosen in the ability menu (empty = no filter)")
                    .define("menu.lastSubCategory", "");

    /** Description pane wheel speed, lines per notch (owner: configurable). */
    public static final ModConfigSpec.IntValue DESCRIPTION_SCROLL_LINES =
            BUILDER.comment("Description pane lines scrolled per wheel notch")
                    .defineInRange("menu.descriptionScrollLines", 16, 1, 64);

    /** Drag-to-assign: a row drag onto a slot cell assigns there. */
    public static final ModConfigSpec.BooleanValue DRAG_TO_ASSIGN =
            BUILDER.comment("Allow dragging an ability row onto a slot cell to assign it")
                    .define("menu.dragToAssign", true);

    /**
     * The active menu style (issue #129): a registered style id, empty =
     * the shipped built-in (the Tensura RPG System palette sync) - a CLIENT
     * visual preference like the rest of the menu settings.
     */
    public static final ModConfigSpec.ConfigValue<String> MENU_STYLE =
            BUILDER.comment("The ability menu's style id (empty = the built-in style)")
                    .define("menu.style", "");

    /**
     * The player's per-bar hotbar styles (issue #127): an encoded
     * {@code barId=styleId;...} string - a CLIENT visual preference, same
     * class as the filter prefs; bar contents stay server data. Parsing and
     * rewriting live pure in {@code HotbarStyles} (resource-location paths
     * never contain the separators).
     */
    public static final ModConfigSpec.ConfigValue<String> BAR_STYLES =
            BUILDER.comment("Per-bar hotbar styles as barId=styleId pairs separated by ';' "
                    + "(empty = vanilla default)")
            .define("menu.barStyles", "");

    /** Show the bar horizontally (true) or vertically (false). */
    public static final ModConfigSpec.BooleanValue HORIZONTAL =
            BUILDER.comment("Bar orientation: true = horizontal, false = vertical")
                    .define("display.horizontal", true);

    /** Bar opacity (0.0 = invisible, 1.0 = fully opaque). */
    public static final ModConfigSpec.DoubleValue OPACITY =
            BUILDER.comment("Bar opacity (0.0 to 1.0)")
                    .defineInRange("display.opacity", 1.0, 0.0, 1.0);

    /** Show cooldown overlays on slots. */
    public static final ModConfigSpec.BooleanValue SHOW_COOLDOWNS =
            BUILDER.comment("Show cooldown progress on slots")
                    .define("display.showCooldowns", true);

    /** Horizontal pixel offset from the anchor point. */
    public static final ModConfigSpec.IntValue OFFSET_X =
            BUILDER.comment("Horizontal offset (pixels) from the bar's anchor")
                    .defineInRange("display.offsetX", 0, -500, 500);

    /** Vertical pixel offset from the anchor point. */
    public static final ModConfigSpec.IntValue OFFSET_Y =
            BUILDER.comment("Vertical offset (pixels) from the bar's anchor")
                    .defineInRange("display.offsetY", 0, -500, 500);

    /** Render scale applied to the whole bar (1.0 = native size). */
    public static final ModConfigSpec.DoubleValue SCALE =
            BUILDER.comment("Bar render scale (0.5 to 2.0)")
                    .defineInRange("display.scale", 1.0, 0.5, 2.0);

    /** Draw ability icons in assigned slots (falls back to a placeholder when absent). */
    public static final ModConfigSpec.BooleanValue SHOW_ICONS =
            BUILDER.comment("Draw ability icons in assigned slots")
                    .define("display.showIcons", true);

    /**
     * Where the bar is placed on screen. Every anchor is a complete 2D rule, so
     * it is valid with either {@link #HORIZONTAL} value.
     */
    public static final ModConfigSpec.EnumValue<BarAnchor> ANCHOR =
            BUILDER.comment("Bar anchor: aboveHotbar, aboveXp, aboveStatus, leftEdge or rightEdge "
                            + "(valid with either orientation)")
                    .defineEnum("display.anchor", BarAnchor.ABOVE_HOTBAR);

    /**
     * How {@link BarAnchor#ABOVE_STATUS} resolves the status-cluster height.
     * Only read when {@link #ANCHOR} is {@code aboveStatus}.
     */
    public static final ModConfigSpec.EnumValue<StatusAnchorMode> STATUS_ANCHOR_MODE =
            BUILDER.comment("aboveStatus height: DYNAMIC tracks the player's hearts, armor and "
                            + "oxygen; FIXED uses the vanilla baseline (only read when "
                            + "display.anchor = aboveStatus)")
                    .defineEnum("display.statusAnchorMode", StatusAnchorMode.DYNAMIC);

    /** How long the bar-name switch toast stays on screen. */
    public static final ModConfigSpec.IntValue SWITCH_TOAST_DURATION_MS =
            BUILDER.comment("Milliseconds the bar's name stays on screen after a switch")
                    .defineInRange("display.switchToastDurationMs", 2500, 0, 10000);

    /** How far above the bar the switch toast sits. */
    public static final ModConfigSpec.IntValue SWITCH_TOAST_OFFSET_Y =
            BUILDER.comment("Pixels above the bar the switch toast sits")
                    .defineInRange("display.switchToastOffsetY", 12, 0, 48);

    /** Ability-list wheel speed, rows per notch. */
    public static final ModConfigSpec.IntValue LIST_SCROLL_ROWS =
            BUILDER.comment("Ability list rows scrolled per wheel notch")
                    .defineInRange("menu.listScrollRows", 1, 1, 8);

    /** Whether opening the menu pauses the game (singleplayer). */
    public static final ModConfigSpec.BooleanValue PAUSE_GAME =
            BUILDER.comment("Whether opening the ability menu pauses the game (singleplayer)")
                    .define("menu.pauseGame", false);

    /** Detail pane width as a percent of the screen. */
    public static final ModConfigSpec.IntValue DETAIL_PANE_WIDTH_PERCENT =
            BUILDER.comment("Detail pane width as a percent of the screen width")
                    .defineInRange("menu.detailPaneWidthPercent", 33, 25, 60);

    /** Selected row/cell highlight alpha. */
    public static final ModConfigSpec.IntValue SELECTION_ALPHA =
            BUILDER.comment("Alpha (0-255) of the selected row and cell highlight")
                    .defineInRange("menu.selectionAlpha", 88, 0, 255);

    /** Hovered row/cell highlight alpha. */
    public static final ModConfigSpec.IntValue HOVER_ALPHA =
            BUILDER.comment("Alpha (0-255) of the hovered row and cell highlight")
                    .defineInRange("menu.hoverAlpha", 55, 0, 255);

    /** Drag distance before a press becomes a drag-to-assign. */
    public static final ModConfigSpec.IntValue DRAG_THRESHOLD_PX =
            BUILDER.comment("Pixels a row must move before a press becomes a drag-to-assign")
                    .defineInRange("menu.dragThresholdPx", 6, 1, 32);

    /** Description-pane press-drag speed. */
    public static final ModConfigSpec.IntValue DETAIL_DRAG_PIXELS_PER_LINE =
            BUILDER.comment("Pixels of description-pane drag per scrolled line")
                    .defineInRange("menu.detailDragPixelsPerLine", 4, 1, 20);

    /** Ability-list row height. */
    public static final ModConfigSpec.IntValue ROW_HEIGHT =
            BUILDER.comment("Ability list row height in pixels")
                    .defineInRange("menu.rowHeight", 36, 24, 64);

    /** Slot-cell height (30 is the floor: the three-line cell needs it). */
    public static final ModConfigSpec.IntValue SLOT_CELL_HEIGHT =
            BUILDER.comment("Slot cell height in pixels (30 minimum - the three-line cell "
                            + "needs it)")
                    .defineInRange("menu.slotCellHeight", 32, 30, 48);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private HotbarClientConfig() {
    }
}

//?} elif forge {
/*
package org.bitwisemadness.abilityhotbar.config;

import net.minecraftforge.common.ForgeConfigSpec;

/^*
 * Client-side display preferences (REQ-CFG-01/02).
 *
 * <p>CLIENT configs are loaded only on the physical client, are never synced
 * to the server, and can never widen server policy. These are pure display
 * and input preferences.</p>
 ^/
public final class HotbarClientConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    /^*
     * The player's preferred number of slots per hotbar bar.
     * The effective value is {@code min(this, HotbarServerConfig.maxHotbarSlots)}.
     ^/
    public static final ForgeConfigSpec.IntValue SLOTS_PER_BAR =
            BUILDER.comment("Preferred slots per hotbar bar (clamped to the server's maxSlots)")
                    .defineInRange("display.slotsPerBar", 9, 1, 18);

    /^*
     * How many <b>built-in</b> hotbars the client's cycle set includes. The
     * effective value is {@code min(this, HotbarServerConfig.maxBars)};
     * registered bars are appended after this window and are never clipped
     * by it (ADR-012).
     ^/
    public static final ForgeConfigSpec.IntValue HOTBAR_COUNT =
            BUILDER.comment("Built-in hotbars in the cycle set (clamped to the server's maxBars; "
                            + "mod-registered bars are always included)")
                    .defineInRange("display.hotbarCount", 3, 1, 10);

    /^*
     * Whether wheel cycling skips bars where every slot is unassigned
     * (default on). Direct selection (Alt+digit) never skips - it always
     * lands where pressed.
     ^/
    public static final ForgeConfigSpec.BooleanValue SKIP_EMPTY_BARS =
            BUILDER.comment("Mouse-wheel bar cycling skips bars with no assigned abilities "
                            + "(direct selection always lands where pressed)")
                    .define("display.skipEmptyBars", true);

    /^*
     * Whether switching bars shows the newly active bar's name briefly above
     * the bar (REQ-HOT-22's CLIENT-preference notification).
     ^/
    public static final ForgeConfigSpec.BooleanValue SWITCH_TOAST =
            BUILDER.comment("Show the bar's name briefly after switching hotbars")
                    .define("display.switchToast", true);

    /^*
     * The ability menu's last registered tab; a persisted CLIENT
     * preference - search/filter state only, bar contents stay server
     * data.
     ^/
    public static final ForgeConfigSpec.ConfigValue<String> MENU_TAB =
            BUILDER.comment("Last menu tab chosen in the ability menu (empty = the All tab)")
                    .define("menu.lastTab", "");

    /^*
     * The last subcategory tab; same rules as {@link #MENU_TAB} - saved as
     * the pair {@code <tab>;<filter>} since the filter became tab-scoped.
     ^/
    public static final ForgeConfigSpec.ConfigValue<String> MENU_SUBCATEGORY =
            BUILDER.comment("Last subcategory filter chosen in the ability menu (empty = no filter)")
                    .define("menu.lastSubCategory", "");

    /^* Description pane wheel speed, lines per notch (owner: configurable). ^/
    public static final ForgeConfigSpec.IntValue DESCRIPTION_SCROLL_LINES =
            BUILDER.comment("Description pane lines scrolled per wheel notch")
                    .defineInRange("menu.descriptionScrollLines", 16, 1, 64);

    /^* Drag-to-assign: a row drag onto a slot cell assigns there. ^/
    public static final ForgeConfigSpec.BooleanValue DRAG_TO_ASSIGN =
            BUILDER.comment("Allow dragging an ability row onto a slot cell to assign it")
                    .define("menu.dragToAssign", true);

    /^*
     * The active menu style (issue #129): a registered style id, empty =
     * the shipped built-in (the Tensura RPG System palette sync) - a CLIENT
     * visual preference like the rest of the menu settings.
     ^/
    public static final ForgeConfigSpec.ConfigValue<String> MENU_STYLE =
            BUILDER.comment("The ability menu's style id (empty = the built-in style)")
                    .define("menu.style", "");

    /^*
     * The player's per-bar hotbar styles (issue #127): an encoded
     * {@code barId=styleId;...} string - a CLIENT visual preference, same
     * class as the filter prefs; bar contents stay server data. Parsing and
     * rewriting live pure in {@code HotbarStyles} (resource-location paths
     * never contain the separators).
     ^/
    public static final ForgeConfigSpec.ConfigValue<String> BAR_STYLES =
            BUILDER.comment("Per-bar hotbar styles as barId=styleId pairs separated by ';' "
                    + "(empty = vanilla default)")
            .define("menu.barStyles", "");

    /^* Show the bar horizontally (true) or vertically (false). ^/
    public static final ForgeConfigSpec.BooleanValue HORIZONTAL =
            BUILDER.comment("Bar orientation: true = horizontal, false = vertical")
                    .define("display.horizontal", true);

    /^* Bar opacity (0.0 = invisible, 1.0 = fully opaque). ^/
    public static final ForgeConfigSpec.DoubleValue OPACITY =
            BUILDER.comment("Bar opacity (0.0 to 1.0)")
                    .defineInRange("display.opacity", 1.0, 0.0, 1.0);

    /^* Show cooldown overlays on slots. ^/
    public static final ForgeConfigSpec.BooleanValue SHOW_COOLDOWNS =
            BUILDER.comment("Show cooldown progress on slots")
                    .define("display.showCooldowns", true);

    /^* Horizontal pixel offset from the anchor point. ^/
    public static final ForgeConfigSpec.IntValue OFFSET_X =
            BUILDER.comment("Horizontal offset (pixels) from the bar's anchor")
                    .defineInRange("display.offsetX", 0, -500, 500);

    /^* Vertical pixel offset from the anchor point. ^/
    public static final ForgeConfigSpec.IntValue OFFSET_Y =
            BUILDER.comment("Vertical offset (pixels) from the bar's anchor")
                    .defineInRange("display.offsetY", 0, -500, 500);

    /^* Render scale applied to the whole bar (1.0 = native size). ^/
    public static final ForgeConfigSpec.DoubleValue SCALE =
            BUILDER.comment("Bar render scale (0.5 to 2.0)")
                    .defineInRange("display.scale", 1.0, 0.5, 2.0);

    /^* Draw ability icons in assigned slots (falls back to a placeholder when absent). ^/
    public static final ForgeConfigSpec.BooleanValue SHOW_ICONS =
            BUILDER.comment("Draw ability icons in assigned slots")
                    .define("display.showIcons", true);

    /^*
     * Where the bar is placed on screen. Every anchor is a complete 2D rule, so
     * it is valid with either {@link #HORIZONTAL} value.
     ^/
    public static final ForgeConfigSpec.EnumValue<BarAnchor> ANCHOR =
            BUILDER.comment("Bar anchor: aboveHotbar, aboveXp, aboveStatus, leftEdge or rightEdge "
                            + "(valid with either orientation)")
                    .defineEnum("display.anchor", BarAnchor.ABOVE_HOTBAR);

    /^*
     * How {@link BarAnchor#ABOVE_STATUS} resolves the status-cluster height.
     * Only read when {@link #ANCHOR} is {@code aboveStatus}.
     ^/
    public static final ForgeConfigSpec.EnumValue<StatusAnchorMode> STATUS_ANCHOR_MODE =
            BUILDER.comment("aboveStatus height: DYNAMIC tracks the player's hearts, armor and "
                            + "oxygen; FIXED uses the vanilla baseline (only read when "
                            + "display.anchor = aboveStatus)")
                    .defineEnum("display.statusAnchorMode", StatusAnchorMode.DYNAMIC);

    /^* How long the bar-name switch toast stays on screen. ^/
    public static final ForgeConfigSpec.IntValue SWITCH_TOAST_DURATION_MS =
            BUILDER.comment("Milliseconds the bar's name stays on screen after a switch")
                    .defineInRange("display.switchToastDurationMs", 2500, 0, 10000);

    /^* How far above the bar the switch toast sits. ^/
    public static final ForgeConfigSpec.IntValue SWITCH_TOAST_OFFSET_Y =
            BUILDER.comment("Pixels above the bar the switch toast sits")
                    .defineInRange("display.switchToastOffsetY", 12, 0, 48);

    /^* Ability-list wheel speed, rows per notch. ^/
    public static final ForgeConfigSpec.IntValue LIST_SCROLL_ROWS =
            BUILDER.comment("Ability list rows scrolled per wheel notch")
                    .defineInRange("menu.listScrollRows", 1, 1, 8);

    /^* Whether opening the menu pauses the game (singleplayer). ^/
    public static final ForgeConfigSpec.BooleanValue PAUSE_GAME =
            BUILDER.comment("Whether opening the ability menu pauses the game (singleplayer)")
                    .define("menu.pauseGame", false);

    /^* Detail pane width as a percent of the screen. ^/
    public static final ForgeConfigSpec.IntValue DETAIL_PANE_WIDTH_PERCENT =
            BUILDER.comment("Detail pane width as a percent of the screen width")
                    .defineInRange("menu.detailPaneWidthPercent", 33, 25, 60);

    /^* Selected row/cell highlight alpha. ^/
    public static final ForgeConfigSpec.IntValue SELECTION_ALPHA =
            BUILDER.comment("Alpha (0-255) of the selected row and cell highlight")
                    .defineInRange("menu.selectionAlpha", 88, 0, 255);

    /^* Hovered row/cell highlight alpha. ^/
    public static final ForgeConfigSpec.IntValue HOVER_ALPHA =
            BUILDER.comment("Alpha (0-255) of the hovered row and cell highlight")
                    .defineInRange("menu.hoverAlpha", 55, 0, 255);

    /^* Drag distance before a press becomes a drag-to-assign. ^/
    public static final ForgeConfigSpec.IntValue DRAG_THRESHOLD_PX =
            BUILDER.comment("Pixels a row must move before a press becomes a drag-to-assign")
                    .defineInRange("menu.dragThresholdPx", 6, 1, 32);

    /^* Description-pane press-drag speed. ^/
    public static final ForgeConfigSpec.IntValue DETAIL_DRAG_PIXELS_PER_LINE =
            BUILDER.comment("Pixels of description-pane drag per scrolled line")
                    .defineInRange("menu.detailDragPixelsPerLine", 4, 1, 20);

    /^* Ability-list row height. ^/
    public static final ForgeConfigSpec.IntValue ROW_HEIGHT =
            BUILDER.comment("Ability list row height in pixels")
                    .defineInRange("menu.rowHeight", 36, 24, 64);

    /^* Slot-cell height (30 is the floor: the three-line cell needs it). ^/
    public static final ForgeConfigSpec.IntValue SLOT_CELL_HEIGHT =
            BUILDER.comment("Slot cell height in pixels (30 minimum - the three-line cell "
                            + "needs it)")
                    .defineInRange("menu.slotCellHeight", 32, 30, 48);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private HotbarClientConfig() {
    }
}

*/
//?} elif fabric {
/*
package org.bitwisemadness.abilityhotbar.config;

/^*
 * Client-side display preferences (REQ-CFG-01/02) - the fabric arm: the
 * same thirty values as the spec arms, backed by the SAME
 * {@code config/ability_hotbar.json} file the server arm reads. The
 * shared file's shape is the dotted TOML keys mapped to nested JSON
 * objects - one top-level section per key domain: the server ceilings
 * under {@code hotbar} (the server arm's keys), the client display
 * preferences under {@code display}, and the client menu preferences
 * under {@code menu}. No extra nesting is introduced: the JSON mirrors
 * the spec config's key tree, so a value moves between loaders without
 * renaming.
 *
 * <p>Read once at init from the entrypoint, which runs on both physical
 * sides - the client values are only ever read by client code paths, the
 * same contract the spec arms' CLIENT config carries (a dedicated server
 * never loads that spec). Every key is optional: an absent or unreadable
 * file leaves every shipped default standing, and a wrong-typed value
 * logs and falls back - the loud-but-safe contract the other fabric
 * config arms use. The spec arms' ranges are documentation here: the
 * file is hand-edited by the player who owns its sanity, and the
 * load-bearing preferences clamp downstream (the render size reads
 * through {@link HotbarConfig} against the server ceiling) - the JSON
 * layer never widens server policy.
 *
 * <p>The readers are the fabric consumers' read surface: the spec arms'
 * static spec fields stay loader-side, and each consumer's fabric branch
 * swaps {@code FIELD.get()} for the same-named camelCase reader. The
 * menu-screen write-backs (the persisted tab/filter/style preferences)
 * ride the session holders, and {@link #writeBack()} commits them to
 * the file at the menu's close (2h-3h): the file becomes machine-written
 * on this loader - a deliberate amendment of the hand-edited override
 * contract (2h-3b). The commit is a read-modify-write over the file's
 * current contents: only the keys this session owns change, unknown
 * keys and untouched preferences survive every commit, and a value the
 * session never wrote stays unclaimed - the hand editor keeps
 * everything but the four menu preferences the player actually
 * changed. The spec loaders differ by design: their write-backs
 * persist through the loader's TOML machinery, never this file.
 ^/
public final class HotbarClientConfig {

    private HotbarClientConfig() {
    }

    /^* Whether the override file was loaded (the entrypoint logs once). ^/
    private static com.google.gson.JsonObject fabricOverrides;

    /^* The shared config file's name (both arms resolve it under the config dir). ^/
    private static final String FILE_NAME = "ability_hotbar.json";

    /^* Called from the fabric entrypoint at init. ^/
    public static void register() {
        try {
            var path = net.fabricmc.loader.api.FabricLoader.getInstance()
                    .getConfigDir().resolve(FILE_NAME);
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

    private static com.google.gson.JsonElement override(String dottedKey) {
        if (fabricOverrides == null) {
            return null;
        }
        com.google.gson.JsonElement value = fabricOverrides;
        for (String part : dottedKey.split("\\.")) {
            value = value != null && value.isJsonObject()
                    ? value.getAsJsonObject().get(part) : null;
        }
        return value;
    }

    private static Integer intOverride(String dottedKey) {
        com.google.gson.JsonElement value = override(dottedKey);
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

    private static Double doubleOverride(String dottedKey) {
        com.google.gson.JsonElement value = override(dottedKey);
        if (value == null || !value.isJsonPrimitive()) {
            return null;
        }
        try {
            return Double.valueOf(value.getAsDouble());
        } catch (RuntimeException badType) {
            System.err.println("[ability_hotbar] config key " + dottedKey
                    + " held an invalid value (" + badType + "); using the default");
            return null;
        }
    }

    /^*
     * Gson parses any primitive for a boolean (strings parse, numbers
     * differ from zero) - never throws; the ternary form stays
     * SpotBugs-clean.
     ^/
    private static Boolean boolOverride(String dottedKey) {
        com.google.gson.JsonElement value = override(dottedKey);
        return value != null && value.isJsonPrimitive()
                ? Boolean.valueOf(value.getAsBoolean()) : null;
    }

    private static String stringOverride(String dottedKey) {
        com.google.gson.JsonElement value = override(dottedKey);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }

    /^* The enum constant name exactly as the spec config writes it. ^/
    private static <E extends Enum<E>> E enumOr(String dottedKey, E fallback) {
        String raw = stringOverride(dottedKey);
        if (raw == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(fallback.getDeclaringClass(), raw);
        } catch (RuntimeException badValue) {
            System.err.println("[ability_hotbar] config key " + dottedKey
                    + " held an invalid value (" + badValue + "); using the default");
            return fallback;
        }
    }

    private static int intOr(String dottedKey, int fallback) {
        Integer override = intOverride(dottedKey);
        return override != null ? override : fallback;
    }

    private static double doubleOr(String dottedKey, double fallback) {
        Double override = doubleOverride(dottedKey);
        return override != null ? override : fallback;
    }

    private static boolean boolOr(String dottedKey, boolean fallback) {
        Boolean override = boolOverride(dottedKey);
        return override != null ? override : fallback;
    }

    private static String stringOr(String dottedKey, String fallback) {
        String override = stringOverride(dottedKey);
        return override != null ? override : fallback;
    }

    /^*
     * The menu screen's session preferences (the 2h-3f write-back seam,
     * completed by the 2h-3h disk commit): the four values the menu
     * writes live in memory for the session's reads, seeded by the
     * file's answer on first read, and {@link #writeBack()} commits
     * them to the file at the menu's close. A value the session never
     * wrote stays unclaimed (null), so the file keeps its own. Client
     * thread only.
     ^/
    private static String sessionMenuTab;
    private static String sessionMenuSubCategory;
    private static String sessionMenuStyle;
    private static String sessionBarStyles;

    /^* Whether a session value actually changed since the last commit. ^/
    private static boolean sessionDirty;

    /^* Records the last menu tab (empty = the All tab); committed at the menu's close. ^/
    public static void setMenuTab(String value) {
        String next = value == null ? "" : value;
        if (!menuTab().equals(next)) {
            sessionMenuTab = next;
            sessionDirty = true;
        }
    }

    /^* Records the last subcategory pair; committed at the menu's close. ^/
    public static void setMenuSubCategory(String value) {
        String next = value == null ? "" : value;
        if (!menuSubCategory().equals(next)) {
            sessionMenuSubCategory = next;
            sessionDirty = true;
        }
    }

    /^* Records the active menu style id (empty = built-in); committed at the menu's close. ^/
    public static void setMenuStyle(String value) {
        String next = value == null ? "" : value;
        if (!menuStyle().equals(next)) {
            sessionMenuStyle = next;
            sessionDirty = true;
        }
    }

    /^* Records the per-bar hotbar styles string; committed at the menu's close. ^/
    public static void setBarStyles(String value) {
        String next = value == null ? "" : value;
        if (!barStyles().equals(next)) {
            sessionBarStyles = next;
            sessionDirty = true;
        }
    }

    /^*
     * Commits the session-owned menu preferences to the config file
     * (2h-3h) - the menu screen's close is the commit point, one write
     * per close rather than per keystroke. The write is a
     * read-modify-write over the file's CURRENT contents: the parsed
     * tree gains the four session values and loses nothing else, so
     * unknown keys and untouched preferences survive every commit. A
     * value the session never wrote stays unclaimed and the file keeps
     * its own. No-op when nothing changed; a failed commit logs, leaves
     * the file untouched and stays dirty for the next close.
     ^/
    public static void writeBack() {
        if (!sessionDirty) {
            return;
        }
        if (writeMenuPreferences()) {
            sessionDirty = false;
        }
    }

    /^*
     * The write half: parse the file fresh - never the init-time
     * snapshot, so a mid-session hand edit survives the commit - apply
     * the owned values through {@link #applyOverride}, and write
     * atomically. Returns whether the commit landed.
     ^/
    private static boolean writeMenuPreferences() {
        boolean owned = sessionMenuTab != null || sessionMenuSubCategory != null
                || sessionMenuStyle != null || sessionBarStyles != null;
        if (!owned) {
            return true;
        }
        com.google.gson.JsonObject root = parseForWrite();
        if (root == null) {
            return false;
        }
        boolean applied = (sessionMenuTab == null
                        || applyOverride(root, "menu.lastTab", sessionMenuTab))
                && (sessionMenuSubCategory == null
                        || applyOverride(root, "menu.lastSubCategory", sessionMenuSubCategory))
                && (sessionMenuStyle == null
                        || applyOverride(root, "menu.style", sessionMenuStyle))
                && (sessionBarStyles == null
                        || applyOverride(root, "menu.barStyles", sessionBarStyles));
        if (!applied) {
            System.err.println("[ability_hotbar] the config's menu section is not"
                    + " an object; the write-back refuses to overwrite it");
            return false;
        }
        return writeAtomically(root);
    }

    /^*
     * The write's read half: the file's contents parsed fresh, an empty
     * tree when the file is absent. Null when the file exists but is
     * unreadable - the commit refuses rather than replacing a file it
     * cannot interpret (the loud-but-safe contract, write side).
     ^/
    private static com.google.gson.JsonObject parseForWrite() {
        java.nio.file.Path path = fabricConfigPath();
        if (!java.nio.file.Files.exists(path)) {
            return new com.google.gson.JsonObject();
        }
        try (var reader = java.nio.file.Files.newBufferedReader(path,
                java.nio.charset.StandardCharsets.UTF_8)) {
            return com.google.gson.JsonParser.parseReader(reader)
                    .getAsJsonObject();
        } catch (Exception unreadable) {
            System.err.println("[ability_hotbar] the config file is unreadable;"
                    + " the write-back refuses to replace it: " + unreadable);
            return null;
        }
    }

    /^*
     * The read walker inverted: descends {@code dottedKey} through
     * {@code root}, creating intermediate objects as needed, and sets
     * the leaf. False when an intermediate member exists but is not an
     * object - a shape the read side also ignores, refused rather than
     * destroyed. Package-private for the fixture.
     ^/
    static boolean applyOverride(com.google.gson.JsonObject root,
            String dottedKey, String value) {
        com.google.gson.JsonObject node = root;
        String[] parts = dottedKey.split("\\.");
        for (int i = 0; i < parts.length - 1; i++) {
            com.google.gson.JsonElement next = node.get(parts[i]);
            if (next != null && !next.isJsonObject()) {
                return false;
            }
            if (next == null) {
                com.google.gson.JsonObject created = new com.google.gson.JsonObject();
                node.add(parts[i], created);
                node = created;
            } else {
                node = next.getAsJsonObject();
            }
        }
        node.addProperty(parts[parts.length - 1], value);
        return true;
    }

    /^*
     * The crash-safe half: write the parsed tree to a temp sibling,
     * then move it over the target - the target is only ever replaced
     * by a complete file, never partially written. Pretty-printed
     * UTF-8, so the file stays hand-editable; Gson preserves the parsed
     * key order, so a commit's diff stays minimal. The atomic move
     * degrades to a plain replace where the filesystem cannot promise
     * it. The menu screen is modal and this runs on the client thread,
     * so there is exactly one writer at a time.
     ^/
    private static boolean writeAtomically(com.google.gson.JsonObject root) {
        java.nio.file.Path path = fabricConfigPath();
        java.nio.file.Path temp = path.resolveSibling(FILE_NAME + ".tmp");
        try {
            java.nio.file.Path dir = path.getParent();
            if (dir != null) {
                java.nio.file.Files.createDirectories(dir);
            }
            try (var writer = java.nio.file.Files.newBufferedWriter(temp,
                    java.nio.charset.StandardCharsets.UTF_8)) {
                com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                        .setPrettyPrinting().create();
                gson.toJson(root, writer);
            }
            try {
                java.nio.file.Files.move(temp, path,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                java.nio.file.Files.move(temp, path,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (Exception ioNoise) {
            System.err.println("[ability_hotbar] the config write-back failed;"
                    + " the file stands unchanged: " + ioNoise);
            return false;
        }
    }

    /^* The shared config file (the same path both arms read at init). ^/
    private static java.nio.file.Path fabricConfigPath() {
        return net.fabricmc.loader.api.FabricLoader.getInstance()
                .getConfigDir().resolve("ability_hotbar.json");
    }

    /^* Preferred slots per hotbar bar (clamped to the server's maxSlots downstream): default 9. ^/
    public static int slotsPerBar() {
        return intOr("display.slotsPerBar", 9);
    }

    /^* Built-in hotbars in the cycle set (clamped to the server's maxBars downstream): default 3. ^/
    public static int hotbarCount() {
        return intOr("display.hotbarCount", 3);
    }

    /^* Wheel cycling skips bars with no assigned abilities (direct selection never skips): default true. ^/
    public static boolean skipEmptyBars() {
        return boolOr("display.skipEmptyBars", true);
    }

    /^* Show the bar's name briefly after switching hotbars: default true. ^/
    public static boolean switchToast() {
        return boolOr("display.switchToast", true);
    }

    /^* Last menu tab chosen in the ability menu (empty = the All tab). ^/
    public static String menuTab() {
        return sessionMenuTab != null ? sessionMenuTab : stringOr("menu.lastTab", "");
    }

    /^* Last subcategory filter chosen in the ability menu (empty = no filter). ^/
    public static String menuSubCategory() {
        return sessionMenuSubCategory != null ? sessionMenuSubCategory
                : stringOr("menu.lastSubCategory", "");
    }

    /^* Description pane lines scrolled per wheel notch: default 16. ^/
    public static int descriptionScrollLines() {
        return intOr("menu.descriptionScrollLines", 16);
    }

    /^* Allow dragging an ability row onto a slot cell to assign it: default true. ^/
    public static boolean dragToAssign() {
        return boolOr("menu.dragToAssign", true);
    }

    /^* The ability menu's style id (empty = the built-in style). ^/
    public static String menuStyle() {
        return sessionMenuStyle != null ? sessionMenuStyle : stringOr("menu.style", "");
    }

    /^* Per-bar hotbar styles as barId=styleId pairs separated by ';' (empty = vanilla default). ^/
    public static String barStyles() {
        return sessionBarStyles != null ? sessionBarStyles : stringOr("menu.barStyles", "");
    }

    /^* Bar orientation: true = horizontal, false = vertical. Default true. ^/
    public static boolean horizontal() {
        return boolOr("display.horizontal", true);
    }

    /^* Bar opacity 0.0 to 1.0: default 1.0. ^/
    public static double opacity() {
        return doubleOr("display.opacity", 1.0);
    }

    /^* Show cooldown progress on slots: default true. ^/
    public static boolean showCooldowns() {
        return boolOr("display.showCooldowns", true);
    }

    /^* Horizontal offset (pixels) from the bar's anchor: default 0. ^/
    public static int offsetX() {
        return intOr("display.offsetX", 0);
    }

    /^* Vertical offset (pixels) from the bar's anchor: default 0. ^/
    public static int offsetY() {
        return intOr("display.offsetY", 0);
    }

    /^* Bar render scale 0.5 to 2.0: default 1.0. ^/
    public static double scale() {
        return doubleOr("display.scale", 1.0);
    }

    /^* Draw ability icons in assigned slots: default true. ^/
    public static boolean showIcons() {
        return boolOr("display.showIcons", true);
    }

    /^* Bar anchor: the BarAnchor constant name the spec config writes. Default ABOVE_HOTBAR. ^/
    public static BarAnchor anchor() {
        return enumOr("display.anchor", BarAnchor.ABOVE_HOTBAR);
    }

    /^* aboveStatus height: the StatusAnchorMode constant name. Default DYNAMIC. ^/
    public static StatusAnchorMode statusAnchorMode() {
        return enumOr("display.statusAnchorMode", StatusAnchorMode.DYNAMIC);
    }

    /^* Milliseconds the bar's name stays on screen after a switch: default 2500. ^/
    public static int switchToastDurationMs() {
        return intOr("display.switchToastDurationMs", 2500);
    }

    /^* Pixels above the bar the switch toast sits: default 12. ^/
    public static int switchToastOffsetY() {
        return intOr("display.switchToastOffsetY", 12);
    }

    /^* Ability list rows scrolled per wheel notch: default 1. ^/
    public static int listScrollRows() {
        return intOr("menu.listScrollRows", 1);
    }

    /^* Whether opening the ability menu pauses the game (singleplayer): default false. ^/
    public static boolean pauseGame() {
        return boolOr("menu.pauseGame", false);
    }

    /^* Detail pane width as a percent of the screen width: default 33. ^/
    public static int detailPaneWidthPercent() {
        return intOr("menu.detailPaneWidthPercent", 33);
    }

    /^* Alpha (0-255) of the selected row and cell highlight: default 88. ^/
    public static int selectionAlpha() {
        return intOr("menu.selectionAlpha", 88);
    }

    /^* Alpha (0-255) of the hovered row and cell highlight: default 55. ^/
    public static int hoverAlpha() {
        return intOr("menu.hoverAlpha", 55);
    }

    /^* Pixels a row must move before a press becomes a drag-to-assign: default 6. ^/
    public static int dragThresholdPx() {
        return intOr("menu.dragThresholdPx", 6);
    }

    /^* Pixels of description-pane drag per scrolled line: default 4. ^/
    public static int detailDragPixelsPerLine() {
        return intOr("menu.detailDragPixelsPerLine", 4);
    }

    /^* Ability list row height in pixels: default 36. ^/
    public static int rowHeight() {
        return intOr("menu.rowHeight", 36);
    }

    /^* Slot cell height in pixels: default 32. ^/
    public static int slotCellHeight() {
        return intOr("menu.slotCellHeight", 32);
    }
}

*/
//?}
