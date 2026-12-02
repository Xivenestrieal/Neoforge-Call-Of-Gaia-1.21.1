package net.xivenestriealsilver.call_of_gaia.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.AbstractTarotCardItem;
import net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.TheLoversCardItem;
import net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.TheTowerCardItem;

public record TarotAbilityPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TarotAbilityPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("call_of_gaia", "tarot_ability"));

    public static final StreamCodec<ByteBuf, TarotAbilityPayload> STREAM_CODEC =
            StreamCodec.unit(new TarotAbilityPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(final TarotAbilityPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sender)) return;

            int cardId = AbstractTarotCardItem.getEquippedCardId(sender);
            if (cardId == AbstractTarotCardItem.NONE) return;

            switch (cardId) {
                case AbstractTarotCardItem.THE_FOOL -> {
                    // Add The Fool (0) server-side ability here
                }
                case AbstractTarotCardItem.THE_MAGICIAN -> {
                    // Add The Magician (1) server-side ability here
                }
                case AbstractTarotCardItem.THE_HIGH_PRIESTESS -> {
                }
                case AbstractTarotCardItem.THE_EMPRESS -> {
                }
                case AbstractTarotCardItem.THE_EMPEROR -> {
                }
                case AbstractTarotCardItem.THE_HIEROPHANT -> {
                }
                case AbstractTarotCardItem.THE_LOVERS -> {
                    TheLoversCardItem.activateAbility(sender);
                }
                case AbstractTarotCardItem.THE_CHARIOT -> {
                }
                case AbstractTarotCardItem.STRENGTH -> {
                }
                case AbstractTarotCardItem.THE_HERMIT -> {
                }
                case AbstractTarotCardItem.WHEEL_OF_FORTUNE -> {
                }
                case AbstractTarotCardItem.JUSTICE -> {
                }
                case AbstractTarotCardItem.THE_HANGED_MAN -> {
                }
                case AbstractTarotCardItem.DEATH -> {
                }
                case AbstractTarotCardItem.TEMPERANCE -> {
                }
                case AbstractTarotCardItem.THE_DEVIL -> {
                }
                case AbstractTarotCardItem.THE_TOWER -> {
                    TheTowerCardItem.activateAbility(sender);
                }
                case AbstractTarotCardItem.THE_STAR -> {
                }
                case AbstractTarotCardItem.THE_MOON -> {
                }
                case AbstractTarotCardItem.THE_SUN -> {
                }
                case AbstractTarotCardItem.JUDGEMENT -> {
                }
                case AbstractTarotCardItem.THE_WORLD -> {
                }
            }
        });
    }
}
