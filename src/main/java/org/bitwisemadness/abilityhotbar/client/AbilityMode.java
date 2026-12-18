//? if !fabric {
package org.bitwisemadness.abilityhotbar.client;

import java.util.Optional;
import net.minecraft.client.Minecraft;
//? if neoforge {
import net.neoforged.neoforge.network.PacketDistributor;
//?}
import org.bitwisemadness.abilityhotbar.network.CycleModePayload;
//? if 1.20.1 {
/*
import org.bitwisemadness.abilityhotbar.network.HotbarNetwork;
*/
//?}
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.jetbrains.annotations.Nullable;

/**
 * Seam for toggling ability mode from the Right Ctrl keybind (REQ-HOT-16),
 * implemented by tensura-iss-integration#51: one press sends ONE cycle
 * request for the selected slot - the server resolves the ability from its
 * own state, routes through core's mode-change contract (tensura's handler
 * runs ARR's native body), and echoes the resulting stored mode back. The
 * client never computes or authoritative-stores a mode value.
 *
 * <p>The key's default is deliberately <b>unbound</b>: Tensura's native
 * next-mode key IS Right Ctrl (bytecode-pinned: `NEXT_ABILITY_MODE` =
 * GLFW 342), so binding ours to the same key would advance twice per
 * press (both KeyMappings consume one click). Native keeps Right Ctrl;
 * this keybind is for players who rebind it to their own key.</p>
 */
public final class AbilityMode {

    private AbilityMode() {
    }

    /**
     * The cycle request for the current state - the testable half (the
     * {@code digitSelection} shape): empty when there is no state, no
     * active bar, no assignment in the selected slot, or no registered
     * mode-change adapter for that ability (iss/curios ids are not
     * cycleable - the client's same-construction knowledge avoids a
     * pointless round trip). The keybind acts on the <b>active</b> bar's
     * cursor, so it names that bar explicitly (the menu's pill names the
     * bar its tab shows - both build through
     * {@link CycleModePayload#request}).
     *
     * @param state the client's synced bar state (nullable)
     * @return the bar-scoped request, or empty for a no-op press
     */
    static Optional<CycleModePayload> requestFor(@Nullable BarState state) {
        if (state == null || state.activeBarId() == null) {
            return Optional.empty();
        }
        return CycleModePayload.request(state, state.activeBarId(), state.selectedSlot());
    }

    /** Toggles ability mode: one press, one server-validated cycle (REQ-HOT-16). */
    public static void toggle() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        //? if 1.21.1 {
        requestFor(ClientBarState.get()).ifPresent(PacketDistributor::sendToServer);
        //?} elif 1.20.1 {
        /*
        requestFor(ClientBarState.get()).ifPresent(p -> HotbarNetwork.CHANNEL.sendToServer(p));
        */
        //?}
    }
}
//?}

//? if fabric {
/*
package org.bitwisemadness.abilityhotbar.client;

import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.bitwisemadness.abilityhotbar.network.CycleModePayload;
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.jetbrains.annotations.Nullable;

/^*
 * Seam for toggling ability mode from the Right Ctrl keybind (REQ-HOT-16)
 * - the fabric arm: the same one-press-one-request contract, sent through
 * {@code ClientPlayNetworking.send} (the spec arms' PacketDistributor hop).
 * The client never computes or authoritative-stores a mode value; the
 * server resolves the ability from its own state and routes through core's
 * mode-change contract (live on core's fabric api since its 2d).
 *
 * <p>The key's default stays <b>unbound</b> on fabric for the same reason
 * as the spec arms: Tensura's native next-mode key IS Right Ctrl, so a
 * default binding would advance twice per press. The keybind is for
 * players who rebind it to their own key.</p>
 ^/
public final class AbilityMode {

    private AbilityMode() {
    }

    /^*
     * The cycle request for the current state - the testable half (the
     * {@code digitSelection} shape): empty when there is no state, no
     * active bar, no assignment in the selected slot, or no registered
     * mode-change adapter for that ability. The keybind acts on the
     * <b>active</b> bar's cursor, so it names that bar explicitly (both
     * arms build through {@link CycleModePayload#request}).
     *
     * @param state the client's synced bar state (nullable)
     * @return the bar-scoped request, or empty for a no-op press
     ^/
    static Optional<CycleModePayload> requestFor(@Nullable BarState state) {
        if (state == null || state.activeBarId() == null) {
            return Optional.empty();
        }
        return CycleModePayload.request(state, state.activeBarId(), state.selectedSlot());
    }

    /^* Toggles ability mode: one press, one server-validated cycle (REQ-HOT-16). ^/
    public static void toggle() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        requestFor(ClientBarState.get()).ifPresent(ClientPlayNetworking::send);
    }
}

*///?}
