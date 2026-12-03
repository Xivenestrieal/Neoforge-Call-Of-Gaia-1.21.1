package net.xivenestriealsilver.call_of_gaia.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingData;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingType;
import net.xivenestriealsilver.call_of_gaia.attachment.ModAttachments;
import net.xivenestriealsilver.call_of_gaia.magic.AbstractSpell;
import net.xivenestriealsilver.call_of_gaia.magic.ModSpells;

import java.util.Optional;

public record CastSpellPayload(
        Optional<ResourceLocation> spellId,
        Optional<CastingType> overrideType
) implements CustomPacketPayload {

    public static final Type<CastSpellPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("call_of_gaia", "cast_spell"));

    private static final StreamCodec<ByteBuf, CastingType> CASTING_TYPE_STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(CastingType::valueOf, Enum::name);

    public static final StreamCodec<ByteBuf, CastSpellPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), CastSpellPayload::spellId,
            ByteBufCodecs.optional(CASTING_TYPE_STREAM_CODEC), CastSpellPayload::overrideType,
            CastSpellPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(CastSpellPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;

            CastingData data = player.getData(ModAttachments.CASTING_DATA);
            if (data.activeSpell().isPresent()) return;

            // Case 1: Overtaking Incantation (no spell ID required)
            if (payload.overrideType().isPresent() && payload.overrideType().get() == CastingType.OVERTAKING_INCANTATION) {
                attemptOvertakeSpell(player);
                return;
            }

            // Case 2: Normal Spell Cast (requires a spell ID)
            if (payload.spellId().isEmpty()) return;
            ResourceLocation id = payload.spellId().get();

            AbstractSpell spell = ModSpells.SPELL_REGISTRY.get(id);
            if (spell == null) return;

            // Uses outer-ring override if chosen, otherwise saved default (which falls back to FULL_INCANTATION)
            CastingType typeToUse = payload.overrideType()
                    .orElseGet(() -> data.getDefaultForSpell(id));

            int castTicks = spell.getModifiedCastTime(typeToUse);

            if (castTicks <= 0) {
                spell.castSpell(player.level(), player, null, typeToUse);
            } else {
                player.setData(ModAttachments.CASTING_DATA, new CastingData(
                        typeToUse,
                        data.spellDefaults(),
                        Optional.of(id),
                        castTicks
                ));
            }
        });
    }

    private static void attemptOvertakeSpell(ServerPlayer player) {
        // TODO: Raycast/search for a nearby LivingEntity currently chanting a spell,
        // verify proficiency/mana requirements, cancel their cast, and start yours with OVERTAKING_INCANTATION
    }
}
