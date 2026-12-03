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
 * Client-to-server preset save (hotbar#29): snapshots the stored active
 * bar's row under a display name. The name is validated server-side first
 * (trim, 1..{@value LoadoutPreset#MAX_NAME_LENGTH} chars); an invalid name
 * or an unstored bar changes nothing and the authoritative snapshot is
 * echoed back (ADR-003: every rejection re-sends the state).
 *
 * @param name the candidate preset name (raw client input)
 */
public record SavePresetPayload(String name) {

    /** Writes the wire form: record order, field for field. */
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(name);
    }

    /** Reads what {@link #encode} wrote. */
    public static SavePresetPayload decode(FriendlyByteBuf buf) {
        return new SavePresetPayload(buf.readUtf());
    }

    /**
     * Handler (server thread via consumerMainThread).
     */
    public static void handle(SavePresetPayload payload,
            Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) {
            return; // serverbound receipt with no sender: nothing to resolve
        }
BarState current = BarStateAttachments.data(player);
                String name = LoadoutPreset.validName(payload.name());
                if (name == null) {
                    BarStateSync.sendSnapshot(player);
                    return;
                }
                BarState next = LoadoutPresets.save(current, current.activeBarId(), name);
                if (next != null) {
                    BarStateSync.acceptAssignment(player, next);
                } else {
                    BarStateSync.sendSnapshot(player);
                }
    }
}
