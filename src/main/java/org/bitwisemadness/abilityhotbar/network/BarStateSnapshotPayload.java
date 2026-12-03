package org.bitwisemadness.abilityhotbar.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.bitwisemadness.abilityhotbar.client.ClientBarState;
import org.bitwisemadness.abilityhotbar.state.BarState;

/**
 * Server-to-client full bar-state snapshot (REQ-HOT-14, ADR-003).
 *
 * <p>Sent on the sync boundaries core signals (login, respawn, dimension
 * change) and echoed after a server-accepted assignment. The client cache is
 * replaced wholesale - the server is the only source of truth.</p>
 *
 * @param state the authoritative bar state
 */
public record BarStateSnapshotPayload(BarState state) {

    /** Writes the wire form: delegates to BarState's codec. */
    public void encode(FriendlyByteBuf buf) {
        state.encode(buf);
    }

    /** Reads what {@link #encode} wrote. */
    public static BarStateSnapshotPayload decode(FriendlyByteBuf buf) {
        return new BarStateSnapshotPayload(BarState.decode(buf));
    }

    /**
     * Handler (client thread via consumerMainThread): store the snapshot.
     */
    public static void handle(BarStateSnapshotPayload payload,
            Supplier<NetworkEvent.Context> context) {
        // client handler: consumerMainThread already runs this on the client thread.
        ClientBarState.set(payload.state());
    }
}
