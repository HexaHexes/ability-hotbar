//? if fabric {
/*package org.bitwisemadness.abilityhotbar.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import org.bitwisemadness.abilityhotbar.client.ClientHotbarEvents;
import org.bitwisemadness.abilityhotbar.client.HotbarInputHandler;
import org.bitwisemadness.abilityhotbar.client.HotbarKeybinds;
import org.bitwisemadness.abilityhotbar.network.BarStateSnapshotPayload;

/^*
 * The fabric client entrypoint. Phase 2h-2b wired the snapshot receiver
 * (the client's bar cache tracks the server's authoritative state); phase
 * 2h-3c wires the input surface: the keybinds (KeyBindingHelper), the tick
 * loop (END_CLIENT_TICK) and the client lifecycle (the disconnect clear).
 * The HUD needs no registration here - its draw rides the ordering mixin
 * ({@code GuiAbilityBarLayerMixin}, the vanilla hotbar layer's slot, 2h-3d).
 * Phase 2h-3f adds the mastery snapshot subscription (the menu pane's
 * data path) behind the optional-core guard: core 2t ships the sync
 * package, and the answered event's listener lives in CoreMasteryCompat.
 ^/
public final class AbilityHotbarFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(BarStateSnapshotPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        // The mastery exchange (REQ-CORE-12, 2h-3f): core's client receiver
        // fires the answered event; the subscription stores the snapshot.
        // Guarded like the spec arms' isLoaded block (lazy core resolution).
        if (FabricLoader.getInstance().isModLoaded("ability_core")) {
            org.bitwisemadness.abilityhotbar.compat.CoreMasteryCompat.register();
        }
        HotbarKeybinds.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> HotbarInputHandler.onClientTick());
        ClientHotbarEvents.register();
    }
}

*///?}
