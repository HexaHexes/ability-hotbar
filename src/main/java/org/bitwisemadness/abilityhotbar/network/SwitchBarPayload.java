package org.bitwisemadness.abilityhotbar.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.bitwisemadness.abilityhotbar.config.HotbarServerConfig;
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;
import org.bitwisemadness.abilityhotbar.state.BarSwitching;

/**
 * Client-to-server bar-switch request (REQ-HOT-22, ADR-012).
 *
 * <p>Carries the client's <em>intent</em> to make another bar active, named
 * <b>by id</b> - never by index - so a desynced window can never land on the
 * wrong bar. The server validates against its own registry and ceiling
 * through {@link BarSwitching}; an accepted switch persists and echoes the
 * authoritative state.</p>
 *
 * <p>Unlike the other requests, a <b>rejected</b> switch also echoes the
 * current state (sending nothing new - just the state as it stands). The
 * client applies its switch optimistically so the HUD moves without a
 * round trip; this echo is what reconciles that optimism within one round
 * trip when the server disagreed. Switching never activates anything: it
 * only moves the active bar.</p>
 *
 * @param barId the requested bar's id
 */
public record SwitchBarPayload(ResourceLocation barId) {

    /** Writes the wire form: record order, field for field. */
    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceLocation(barId);
    }

    /** Reads what {@link #encode} wrote. */
    public static SwitchBarPayload decode(FriendlyByteBuf buf) {
        return new SwitchBarPayload(buf.readResourceLocation());
    }

    /**
     * Handler (server thread via consumerMainThread).
     */
    public static void handle(SwitchBarPayload payload,
            Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) {
            return; // serverbound receipt with no sender: nothing to resolve
        }
BarState current = BarStateAttachments.data(player);
                BarSwitching.switchTo(current, payload.barId(), HotbarServerConfig.MAX_HOTBAR_COUNT.get())
                        .ifPresentOrElse(
                                next -> BarStateSync.acceptSwitch(player, next),
                                () -> BarStateSync.sendSnapshot(player));
    }
}
