//? if fabric {
/*package org.bitwisemadness.abilityhotbar.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

/^*
 * The fabric entrypoint. Phase 1 ships the loader presence: the
 * loader-neutral surface compiles on this node under the //? if !fabric
 * gate. The keybinds, the sync payloads, the core compat and the config
 * enums' fabric branches land in the following phases, each its own PR
 * - so this hook wires nothing yet.
 ^/
public final class AbilityHotbarFabric implements ModInitializer {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("Ability Hotbar (fabric) initialized - Phase 1: the loader-neutral surface");
    }
}

*///?}
