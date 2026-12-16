//? if neoforge {
package org.bitwisemadness.abilityhotbar.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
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
public record BarStateSnapshotPayload(BarState state) implements CustomPacketPayload {

    public static final Type<BarStateSnapshotPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AbilityHotbar.MOD_ID, "bar_state_snapshot"));

    public static final StreamCodec<ByteBuf, BarStateSnapshotPayload> STREAM_CODEC =
            BarState.STREAM_CODEC.map(BarStateSnapshotPayload::new, BarStateSnapshotPayload::state);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Client handler: store the snapshot. Only ever invoked on a physical client. */
    public static void handle(BarStateSnapshotPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientBarState.set(payload.state()));
    }
}

//?} elif forge {
/*
package org.bitwisemadness.abilityhotbar.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.bitwisemadness.abilityhotbar.client.ClientBarState;
import org.bitwisemadness.abilityhotbar.state.BarState;

/^*
 * Server-to-client full bar-state snapshot (REQ-HOT-14, ADR-003).
 *
 * <p>Sent on the sync boundaries core signals (login, respawn, dimension
 * change) and echoed after a server-accepted assignment. The client cache is
 * replaced wholesale - the server is the only source of truth.</p>
 *
 * @param state the authoritative bar state
 ^/
public record BarStateSnapshotPayload(BarState state) {

    /^* Writes the wire form: delegates to BarState's codec. ^/
    public void encode(FriendlyByteBuf buf) {
        state.encode(buf);
    }

    /^* Reads what {@link #encode} wrote. ^/
    public static BarStateSnapshotPayload decode(FriendlyByteBuf buf) {
        return new BarStateSnapshotPayload(BarState.decode(buf));
    }

    /^*
     * Handler (client thread via consumerMainThread): store the snapshot.
     ^/
    public static void handle(BarStateSnapshotPayload payload,
            Supplier<NetworkEvent.Context> context) {
        // client handler: consumerMainThread already runs this on the client thread.
        ClientBarState.set(payload.state());
    }
}

*/
//?} elif fabric {
/*
package org.bitwisemadness.abilityhotbar.network;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.bitwisemadness.abilityhotbar.client.ClientBarState;
import org.bitwisemadness.abilityhotbar.state.BarState;

/^*
 * Server-to-client full bar-state snapshot (REQ-HOT-14, ADR-003) - the
 * fabric arm. The same record as the neoforge arm over the shared
 * {@link BarState#STREAM_CODEC}; the fabric receiver hands the payload
 * here, and the hop to the cache runs through the client's executor
 * (the receiver itself is already on the render thread; the executor hop
 * mirrors the neoforge arm's enqueueWork shape). The client cache is
 * replaced wholesale - the server is the only source of truth.
 ^/
public record BarStateSnapshotPayload(BarState state) implements CustomPacketPayload {

    public static final Type<BarStateSnapshotPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("ability_hotbar", "bar_state_snapshot"));

    public static final StreamCodec<ByteBuf, BarStateSnapshotPayload> STREAM_CODEC =
            BarState.STREAM_CODEC.map(BarStateSnapshotPayload::new, BarStateSnapshotPayload::state);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /^* Client handler: store the snapshot. Only ever invoked on a physical client. ^/
    public static void handle(BarStateSnapshotPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> ClientBarState.set(payload.state()));
    }
}

*/
//?}
