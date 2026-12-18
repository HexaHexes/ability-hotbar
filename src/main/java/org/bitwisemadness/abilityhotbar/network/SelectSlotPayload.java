//? if neoforge {
package org.bitwisemadness.abilityhotbar.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.bitwisemadness.abilityhotbar.state.BarSelection;
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;

/**
 * Client-to-server selection request (REQ-HOT-09/10).
 *
 * <p>Carries the client's <em>intent</em> to select a slot (Ctrl+wheel). The
 * server resolves it through {@link BarSelection} - an out-of-range slot is
 * dropped fail-closed - and always echoes the authoritative state back
 * (ADR-003: every rejection re-sends the snapshot). Selecting never fires an
 * ability; it only moves the selected-slot cursor.</p>
 *
 * @param slot the requested slot index
 */
public record SelectSlotPayload(int slot) implements CustomPacketPayload {

    public static final Type<SelectSlotPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AbilityHotbar.MOD_ID, "select_slot"));

    public static final StreamCodec<ByteBuf, SelectSlotPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(SelectSlotPayload::new, SelectSlotPayload::slot);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Server handler: resolve, mutate, echo. An out-of-range request is dropped. */
    public static void handle(SelectSlotPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                BarState current = player.getData(BarStateAttachments.BAR_STATE);
                BarSelection.select(current, payload.slot())
                        .ifPresentOrElse(next -> BarStateSync.acceptSelection(player, next),
                                () -> BarStateSync.sendSnapshot(player));
            }
        });
    }
}

//?} elif forge {
/*
package org.bitwisemadness.abilityhotbar.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.bitwisemadness.abilityhotbar.state.BarSelection;
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;

/^*
 * Client-to-server selection request (REQ-HOT-09/10).
 *
 * <p>Carries the client's <em>intent</em> to select a slot (Ctrl+wheel). The
 * server resolves it through {@link BarSelection} - an out-of-range slot is
 * dropped fail-closed - and always echoes the authoritative state back
 * (ADR-003: every rejection re-sends the snapshot). Selecting never fires an
 * ability; it only moves the selected-slot cursor.</p>
 *
 * @param slot the requested slot index
 ^/
public record SelectSlotPayload(int slot) {

    /^* Writes the wire form: record order, field for field. ^/
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(slot);
    }

    /^* Reads what {@link #encode} wrote. ^/
    public static SelectSlotPayload decode(FriendlyByteBuf buf) {
        return new SelectSlotPayload(buf.readVarInt());
    }

    /^*
     * Handler (server thread via consumerMainThread).
     ^/
    public static void handle(SelectSlotPayload payload,
            Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) {
            return; // serverbound receipt with no sender: nothing to resolve
        }
BarState current = BarStateAttachments.data(player);
                BarSelection.select(current, payload.slot())
                        .ifPresentOrElse(next -> BarStateSync.acceptSelection(player, next),
                                () -> BarStateSync.sendSnapshot(player));
    }
}

*/
//?} elif fabric {
/*
package org.bitwisemadness.abilityhotbar.network;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.bitwisemadness.abilityhotbar.state.BarSelection;
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;

/^*
 * Client-to-server selection request (REQ-HOT-09/10) - the fabric arm:
 * the same record over the shared {@link BarSelection} rules. The
 * receiver hands the payload here on the server thread (fabric runs play
 * receivers there - the spec arms' enqueueWork hop is that loader's
 * equivalent), the state reads the fabric SavedData carrier, and every
 * answer echoes through {@link BarStateSync} (ADR-003).
 ^/
public record SelectSlotPayload(int slot) implements CustomPacketPayload {

    public static final Type<SelectSlotPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("ability_hotbar", "select_slot"));

    public static final StreamCodec<ByteBuf, SelectSlotPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(SelectSlotPayload::new, SelectSlotPayload::slot);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /^* Server handler: resolve, mutate, echo. An out-of-range request is dropped. ^/
    public static void handle(SelectSlotPayload payload, ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        BarState current = BarStateAttachments.data(player);
        BarSelection.select(current, payload.slot())
                .ifPresentOrElse(next -> BarStateSync.acceptSelection(player, next),
                        () -> BarStateSync.sendSnapshot(player));
    }
}

*/
//?}
