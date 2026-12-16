//? if neoforge {
package org.bitwisemadness.abilityhotbar.state;

import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.bitwisemadness.abilityhotbar.config.HotbarServerConfig;
import org.bitwisemadness.abilityhotbar.registry.HotbarRegistry;

/**
 * Registers the bar state attachment type on the NeoForge attachment registry
 * (REQ-HOT-14, ADR-004).
 */
public final class BarStateAttachments {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AbilityHotbar.MOD_ID);

    /**
     * The bar state attachment: per-player, persisted, copied on death.
     * Serialized via the versioned {@link BarStateSerializer}.
     *
     * <p>The state is sized to the <b>server</b> ceilings - slots per bar and
     * the bar count (ADR-011 allocates {@code hotbar.maxBars} bars) - never the
     * client preferences: the attachment is authoritative server-side data and
     * the CLIENT config is not loaded on a dedicated server. The client renders
     * the active bar's first {@code effectiveSlotsPerBar()} entries. A saved
     * state may hold a different bar count (migration lands older data at one
     * bar); the serializer never truncates what was stored.</p>
     *
     * <p>Fresh states are reconciled with the live registry so registered
     * assignable bars exist from the first save (ADR-012); loads reconcile the
     * same way inside {@link BarStateSerializer#read}.</p>
     */
    public static final Supplier<AttachmentType<BarState>> BAR_STATE =
            ATTACHMENT_TYPES.register("bar_state", () -> AttachmentType.builder(
                            () -> BarState.empty(HotbarServerConfig.MAX_HOTBAR_SLOTS.get(),
                                    HotbarServerConfig.MAX_HOTBAR_COUNT.get())
                                    .reconciledWith(HotbarRegistry.all()))
                    .serialize(new BarStateSerializer())
                    .copyOnDeath()
                    .build());

    /** Call from the mod constructor to register on the mod bus. */
    public static void register(IEventBus modBus) {
        ATTACHMENT_TYPES.register(modBus);
    }
}

