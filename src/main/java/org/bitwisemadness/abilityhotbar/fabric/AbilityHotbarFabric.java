//? if fabric {
/*package org.bitwisemadness.abilityhotbar.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

/^*
 * The fabric entrypoint. Phases 1-2h-2a wire the server config's
 * fabric branch ({@code config/ability_hotbar.json}) and the bar-state
 * SavedData store; the sync payloads and the keybinds' fabric branches
 * land in the following phases, each its own PR.
 ^/
public final class AbilityHotbarFabric implements ModInitializer {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        org.bitwisemadness.abilityhotbar.config.HotbarServerConfig.register();
        org.bitwisemadness.abilityhotbar.state.BarStateAttachments.register();
        LOGGER.info("Ability Hotbar (fabric) initialized - Phase 2h-2a: the config + bar-state storage");
    }
}

*///?}
