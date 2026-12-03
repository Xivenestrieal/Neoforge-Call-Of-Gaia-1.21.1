package net.xivenestriealsilver.call_of_gaia.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record CastingData(
        CastingType currentCastingType,
        Map<ResourceLocation, CastingType> spellDefaults,
        Optional<ResourceLocation> activeSpell,
        int castingTimeRemaining
) {
    private static final Codec<CastingType> CASTING_TYPE_CODEC =
            Codec.STRING.xmap(CastingType::valueOf, Enum::name);

    private static final StreamCodec<ByteBuf, CastingType> CASTING_TYPE_STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(CastingType::valueOf, Enum::name);

    public static final CastingData DEFAULT = new CastingData(
            CastingType.FULL_INCANTATION,
            Map.of(),
            Optional.empty(),
            0
    );

    public static final Codec<CastingData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CASTING_TYPE_CODEC.fieldOf("current_casting_type").forGetter(CastingData::currentCastingType),
            Codec.unboundedMap(ResourceLocation.CODEC, CASTING_TYPE_CODEC)
                    .optionalFieldOf("spell_defaults", Map.of())
                    .forGetter(CastingData::spellDefaults),
            ResourceLocation.CODEC.optionalFieldOf("active_spell").forGetter(CastingData::activeSpell),
            Codec.INT.fieldOf("casting_time_remaining").forGetter(CastingData::castingTimeRemaining)
    ).apply(instance, CastingData::new));

    public static final StreamCodec<ByteBuf, CastingData> STREAM_CODEC = StreamCodec.composite(
            CASTING_TYPE_STREAM_CODEC, CastingData::currentCastingType,
            ByteBufCodecs.map(HashMap::new, ResourceLocation.STREAM_CODEC, CASTING_TYPE_STREAM_CODEC), CastingData::spellDefaults,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), CastingData::activeSpell,
            ByteBufCodecs.VAR_INT, CastingData::castingTimeRemaining,
            CastingData::new
    );

    // Gets the player's chosen default for a spell, falling back to FULL_INCANTATION
    public CastingType getDefaultForSpell(ResourceLocation spellId) {
        return spellDefaults.getOrDefault(spellId, CastingType.FULL_INCANTATION);
    }

    // Returns a new CastingData with an updated spell preference
    public CastingData withSpellDefault(ResourceLocation spellId, CastingType preferredType) {
        Map<ResourceLocation, CastingType> updated = new HashMap<>(this.spellDefaults);
        updated.put(spellId, preferredType);
        return new CastingData(currentCastingType, Map.copyOf(updated), activeSpell, castingTimeRemaining);
    }
}
