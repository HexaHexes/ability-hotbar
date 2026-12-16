//? if fabric {
/*package org.bitwisemadness.abilityhotbar.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

/^*
 * The fabric entrypoint. Phases 1-2h-2b wire the server config's
 * fabric branch ({@code config/ability_hotbar.json}), the bar-state
 * SavedData store, and the snapshot sync: the S2C codec registers here
 * (both ends must register before any receiver, and this entrypoint
 * runs on both), while the receiver itself lives in the client
 * entrypoint. The C2S payload family and the keybinds' fabric branches
 * land in the following phases, each its own PR.
 ^/
public final class AbilityHotbarFabric implements ModInitializer {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        org.bitwisemadness.abilityhotbar.config.HotbarServerConfig.register();
        org.bitwisemadness.abilityhotbar.state.BarStateAttachments.register();
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(
                org.bitwisemadness.abilityhotbar.network.BarStateSnapshotPayload.TYPE,
                org.bitwisemadness.abilityhotbar.network.BarStateSnapshotPayload.STREAM_CODEC);
        LOGGER.info("Ability Hotbar (fabric) initialized - Phase 2h-2b: the snapshot sync");
    }
}

*///?}
