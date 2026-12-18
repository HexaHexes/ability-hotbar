//? if !fabric {
package org.bitwisemadness.abilityhotbar.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
//? if neoforge {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
//?} elif forge {
/*
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
*/
//?}
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.lwjgl.glfw.GLFW;

/**
 * The hotbar's rebindable keybindings (REQ-HOT-10/11/17, SPIKE-hot-3).
 *
 * <p>Twenty-two bound defaults on the mod's own category - never
 * {@code key.irons_spellbooks.*}: Ctrl+1..9 activates a slot directly,
 * Alt+1..9 and Alt+0 switch bars directly, G activates the selected slot,
 * the grave accent (left of 1) opens the ability menu, and Right Ctrl
 * toggles ability mode - plus nine deliberately <b>unbound</b>
 * slot-activation bindings for slots 10..18 (hotbar#86: no default value,
 * rebindable, claiming no key). Ctrl+wheel (slot) and Alt+wheel (bar)
 * selection are not KeyMappings (the wheel has no Controls entry) and are
 * routed from {@link HotbarInputHandler}.</p>
 *
 * <p>The Ctrl+number and Alt+number binds use {@link KeyModifier#CONTROL} /
 * {@link KeyModifier#ALT}, so NeoForge claims the digit only while that
 * modifier is held and leaves the vanilla hotbar's plain 1..9/0 untouched -
 * the vanilla-digit suppression the controls spec requires. Like the Ctrl
 * binds, either side of the modifier activates a bind (NeoForge's modifier
 * matching is side-agnostic; Left Alt/Left Ctrl are the primary keys).
 * Registered for the physical client only, so a dedicated server never loads
 * this class.</p>
 */
