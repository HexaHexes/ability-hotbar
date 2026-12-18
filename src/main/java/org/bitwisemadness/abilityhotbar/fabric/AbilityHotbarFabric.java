//? if fabric {
/*package org.bitwisemadness.abilityhotbar.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

/^*
 * The fabric entrypoint. Phases 1-2h-3ab wire both config branches (the
 * server ceilings and the client preferences, one shared
 * {@code config/ability_hotbar.json}), the bar-state SavedData store,
 * and the network registrar: every codec registers before any receiver,
 * and the C2S receivers bind the server-side global registry (they only
 * ever fire on the logical server - in singleplayer the integrated
 * server shares this JVM), while the S2C receiver lives in the client
 * entrypoint. The client surface (keybinds, input, HUD, the addon-bar
 * draw) lives there too - phase 2h-3cde, and the menu screen rides there
 * as well since 2h-3f (core 2t's sync package + 2s's discovery un-gated
 * its last dependencies).
 ^/
public final class AbilityHotbarFabric implements ModInitializer {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        org.bitwisemadness.abilityhotbar.config.HotbarServerConfig.register();
        org.bitwisemadness.abilityhotbar.config.HotbarClientConfig.register();
        org.bitwisemadness.abilityhotbar.state.BarStateAttachments.register();
        org.bitwisemadness.abilityhotbar.network.HotbarNetwork.register();
        LOGGER.info("Ability Hotbar (fabric) initialized - Phase 2h-3ab: the C2S payload family + the client config");
    }
}

*///?}
