//? if !fabric {
package org.bitwisemadness.abilityhotbar.client;

//? if neoforge {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
//?} elif forge {
/*
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
*/
//?}
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.bitwisemadness.abilityhotbar.compat.CoreMasteryCompat;

/**
 * Client-only lifecycle hooks for the bar state cache and the mastery
 * snapshot.
 *
 * <p>Registered for the physical client only, so the server never touches
 * {@link ClientBarState} or the snapshot's client-side copy.</p>
 */
//? if 1.21.1 {
@EventBusSubscriber(modid = AbilityHotbar.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
//?} elif 1.20.1 {
/*
@Mod.EventBusSubscriber(modid = AbilityHotbar.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
*/
//?}
public final class ClientHotbarEvents {

    private ClientHotbarEvents() {
    }

    /**
     * Drop the cached bar and clear the mastery snapshot when leaving a world
     * so neither outlives its session: the next world must never read the old
     * world's levels as proven unlock verdicts (Technomagy PR #13 review).
     */
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientBarState.clear();
        CoreMasteryCompat.reset();
    }
}
//?}

//? if fabric {
/*
package org.bitwisemadness.abilityhotbar.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.bitwisemadness.abilityhotbar.compat.CoreMasteryCompat;

/^*
 * Client-only lifecycle hooks for the bar state cache - the fabric arm.
 * The registration is event-shaped (no GAME-bus subscriber annotation):
 * the client entrypoint calls {@link #register}, which binds
 * {@code ClientPlayConnectionEvents.DISCONNECT}.
 *
 * <p>The mastery half of the spec arms' logout hook rides
 * {@code CoreMasteryCompat.reset()}: core 2t shipped the sync package on
 * fabric, so a world's answered snapshot exists here too and must clear
 * with the bar cache - the next world never reads the old world's levels
 * (Technomagy PR #13 review).</p>
 ^/
public final class ClientHotbarEvents {

    private ClientHotbarEvents() {
    }

    /^* Binds the disconnect hook. Called from the client entrypoint. ^/
    public static void register() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onLoggingOut());
    }

    /^* Drops the cached bar state and the mastery snapshot on leaving. ^/
    static void onLoggingOut() {
        ClientBarState.clear();
        CoreMasteryCompat.reset();
    }
}

*///?}
