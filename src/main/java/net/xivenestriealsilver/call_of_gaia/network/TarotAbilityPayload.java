package net.xivenestriealsilver.call_of_gaia.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.xivenestriealsilver.call_of_gaia.event.ServerDamageEvents;
import net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.AbstractTarotCardItem;

public record TarotAbilityPayload(int targetEntityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TarotAbilityPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("call_of_gaia", "tarot_ability"));

    public static final StreamCodec<ByteBuf, TarotAbilityPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            TarotAbilityPayload::targetEntityId,
            TarotAbilityPayload::new
    );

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
                case AbstractTarotCardItem.THE_LOVERS -> {
                    handleTheLovers(sender, payload.targetEntityId());
                }
                // Add cases 2 through 21 as you implement each card
            }
        });
    }

    private static void handleTheLovers(ServerPlayer sender, int targetEntityId) {
        if (targetEntityId == -1) return;

        if (sender.level().getEntity(targetEntityId) instanceof ServerPlayer target) {
            if (sender.getUUID().equals(target.getUUID())) return;

            ServerDamageEvents.unlinkPlayer(sender.getUUID());
            ServerDamageEvents.unlinkPlayer(target.getUUID());

            ServerDamageEvents.LINKED_PLAYERS.put(sender.getUUID(), target.getUUID());
            ServerDamageEvents.LINKED_PLAYERS.put(target.getUUID(), sender.getUUID());

            Component senderMsg = Component.literal("♥ Linked souls with " + target.getName().getString())
                    .withStyle(style -> style.withColor(TextColor.fromRgb(0xFF69B4)));
            Component targetMsg = Component.literal("♥ Your soul is linked with " + sender.getName().getString())
                    .withStyle(style -> style.withColor(TextColor.fromRgb(0xFF69B4)));

            sender.sendSystemMessage(senderMsg);
            target.sendSystemMessage(targetMsg);
        }
    }
}
