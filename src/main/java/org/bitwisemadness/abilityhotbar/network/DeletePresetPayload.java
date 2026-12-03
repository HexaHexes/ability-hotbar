package org.bitwisemadness.abilityhotbar.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;
import org.bitwisemadness.abilityhotbar.state.LoadoutPreset;
import org.bitwisemadness.abilityhotbar.state.LoadoutPresets;

/**
 * Client-to-server preset deletion (hotbar#29): drops the named preset from
 * the attachment; bars, slots and modes are never touched. An unknown name
 * or invalid input changes nothing and echoes the authoritative snapshot
 * (ADR-003: every rejection re-sends the state).
 *
 * @param name the candidate preset name (raw client input)
 */
public record DeletePresetPayload(String name) {

    /** Writes the wire form: record order, field for field. */
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(name);
    }

    /** Reads what {@link #encode} wrote. */
    public static DeletePresetPayload decode(FriendlyByteBuf buf) {
        return new DeletePresetPayload(buf.readUtf());
    }

    /**
     * Handler (server thread via consumerMainThread).
     */
    public static void handle(DeletePresetPayload payload,
            Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) {
            return; // serverbound receipt with no sender: nothing to resolve
        }
BarState current = BarStateAttachments.data(player);
                String name = LoadoutPreset.validName(payload.name());
                BarState next = name == null ? null : LoadoutPresets.delete(current, name);
                if (next != null) {
                    BarStateSync.acceptAssignment(player, next);
                } else {
                    BarStateSync.sendSnapshot(player);
                }
    }
}
