//? if 1.21.1 {
package org.bitwisemadness.abilityhotbar.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
//? if !fabric {
import org.bitwisemadness.abilitycore.config.ConfigDiagnostics;
//?}
import org.bitwisemadness.abilityhotbar.config.HotbarServerConfig;
import org.jetbrains.annotations.Nullable;

/**
 * One named loadout preset (hotbar#29): a per-player, named snapshot of
 * <b>one bar's slot assignments</b> - ids, inert ids included, and their
 * per-slot modes (schema v4). Presets live in the same attachment as the bar
 * schema and are pure display/state data: recall writes them back through
 * the server-validated assignment path and never casts or drives mode
 * machinery (REQ-HOT-22's invariant).
 *
 * <p>Preset names are display data: length-limited and non-blank by this
 * record's contract, which the server enforces first at the payload
 * boundary.</p>
 *
 * @param name        display name (1..{@value #MAX_NAME_LENGTH} chars, non-blank)
 * @param barId       the bar this preset was saved from (recall targets it)
 * @param assignments the saved slot assignments, in slot order
 */
public record LoadoutPreset(String name, ResourceLocation barId,
        SlotAssignment[] assignments) {

    /** Server-side name ceiling as shipped (hotbar.maxPresetNameLength's default). */
    public static final int MAX_NAME_LENGTH = 32;

    /**
     * The live ceiling ({@code hotbar.maxPresetNameLength}), read through
     * core's diagnostics helper so a headless fixture (spec unloaded)
     * runs on the shipped default instead of throwing. SERVER-owned and
     * synced: clients read the same value the server enforces.
     */
    public static int maxNameLength() {
        //? if fabric {
        /*
        return HotbarServerConfig.maxPresetNameLength();
        */
        //?} else {
        return ConfigDiagnostics.readOrDefault("hotbar.maxPresetNameLength",
                () -> HotbarServerConfig.MAX_PRESET_NAME_LENGTH.get(), MAX_NAME_LENGTH);
        //?}
    }

    public LoadoutPreset {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("preset name must not be blank");
        }
        int maxLength = maxNameLength();
        if (name.length() > maxLength) {
            throw new IllegalArgumentException(
                    "preset name must be <= " + maxLength + " chars, got " + name.length());
        }
        if (barId == null) {
            throw new IllegalArgumentException("barId must not be null");
        }
        if (assignments == null) {
            throw new IllegalArgumentException("assignments must not be null");
        }
        assignments = assignments.clone();
    }

    /** JSON codec (attachment-adjacent test forms); NBT has its own layout. */
    public static final Codec<LoadoutPreset> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.STRING.fieldOf("name").forGetter(LoadoutPreset::name),
                    ResourceLocation.CODEC.fieldOf("bar_id").forGetter(LoadoutPreset::barId),
                    SlotAssignment.CODEC.listOf().fieldOf("assignments")
                            .forGetter(p -> Arrays.asList(p.assignments()))
            ).apply(instance, (name, barId, assignments) ->
                    new LoadoutPreset(name, barId, assignments.toArray(new SlotAssignment[0]))));

    /** Network codec for the snapshot's preset list (ADR-003, display data). */
    public static final StreamCodec<ByteBuf, LoadoutPreset> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, LoadoutPreset::name,
            ResourceLocation.STREAM_CODEC, LoadoutPreset::barId,
            SlotAssignment.STREAM_CODEC.apply(ByteBufCodecs.list()),
            p -> Arrays.asList(p.assignments()),
            LoadoutPreset::fromParts
    );

    private static LoadoutPreset fromParts(String name, ResourceLocation barId,
            java.util.List<SlotAssignment> assignments) {
        return new LoadoutPreset(name, barId, assignments.toArray(new SlotAssignment[0]));
    }

    /** Defensive copy on access - the array is mutable, the record must not hand it out. */
    @Override
    public SlotAssignment[] assignments() {
        return assignments.clone();
    }

    /**
     * Server-side name validation (the payload boundary): trimmed length
     * within the live {@code hotbar.maxPresetNameLength} and non-blank
     * after trimming.
     *
     * @param raw the candidate name (nullable)
     * @return the trimmed name, or null when the candidate is not acceptable
     */
    @Nullable
    public static String validName(@Nullable String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > maxNameLength()) {
            return null;
        }
        return trimmed;
    }
}

