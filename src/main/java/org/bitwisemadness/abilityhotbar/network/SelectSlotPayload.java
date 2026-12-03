package org.bitwisemadness.abilityhotbar.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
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
public record SelectSlotPayload(int slot) {

    /** Writes the wire form: record order, field for field. */
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(slot);
    }

    /** Reads what {@link #encode} wrote. */
    public static SelectSlotPayload decode(FriendlyByteBuf buf) {
        return new SelectSlotPayload(buf.readVarInt());
    }

    /**
     * Handler (server thread via consumerMainThread).
     */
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
