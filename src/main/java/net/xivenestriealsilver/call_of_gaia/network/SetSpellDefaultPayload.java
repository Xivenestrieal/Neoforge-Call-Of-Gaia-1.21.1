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

public record SetSpellDefaultPayload(
        ResourceLocation spellId,
        CastingType defaultType
) implements CustomPacketPayload {

    public static final Type<SetSpellDefaultPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("call_of_gaia", "set_spell_default"));

    private static final StreamCodec<ByteBuf, CastingType> CASTING_TYPE_STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(CastingType::valueOf, Enum::name);

    public static final StreamCodec<ByteBuf, SetSpellDefaultPayload> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, SetSpellDefaultPayload::spellId,
            CASTING_TYPE_STREAM_CODEC, SetSpellDefaultPayload::defaultType,
            SetSpellDefaultPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(SetSpellDefaultPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            CastingData data = player.getData(ModAttachments.CASTING_DATA);
            player.setData(ModAttachments.CASTING_DATA, data.withSpellDefault(payload.spellId(), payload.defaultType()));
        });
    }
}