//?} elif 1.20.1 {
/*
package org.bitwisemadness.abilityhotbar.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.bitwisemadness.abilitycore.config.ConfigDiagnostics;
import org.bitwisemadness.abilityhotbar.config.HotbarServerConfig;
import org.jetbrains.annotations.Nullable;

/^*
 * One named loadout preset (hotbar#29): a per-player, named snapshot of
 * <b>one bar's slot assignments</b> - ids, inert ids included, and their
 * per-slot modes (schema v4). Presets live in the same attachment as the bar
 * schema and are pure display/state data: recall writes them back through
 * the server-validated assignment path and never casts or drives mode
 * machinery (REQ-HOT-22's invariant).
 *
 * <p>Preset names are display data: length-limited and non-blank by this
 * record's contract, which the server enforces first at the payload
 * boundary.</p>
 *
 * @param name        display name (1..{@value #MAX_NAME_LENGTH} chars, non-blank)
 * @param barId       the bar this preset was saved from (recall targets it)
 * @param assignments the saved slot assignments, in slot order
 ^/
public record LoadoutPreset(String name, ResourceLocation barId,
        SlotAssignment[] assignments) {

    /^* Server-side name ceiling as shipped (hotbar.maxPresetNameLength's default). ^/
    public static final int MAX_NAME_LENGTH = 32;

    /^*
     * The live ceiling ({@code hotbar.maxPresetNameLength}), read through
     * core's diagnostics helper so a headless fixture (spec unloaded)
     * runs on the shipped default instead of throwing. SERVER-owned and
     * synced: clients read the same value the server enforces.
     ^/
    public static int maxNameLength() {
        return ConfigDiagnostics.readOrDefault("hotbar.maxPresetNameLength",
                () -> HotbarServerConfig.MAX_PRESET_NAME_LENGTH.get(), MAX_NAME_LENGTH);
    }

    public LoadoutPreset {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("preset name must not be blank");
        }
        int maxLength = maxNameLength();
        if (name.length() > maxLength) {
            throw new IllegalArgumentException(
                    "preset name must be <= " + maxLength + " chars, got " + name.length());
        }
        if (barId == null) {
            throw new IllegalArgumentException("barId must not be null");
        }
        if (assignments == null) {
            throw new IllegalArgumentException("assignments must not be null");
        }
        assignments = assignments.clone();
    }

    /^* JSON codec (attachment-adjacent test forms); NBT has its own layout. ^/
    public static final Codec<LoadoutPreset> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.STRING.fieldOf("name").forGetter(LoadoutPreset::name),
                    ResourceLocation.CODEC.fieldOf("bar_id").forGetter(LoadoutPreset::barId),
                    SlotAssignment.CODEC.listOf().fieldOf("assignments")
                            .forGetter(p -> Arrays.asList(p.assignments()))
            ).apply(instance, (name, barId, assignments) ->
                    new LoadoutPreset(name, barId, assignments.toArray(new SlotAssignment[0]))));

    /^* Network codec for the snapshot's preset list (ADR-003, display data). ^/
    /^* Writes the preset: name, bar id, slot row (varint count). ^/
    public static void encode(FriendlyByteBuf buf, LoadoutPreset preset) {
        buf.writeUtf(preset.name());
        buf.writeResourceLocation(preset.barId());
        SlotAssignment[] row = preset.assignments();
        buf.writeVarInt(row.length);
        for (SlotAssignment assignment : row) {
            SlotAssignment.encode(buf, assignment);
        }
    }

    /^* Reads what {@link #encode} wrote. ^/
    public static LoadoutPreset decode(FriendlyByteBuf buf) {
        String name = buf.readUtf();
        ResourceLocation barId = buf.readResourceLocation();
        int count = buf.readVarInt();
        SlotAssignment[] row = new SlotAssignment[count];
        for (int i = 0; i < count; i++) {
            row[i] = SlotAssignment.decode(buf);
        }
        return LoadoutPreset.fromParts(name, barId, Arrays.asList(row));
    }

    private static LoadoutPreset fromParts(String name, ResourceLocation barId,
            java.util.List<SlotAssignment> assignments) {
        return new LoadoutPreset(name, barId, assignments.toArray(new SlotAssignment[0]));
    }

    /^* Defensive copy on access - the array is mutable, the record must not hand it out. ^/
    @Override
    public SlotAssignment[] assignments() {
        return assignments.clone();
    }

    /^*
     * Server-side name validation (the payload boundary): trimmed length
     * within the live {@code hotbar.maxPresetNameLength} and non-blank
     * after trimming.
     *
     * @param raw the candidate name (nullable)
     * @return the trimmed name, or null when the candidate is not acceptable
     ^/
    @Nullable
    public static String validName(@Nullable String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > maxNameLength()) {
            return null;
        }
        return trimmed;
    }
}

*/
//?}