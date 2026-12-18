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
public record SavePresetPayload(String name) implements CustomPacketPayload {

    public static final Type<SavePresetPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AbilityHotbar.MOD_ID, "save_preset"));

    public static final StreamCodec<ByteBuf, SavePresetPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SavePresetPayload::new, SavePresetPayload::name);

    @Override
    public Type<? extends SavePresetPayload> type() {
        return TYPE;
    }

    /** Server handler: validate the name, snapshot the active bar, echo. */
    public static void handle(SavePresetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                BarState current = player.getData(BarStateAttachments.BAR_STATE);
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
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;
import org.bitwisemadness.abilityhotbar.state.LoadoutPreset;
import org.bitwisemadness.abilityhotbar.state.LoadoutPresets;

/^*
 * Client-to-server preset save (hotbar#29): snapshots the stored active
 * bar's row under a display name. The name is validated server-side first
 * (trim, 1..{@value LoadoutPreset#MAX_NAME_LENGTH} chars); an invalid name
 * or an unstored bar changes nothing and the authoritative snapshot is
 * echoed back (ADR-003: every rejection re-sends the state).
 *
 * @param name the candidate preset name (raw client input)
 ^/
public record SavePresetPayload(String name) {

    /^* Writes the wire form: record order, field for field. ^/
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(name);
    }

    /^* Reads what {@link #encode} wrote. ^/
    public static SavePresetPayload decode(FriendlyByteBuf buf) {
        return new SavePresetPayload(buf.readUtf());
    }

    /^*
     * Handler (server thread via consumerMainThread).
     ^/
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
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;
import org.bitwisemadness.abilityhotbar.state.LoadoutPreset;
import org.bitwisemadness.abilityhotbar.state.LoadoutPresets;

/^*
 * Client-to-server preset save (hotbar#29) - the fabric arm: the same
 * record over the shared {@link LoadoutPresets#save} transition. The name
 * is validated server-side first (trim, 1..{@value LoadoutPreset#MAX_NAME_LENGTH}
 * chars); an invalid name or an unstored bar changes nothing and the
 * authoritative snapshot is echoed back (ADR-003).
 ^/
public record SavePresetPayload(String name) implements CustomPacketPayload {

    public static final Type<SavePresetPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("ability_hotbar", "save_preset"));

    public static final StreamCodec<ByteBuf, SavePresetPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SavePresetPayload::new, SavePresetPayload::name);

    @Override
    public Type<? extends SavePresetPayload> type() {
        return TYPE;
    }

    /^* Server handler: validate the name, snapshot the active bar, echo. ^/
    public static void handle(SavePresetPayload payload, ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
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

*/
//?}
