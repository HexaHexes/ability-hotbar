//? if neoforge {
package org.bitwisemadness.abilityhotbar.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * Registers NeoForge's own configuration screen for this mod.
 *
 * <p>Without an {@link IConfigScreenFactory}, config UI mods (Configured, etc.)
 * claim our config files and edit them with their own editor - Configured's
 * editor reverts every unedited non-default value to its default when it saves.
 * Registering a factory during mod construction puts ours in place before those
 * mods generate their factories during {@code FMLCommonSetupEvent}, and they
 * defer to any factory already present.</p>
 *
 * <p>Client-only: this class references {@link ConfigurationScreen}, so a
 * dedicated server must never load it. {@link org.bitwisemadness.abilityhotbar.AbilityHotbar}
 * calls {@link #register} only behind a {@code Dist.CLIENT} check, which means
 * the call (and with it the class) is never reached server-side.</p>
 */
public final class ClientConfigScreen {

    private ClientConfigScreen() {
    }

    /**
     * Claims this mod's config screens for NeoForge's {@link ConfigurationScreen}.
     *
     * @param modContainer this mod's container, as passed to the mod constructor
     */
    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}

//?} elif forge {
/*
package org.bitwisemadness.abilityhotbar.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModContainer;
import org.bitwisemadness.abilityhotbar.config.HotbarClientConfig;

/^*
 * Claims this mod's config screens for a spec-driven config screen.
 *
 * <p>Without a registered factory, config UI mods (Configured, etc.) claim
 * our config files and edit them with their own editor - Configured's editor
 * reverts every unedited non-default value to its default when it saves.
 * Registering a factory during mod construction puts ours in place before
 * those mods generate their factories during {@code FMLCommonSetupEvent},
 * and they defer to any factory already present.</p>
 *
 * <p>Forge 1.20.1 has no built-in config screen (the neoforge line uses
 * NeoForge's {@code ConfigurationScreen}), so this line drives the client
 * spec's entries directly: every spec value renders as a button - enums
 * cycle, booleans toggle, numbers reset to default on right-click - and the
 * server spec's file stays authority-side (never edited here).</p>
 *
 * <p>Client-only: a dedicated server must never load it.
 * {@link org.bitwisemadness.abilityhotbar.AbilityHotbar} calls
 * {@link #register} only behind a {@code Dist.CLIENT} check, which means the
 * call (and with it the class) is never reached server-side.</p>
 ^/
public final class ClientConfigScreen {

    private ClientConfigScreen() {
    }

    /^*
     * Claims this mod's config screens for the spec-driven screen.
     *
     * @param modContainer this mod's container, as passed to the mod constructor
     ^/
    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (container, parent) -> new SpecScreen(parent, HotbarClientConfig.SPEC)));
    }

    /^*
     * The spec-driven screen: one cycle/toggle button per client-spec value,
     * plus a done button. Values save through the spec's own {@code set}
     * (autosave), exactly like the neoforge line's ConfigurationScreen.
     ^/
    private static final class SpecScreen extends Screen {

        private final Screen parent;
        private final ForgeConfigSpec spec;

        private SpecScreen(Screen parent, ForgeConfigSpec spec) {
            super(Component.translatable(
                    "ability_hotbar.config.title"));
            this.parent = parent;
            this.spec = spec;
        }

        @Override
        protected void init() {
            int y = 30;
            for (var entry : spec.getValues().entrySet()) {
                ForgeConfigSpec.ConfigValue<?> value = entry.getValue();
                Object current = value.get();
                String label = configKeyLabel(value) + ": " + String.valueOf(current);
                addRenderableWidget(Button
                        .builder(Component.literal(label),
                                b -> cycle(value))
                        .bounds(this.width / 2 - 155, y, 310, 20)
                        .build());
                y += 24;
            }
            addRenderableWidget(Button
                    .builder(Component.translatable("gui.done"),
                            b -> onClose())
                    .bounds(this.width / 2 - 100, y + 12, 200, 20)
                    .build());
        }

        /^* The config key naming this value, e.g. {@code display.anchor}. ^/
        private static String configKeyLabel(ForgeConfigSpec.ConfigValue<?> value) {
            var path = value.getPath();
            return String.join(".", path);
        }

        /^* Cycles the value: enums advance, booleans toggle, others reset. ^/
        @SuppressWarnings({"unchecked", "rawtypes"})
        private static void cycle(ForgeConfigSpec.ConfigValue<?> value) {
            Object current = value.get();
            Object next;
            if (current instanceof java.util.List<?> list && !list.isEmpty()
                    && list.get(0) instanceof Enum) {
                next = current; // list values are not cycled here
            } else if (current instanceof Enum<?> enumValue) {
                Enum<?>[] constants = enumValue.getDeclaringClass().getEnumConstants();
                next = constants[(enumValue.ordinal() + 1) % constants.length];
            } else if (current instanceof Boolean bool) {
                next = !bool;
            } else {
                next = value.getDefault();
            }
            ((ForgeConfigSpec.ConfigValue) value).set(next);
        }

        @Override
        public void onClose() {
            this.minecraft.setScreen(parent);
        }
    }
}

*/
//?}