//?} elif forge {
/*
package org.bitwisemadness.abilityhotbar.state;

import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.bitwisemadness.abilityhotbar.AbilityHotbar;
import org.jetbrains.annotations.Nullable;

/^*
 * The bar state capability (REQ-HOT-14, ADR-004) - the forge-1.20.1 carrier
 * for what the neoforge line stores as a player attachment.
 *
 * <p>The capability is attached to every player and serialized with the
 * entity's ForgeCaps NBT through the same schema-versioned
 * {@link BarStateSerializer} (untouched). Copy-on-death mirrors neoforge's
 * copy-on-clone semantics - the store is flagged copyOnDeath there, so every
 * clone copies it here.</p>
 *
 * <p>The capability's value is an {@link AtomicReference} holding the live
 * {@link BarState}: the state is immutable and the sync paths replace it
 * wholesale ({@code setData} on the neoforge line), so the reference's
 * contents swap in place and the {@link LazyOptional} handed out earlier can
 * never go stale. Fresh states are reconciled with the live registry so
 * registered assignable bars exist from the first save (ADR-012).</p>
 ^/
public final class BarStateAttachments {

    /^* The capability token (the 1.20.1 carrier of the per-player store). ^/
    public static final Capability<AtomicReference<BarState>> BAR_STATE =
            CapabilityManager.get(new CapabilityToken<>() { });

    private static final ResourceLocation CAPABILITY_KEY =
            new ResourceLocation(AbilityHotbar.MOD_ID, "bar_state");

    /^* Call from the mod constructor to register the capability and events. ^/
    public static void register(IEventBus modBus) {
        modBus.addListener(BarStateAttachments::onRegisterCapabilities);
        // AttachCapabilitiesEvent is a GenericEvent: the bus refuses addListener
        // for it (Cannot register a generic event listener), so the entity
        // class names the type argument here.
        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class,
                BarStateAttachments::onAttachCapabilities);
        MinecraftForge.EVENT_BUS.addListener(BarStateAttachments::onPlayerClone);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(AtomicReference.class);
    }

    private static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            BarStateProvider provider = new BarStateProvider();
            event.addCapability(CAPABILITY_KEY, provider);
            event.addListener(provider::invalidate);
        }
    }

    /^* The player's store (creates the attachment on first read). ^/
    public static BarState data(Player player) {
        return player.getCapability(BAR_STATE)
                .map(AtomicReference::get)
                .orElseGet(BarStateSerializer::fresh);
    }

    /^* Replaces the player's store wholesale (the sync paths' write). ^/
    public static void set(Player player, BarState state) {
        player.getCapability(BAR_STATE).ifPresent(ref -> ref.set(state));
    }

    /^*
     * The copy-on-clone body: the original store's state refills the new
     * player's store (the respawned store is either fresh or already carries
     * the same entries, so the overwrite is idempotent either way).
     ^/
    private static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().getCapability(BAR_STATE).ifPresent(original ->
                event.getEntity().getCapability(BAR_STATE).ifPresent(copy ->
                        copy.set(original.get())));
    }

    /^*
     * The capability provider: an eagerly-created reference that is never
     * replaced - deserialize refills it in place, so the LazyOptional handed
     * out earlier can never go stale.
     ^/
    private static final class BarStateProvider
            implements ICapabilitySerializable<CompoundTag> {

        private final AtomicReference<BarState> store =
                new AtomicReference<>(BarStateSerializer.fresh());
        private final LazyOptional<AtomicReference<BarState>> optional =
                LazyOptional.of(() -> store);

        private void invalidate() {
            optional.invalidate();
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
            return BAR_STATE.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return BarStateSerializer.write(store.get());
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            store.set(BarStateSerializer.read(nbt));
        }
    }

    private BarStateAttachments() {
    }
}

*/
//?} elif fabric {
/*
package org.bitwisemadness.abilityhotbar.state;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.bitwisemadness.abilityhotbar.config.HotbarServerConfig;
import org.bitwisemadness.abilityhotbar.registry.HotbarRegistry;

/^*
 * The fabric twin of the bar-state attachment: the same
 * {@link #data(ServerPlayer)} read and {@link #set(ServerPlayer, BarState)}
 * write, persisted in one world-level {@link SavedData} store keyed by
 * player UUID - world-level is what buys the attachment's
 * {@code copyOnDeath} for free (the store never dies with the player).
 * Serialized through {@link BarState#CODEC} over NBT - the same schema the
 * neoforge serializer writes, so a pack moving between loaders keeps its
 * bars. Loads reconcile with the live registry exactly like the neoforge
 * serializer's read; fresh entries are sized to the server ceilings.
 ^/
public final class BarStateAttachments {

    private BarStateAttachments() {
    }

    /^* Called from the fabric entrypoint at init: nothing to wire - the store is lazy. ^/
    public static void register() {
    }

    /^* The player's store (creates their entry on first read). ^/
    public static BarState data(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return BarState.empty(HotbarServerConfig.maxSlots(),
                    HotbarServerConfig.maxHotbarCount())
                    .reconciledWith(HotbarRegistry.all());
        }
        return Store.get(server).data(player.getUUID());
    }

    /^* Persists the accepted state (the assignment write path). ^/
    public static void set(ServerPlayer player, BarState state) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Store.get(server).set(player.getUUID(), state);
    }

    /^* The world-level store (one save file under {@code data/}). ^/
    public static final class Store extends SavedData {
        private static final String FILE_ID = "ability_hotbar_bar_state";

        private final Map<String, BarState> byPlayer = new HashMap<>();

        public Store() {
        }

        public static Store get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(
                    new SavedData.Factory<>(Store::new, Store::load,
                            DataFixTypes.SAVED_DATA_MAP_DATA),
                    FILE_ID);
        }

        public static Store load(CompoundTag root, HolderLookup.Provider provider) {
            Store store = new Store();
            ListTag players = root.getList("players", Tag.TAG_COMPOUND);
            for (int i = 0; i < players.size(); i++) {
                CompoundTag entry = players.getCompound(i);
                BarState.CODEC.parse(NbtOps.INSTANCE, entry.get("state"))
                        .resultOrPartial(error -> System.err.println(
                                "[ability_hotbar] bar state for " + entry.getString("uuid")
                                        + " is invalid - ignored: " + error))
                        .ifPresent(state -> store.byPlayer.put(entry.getString("uuid"),
                                state.reconciledWith(HotbarRegistry.all())));
            }
            return store;
        }

        @Override
        public CompoundTag save(CompoundTag root, HolderLookup.Provider provider) {
            ListTag players = new ListTag();
            for (Map.Entry<String, BarState> entry : byPlayer.entrySet()) {
                CompoundTag playerTag = new CompoundTag();
                playerTag.putString("uuid", entry.getKey());
                playerTag.put("state", (CompoundTag) BarState.CODEC.encodeStart(
                        NbtOps.INSTANCE, entry.getValue()).getOrThrow());
                players.add(playerTag);
            }
            root.put("players", players);
            return root;
        }

        public BarState data(UUID player) {
            setDirty();
            return byPlayer.computeIfAbsent(player.toString(),
                    k -> BarState.empty(HotbarServerConfig.maxSlots(),
                            HotbarServerConfig.maxHotbarCount())
                            .reconciledWith(HotbarRegistry.all()));
        }

        public void set(UUID player, BarState state) {
            byPlayer.put(player.toString(), state);
            setDirty();
        }
    }
}
*/
//?}
