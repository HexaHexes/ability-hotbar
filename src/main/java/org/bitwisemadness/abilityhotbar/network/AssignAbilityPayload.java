package org.bitwisemadness.abilityhotbar.network;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.bitwisemadness.abilitycore.api.AbilityUnlocks;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.bitwisemadness.abilityhotbar.UnlockRule;
import org.bitwisemadness.abilityhotbar.state.BarAssignments;
import org.bitwisemadness.abilityhotbar.state.BarState;
import org.bitwisemadness.abilityhotbar.state.BarStateAttachments;

/**
 * Client-to-server assignment request (REQ-HOT-14, hotbar#27).
 *
 * <p>Carries the menu's <em>intent</em>: assign, replace or clear a slot of
 * a <b>named</b> bar (ADR-012 id targeting - the screen may manage any
 * assignable bar, not only the active one). The server resolves it through
 * {@link BarAssignments} - a nonexistent or non-assignable bar, an
 * out-of-range slot, a scoped ability on the wrong bar and a malformed id
 * are all dropped fail-closed - then echoes the authoritative state back.</p>
 *
 * <p><b>Every</b> answer is a snapshot: accepted requests echo the mutated
 * state, rejected ones echo the current state (hotbar#27 AC4 - a stale menu
 * converges on server truth instead of keeping a state the server refused).
 * Assignment never activates anything; a blank id clears the slot and
 * destroys nothing else.</p>
 *
 * @param slot        the target slot index
 * @param abilityId   the requested ability id, blank to clear the slot
 * @param barId       the requested target bar
 */
public record AssignAbilityPayload(int slot, String abilityId, ResourceLocation barId) {

    /** Writes the wire form: record order, field for field. */
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(slot());
        buf.writeUtf(abilityId());
        buf.writeResourceLocation(barId());
    }

    /** Reads what {@link #encode} wrote. */
    public static AssignAbilityPayload decode(FriendlyByteBuf buf) {
        return new AssignAbilityPayload(buf.readVarInt(), buf.readUtf(), buf.readResourceLocation());
    }

    /**
     * Handler (server thread via consumerMainThread).
     */
    public static void handle(AssignAbilityPayload payload,
            Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) {
            return; // serverbound receipt with no sender: nothing to resolve
        }
BarState current = BarStateAttachments.data(player);
                ResourceLocation abilityId = ResourceLocation.tryParse(payload.abilityId());
                Optional<BarState> next = abilityId == null
                        || !UnlockRule.provenUnlearned(
                                AbilityUnlocks.isLearned(player, abilityId))
                                ? BarAssignments.assign(current, payload.barId(),
                                        payload.slot(), payload.abilityId())
                                : Optional.empty();
                next.ifPresentOrElse(
                        applied -> BarStateSync.acceptAssignment(player, applied),
                        () -> BarStateSync.sendSnapshot(player));
    }
}
