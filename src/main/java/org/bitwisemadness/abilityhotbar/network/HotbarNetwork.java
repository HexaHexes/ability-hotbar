//? if neoforge {
package org.bitwisemadness.abilityhotbar.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;

/**
 * The hotbar's network channel (REQ-HOT-14, ADR-003).
 *
 * <p>Own payloads on the org-idiomatic {@code versioned("1").optional()}
 * registrar: {@code optional()} tolerates channel absence (mod on one side
 * only) but never version skew, so codec changes require a version bump
 * shipped to both sides together - the same contract core uses.</p>
 */
@EventBusSubscriber(modid = AbilityHotbar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class HotbarNetwork {

    private HotbarNetwork() {
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        // v2 assign bar id; v3 modes+presets; v4 cycle_mode; v5 (play-
        // test round) cycle_mode carries the bar id; v6 reorder_slots -
        // every set or codec change ships to both sides together.
        PayloadRegistrar registrar = event.registrar(AbilityHotbar.MOD_ID)
                .versioned("6")
                .optional();

        registrar.playToClient(
                BarStateSnapshotPayload.TYPE,
                BarStateSnapshotPayload.STREAM_CODEC,
                BarStateSnapshotPayload::handle
        );
        registrar.playToServer(
                AssignAbilityPayload.TYPE,
                AssignAbilityPayload.STREAM_CODEC,
                AssignAbilityPayload::handle
        );
        registrar.playToServer(
                SelectSlotPayload.TYPE,
                SelectSlotPayload.STREAM_CODEC,
                SelectSlotPayload::handle
        );
        registrar.playToServer(
                SwitchBarPayload.TYPE,
                SwitchBarPayload.STREAM_CODEC,
                SwitchBarPayload::handle
        );
        registrar.playToServer(
                SavePresetPayload.TYPE,
                SavePresetPayload.STREAM_CODEC,
                SavePresetPayload::handle
        );
        registrar.playToServer(
                RecallPresetPayload.TYPE,
                RecallPresetPayload.STREAM_CODEC,
                RecallPresetPayload::handle
        );
        registrar.playToServer(
                DeletePresetPayload.TYPE,
                DeletePresetPayload.STREAM_CODEC,
                DeletePresetPayload::handle
        );
        registrar.playToServer(
                CycleModePayload.TYPE,
                CycleModePayload.STREAM_CODEC,
                CycleModePayload::handle
        );
        registrar.playToServer(
                ReorderSlotsPayload.TYPE,
                ReorderSlotsPayload.STREAM_CODEC,
                ReorderSlotsPayload::handle
        );
    }
}

//?} elif forge {
/*
package org.bitwisemadness.abilityhotbar.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;

/^*
 * The hotbar's network channel (REQ-HOT-14, ADR-003) - forge's
 * {@link SimpleChannel} shape of the neoforge versioned/optional registrar.
 *
 * <p>Forge has no RegisterPayloadHandlersEvent: the channel is created and
 * its messages registered from the mod constructor, which is also when the
 * handshake starts advertising it. The protocol string keeps the registrar's
 * version history and {@code acceptMissingOr} is {@code optional()}'s exact
 * spelling - a peer without the channel connects (absence tolerated), a peer
 * on another version refuses (skew never tolerated).</p>
 *
 * <p>Payload inventory (current), one message id per type on this channel:</p>
 * <ul>
 *   <li>0 {@link BarStateSnapshotPayload} - clientbound (the authoritative
 *       echo/lifecycle snapshot)</li>
 *   <li>1 {@link AssignAbilityPayload} - serverbound (menu intent)</li>
 *   <li>2 {@link SelectSlotPayload} - serverbound</li>
 *   <li>3 {@link SwitchBarPayload} - serverbound</li>
 *   <li>4 {@link SavePresetPayload} - serverbound</li>
 *   <li>5 {@link RecallPresetPayload} - serverbound</li>
 *   <li>6 {@link DeletePresetPayload} - serverbound</li>
 *   <li>7 {@link CycleModePayload} - serverbound</li>
 *   <li>8 {@link ReorderSlotsPayload} - serverbound (v6 reorder)</li>
 * </ul>
 ^/
public final class HotbarNetwork {

    /^* Wire protocol version; bump only for a breaking payload change. ^/
    private static final String PROTOCOL = "6";

    /^*
     * The channel, created on first use - the mod constructor on both
     * physical sides, never later than the handshake that advertises it.
     ^/
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(AbilityHotbar.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(NetworkRegistry.acceptMissingOr(PROTOCOL::equals))
            .serverAcceptedVersions(NetworkRegistry.acceptMissingOr(PROTOCOL::equals))
            .simpleChannel();

    private HotbarNetwork() {
    }

    /^* Registers every message. Called from the mod constructor. ^/
    public static void register() {
        // v2 assign bar id; v3 modes+presets; v4 cycle_mode; v5 (play-
        // test round) cycle_mode carries the bar id; v6 reorder_slots -
        // every set or codec change ships to both sides together.
        CHANNEL.messageBuilder(BarStateSnapshotPayload.class, 0)
                .encoder(BarStateSnapshotPayload::encode)
                .decoder(BarStateSnapshotPayload::decode)
                // consumerMainThread enqueues onto the receiving side's main
                // thread and marks the packet handled - the neoforge handler's
                // own context.enqueueWork, done by the channel instead.
                .consumerMainThread(BarStateSnapshotPayload::handle)
                .add();
        CHANNEL.messageBuilder(AssignAbilityPayload.class, 1)
                .encoder(AssignAbilityPayload::encode)
                .decoder(AssignAbilityPayload::decode)
                .consumerMainThread(AssignAbilityPayload::handle)
                .add();
        CHANNEL.messageBuilder(SelectSlotPayload.class, 2)
                .encoder(SelectSlotPayload::encode)
                .decoder(SelectSlotPayload::decode)
                .consumerMainThread(SelectSlotPayload::handle)
                .add();
        CHANNEL.messageBuilder(SwitchBarPayload.class, 3)
                .encoder(SwitchBarPayload::encode)
                .decoder(SwitchBarPayload::decode)
                .consumerMainThread(SwitchBarPayload::handle)
                .add();
        CHANNEL.messageBuilder(SavePresetPayload.class, 4)
                .encoder(SavePresetPayload::encode)
                .decoder(SavePresetPayload::decode)
                .consumerMainThread(SavePresetPayload::handle)
                .add();
        CHANNEL.messageBuilder(RecallPresetPayload.class, 5)
                .encoder(RecallPresetPayload::encode)
                .decoder(RecallPresetPayload::decode)
                .consumerMainThread(RecallPresetPayload::handle)
                .add();
        CHANNEL.messageBuilder(DeletePresetPayload.class, 6)
                .encoder(DeletePresetPayload::encode)
                .decoder(DeletePresetPayload::decode)
                .consumerMainThread(DeletePresetPayload::handle)
                .add();
        CHANNEL.messageBuilder(CycleModePayload.class, 7)
                .encoder(CycleModePayload::encode)
                .decoder(CycleModePayload::decode)
                .consumerMainThread(CycleModePayload::handle)
                .add();
        CHANNEL.messageBuilder(ReorderSlotsPayload.class, 8)
                .encoder(ReorderSlotsPayload::encode)
                .decoder(ReorderSlotsPayload::decode)
                .consumerMainThread(ReorderSlotsPayload::handle)
                .add();
    }
}

*/
//?} elif fabric {
/*
package org.bitwisemadness.abilityhotbar.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/^*
 * The hotbar's fabric registrar: the same payload inventory as the spec
 * arms' registrar (1 S2C + 8 C2S), in the shape fabric gives a mod - no
 * channel concept, each payload type carrying its own id, so the
 * spec registrar's {@code versioned("6").optional()} contract maps to
 * both sides registering the same codecs and a peer without the mod
 * simply never sending on them.
 *
 * <p>Called from the fabric entrypoint, which runs on both physical
 * sides: the codecs register before any receiver, the S2C codec before
 * the client entrypoint's receiver, and the C2S receivers bind a
 * JVM-global registry only the logical server consults - on a dedicated
 * server they serve the game, and in singleplayer the integrated server
 * shares this JVM and the same registry. Every receiver hands straight
 * to the payload's static handler: fabric already runs play receivers on
 * the server thread (the spec arms' enqueueWork hop is that loader's
 * equivalent).
 ^/
public final class HotbarNetwork {

    private HotbarNetwork() {
    }

    /^* Registers every codec, then every C2S receiver. Called from the entrypoint. ^/
    public static void register() {
        PayloadTypeRegistry.playS2C().register(
                BarStateSnapshotPayload.TYPE, BarStateSnapshotPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                AssignAbilityPayload.TYPE, AssignAbilityPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                SelectSlotPayload.TYPE, SelectSlotPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                SwitchBarPayload.TYPE, SwitchBarPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                SavePresetPayload.TYPE, SavePresetPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                RecallPresetPayload.TYPE, RecallPresetPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                DeletePresetPayload.TYPE, DeletePresetPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                CycleModePayload.TYPE, CycleModePayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                ReorderSlotsPayload.TYPE, ReorderSlotsPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(AssignAbilityPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(SelectSlotPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(SwitchBarPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(SavePresetPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(RecallPresetPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(DeletePresetPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(CycleModePayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(ReorderSlotsPayload.TYPE,
                (payload, context) -> payload.handle(payload, context));
    }
}

*/
//?}
