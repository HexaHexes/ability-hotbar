//? if fabric {
/*package org.bitwisemadness.abilityhotbar.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.bitwisemadness.abilityhotbar.network.BarStateSnapshotPayload;

/^*
 * The fabric client entrypoint: registers the snapshot receiver so the
 * client's bar cache tracks the server's authoritative state (2h-2b).
 * Receiver-only by design - a client-only registration cannot run on a
 * dedicated server, so it lives here and not in the common entrypoint.
 ^/
public final class AbilityHotbarFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(BarStateSnapshotPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
    }
}

*///?}