//? if 1.21.1 {
@EventBusSubscriber(modid = AbilityHotbar.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//?} elif 1.20.1 {
/*
@Mod.EventBusSubscriber(modid = AbilityHotbar.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
*/
//?}
public final class HotbarKeybinds {

    /** Own keybinding category - shown as its own group in the Controls screen. */
    public static final String CATEGORY = "key.categories.abilityhotbar";

    /**
     * Ctrl+1..9: activate the corresponding slot directly (REQ-HOT-11).
     * Package-private: a public mutable array would let any class rewrite it.
     *
     * <p>Slots 10..18 (reachable once {@code hotbar.maxSlots} allows more
     * than nine, hotbar#86) use the same bindings with <b>no default value</b>
     * - {@code GLFW_KEY_UNKNOWN} claims no key until the player binds one in
     * the Controls screen; the Ctrl modifier stays as the family default so a
     * user-assigned key behaves like the rest.</p>
     */
    static final KeyMapping[] ACTIVATE_SLOT = new KeyMapping[18];

    /**
     * Alt+1..9, Alt+0: switch to the corresponding bar directly - index 0..8
     * for digits 1..9, index 9 for the 0 key (bar 10) (REQ-HOT-22).
     * Package-private for the same reason as {@link #ACTIVATE_SLOT}.
     */
    static final KeyMapping[] SWITCH_BAR = new KeyMapping[10];

    /** G: activate the currently selected slot (REQ-HOT-11). */
    public static final KeyMapping ACTIVATE_SELECTED;

    /** Grave accent (left of 1): open the ability management menu (hotbar#27). */
    public static final KeyMapping OPEN_MENU;

    /** Right Ctrl: toggle ability mode (flow owned by HexaHexes/tensura-iss-integration#51). */
    public static final KeyMapping ABILITY_MODE;

    static {
        for (int i = 0; i < ACTIVATE_SLOT.length; i++) {
            // Slots 1..9 default to Ctrl+1..9; slots 10..18 ship unbound
            // (GLFW_KEY_UNKNOWN) - rebindable, claiming no default key (#86).
            int key = i < 9 ? GLFW.GLFW_KEY_1 + i : GLFW.GLFW_KEY_UNKNOWN;
            ACTIVATE_SLOT[i] = new KeyMapping(
                    "key.abilityhotbar.activate_slot_" + (i + 1),
                    KeyConflictContext.IN_GAME,
                    KeyModifier.CONTROL,
                    InputConstants.Type.KEYSYM,
                    key,
                    CATEGORY);
        }
        for (int i = 0; i < SWITCH_BAR.length; i++) {
            // digits 1..9 then 0: GLFW_KEY_1..9 are consecutive, GLFW_KEY_0 is not
            int key = i < 9 ? GLFW.GLFW_KEY_1 + i : GLFW.GLFW_KEY_0;
            SWITCH_BAR[i] = new KeyMapping(
                    "key.abilityhotbar.switch_bar_" + (i + 1),
                    KeyConflictContext.IN_GAME,
                    KeyModifier.ALT,
                    InputConstants.Type.KEYSYM,
                    key,
                    CATEGORY);
        }
        ACTIVATE_SELECTED = new KeyMapping(
                "key.abilityhotbar.activate_selected",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY);
        OPEN_MENU = new KeyMapping(
                "key.abilityhotbar.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_GRAVE_ACCENT,
                CATEGORY);
        // Unbound by default (tensura-iss-integration#51's conflict
        // ruling): Tensura's native next-mode key IS Right Ctrl (GLFW
        // 342) - sharing it would advance twice per press; ours is rebindable.
        ABILITY_MODE = new KeyMapping(
                "key.abilityhotbar.ability_mode",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY);
    }

    private HotbarKeybinds() {
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        for (KeyMapping key : ACTIVATE_SLOT) {
            event.register(key);
        }
        for (KeyMapping key : SWITCH_BAR) {
            event.register(key);
        }
        event.register(ACTIVATE_SELECTED);
        event.register(OPEN_MENU);
        event.register(ABILITY_MODE);
    }
}
//?}

//? if fabric {
/*
package org.bitwisemadness.abilityhotbar.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/^*
 * The hotbar's rebindable keybindings (REQ-HOT-10/11/17, SPIKE-hot-3) -
 * the fabric arm: the same 31 mappings in the mod's own category,
 * registered through {@code KeyBindingHelper.registerKeyBinding} from the
 * client entrypoint (fabric has no MOD-bus registration event).
 *
 * <p><b>The modifier chords are in-code, not in the mapping:</b> fabric's
 * keybinding module has no {@code KeyConflictContext}/{@code KeyModifier}
 * layer, so the chord binds register as plain-key mappings - the vanilla
 * four-arg constructor - and {@link HotbarInputHandler} enforces
 * {@code hasControlDown()}/{@code hasAltDown()} at handling time. Two
 * consequences, both honest ports of the spec arms' semantics: the
 * Controls screen shows the bare digit for a chord bind (the spec screens
 * show "CTRL+1"), and a plain digit press also queues a click here, which
 * the tick loop drains untouched when its modifier is absent - the vanilla
 * hotbar's plain 1..9/0 stay vanilla either way (the spec arms'
 * vanilla-digit suppression, reproduced in code).</p>
 *
 * <p>Everything else matches the spec arms: slots 1..9 default to the
 * digits, slots 10..18 ship {@code GLFW_KEY_UNKNOWN} (unbound, rebindable,
 * hotbar#86), Alt+1..9/0 switch bars, G activates the selected slot, the
 * grave accent opens the ability menu, and the mode toggle stays unbound
 * (Tensura's native next-mode key IS Right Ctrl).</p>
 ^/
public final class HotbarKeybinds {

    /^* Own keybinding category - shown as its own group in the Controls screen. ^/
    public static final String CATEGORY = "key.categories.abilityhotbar";

    /^*
     * Slots 1..9 default to the digits (the Ctrl half of the spec arms'
     * Ctrl+1..9 chord lives in {@link HotbarInputHandler}); slots 10..18
     * ship <b>no default value</b> - {@code GLFW_KEY_UNKNOWN} claims no key
     * until the player binds one in the Controls screen (hotbar#86).
     ^/
    static final KeyMapping[] ACTIVATE_SLOT = new KeyMapping[18];

    /^*
     * Digits 1..9 then 0 for bar 10 (the Alt half of the spec arms'
     * Alt+1..9/0 chord lives in {@link HotbarInputHandler}).
     ^/
    static final KeyMapping[] SWITCH_BAR = new KeyMapping[10];

    /^* G: activate the currently selected slot (REQ-HOT-11). ^/
    public static final KeyMapping ACTIVATE_SELECTED;

    /^* Grave accent (left of 1): open the ability management menu (hotbar#27). ^/
    public static final KeyMapping OPEN_MENU;

    /^* Unbound by default: Tensura's native next-mode key IS Right Ctrl (GLFW 342). ^/
    public static final KeyMapping ABILITY_MODE;

    static {
        for (int i = 0; i < ACTIVATE_SLOT.length; i++) {
            // digits 1..9 are consecutive, then the unbound tail
            int key = i < 9 ? GLFW.GLFW_KEY_1 + i : GLFW.GLFW_KEY_UNKNOWN;
            ACTIVATE_SLOT[i] = new KeyMapping(
                    "key.abilityhotbar.activate_slot_" + (i + 1),
                    InputConstants.Type.KEYSYM,
                    key,
                    CATEGORY);
        }
        for (int i = 0; i < SWITCH_BAR.length; i++) {
            // digits 1..9 then 0: GLFW_KEY_1..9 are consecutive, GLFW_KEY_0 is not
            int key = i < 9 ? GLFW.GLFW_KEY_1 + i : GLFW.GLFW_KEY_0;
            SWITCH_BAR[i] = new KeyMapping(
                    "key.abilityhotbar.switch_bar_" + (i + 1),
                    InputConstants.Type.KEYSYM,
                    key,
                    CATEGORY);
        }
        ACTIVATE_SELECTED = new KeyMapping(
                "key.abilityhotbar.activate_selected",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY);
        OPEN_MENU = new KeyMapping(
                "key.abilityhotbar.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_GRAVE_ACCENT,
                CATEGORY);
        ABILITY_MODE = new KeyMapping(
                "key.abilityhotbar.ability_mode",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY);
    }

    private HotbarKeybinds() {
    }

    /^* Registers all 31 mappings (fabric's init-time registration path). ^/
    public static void register() {
        for (KeyMapping key : ACTIVATE_SLOT) {
            KeyBindingHelper.registerKeyBinding(key);
        }
        for (KeyMapping key : SWITCH_BAR) {
            KeyBindingHelper.registerKeyBinding(key);
        }
        KeyBindingHelper.registerKeyBinding(ACTIVATE_SELECTED);
        KeyBindingHelper.registerKeyBinding(OPEN_MENU);
        KeyBindingHelper.registerKeyBinding(ABILITY_MODE);
    }
}

*///?}
