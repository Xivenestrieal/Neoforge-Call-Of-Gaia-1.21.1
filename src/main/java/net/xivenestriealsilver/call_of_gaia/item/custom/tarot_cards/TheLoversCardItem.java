package net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.xivenestriealsilver.call_of_gaia.event.ServerDamageEvents;
import top.theillusivec4.curios.api.SlotContext;

public class TheLoversCardItem extends AbstractTarotCardItem {

    private static final int COOLDOWN_TICKS = 20 * 900;

    private static final ResourceLocation STRENGTH_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath("call_of_gaia", "tarot_strength_boost");

    public TheLoversCardItem(Properties properties) {
        super(properties, THE_LOVERS);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return !(slotContext.entity() instanceof ServerPlayer player)
                || !player.getCooldowns().isOnCooldown(this);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (!slotContext.entity().level().isClientSide()) {
            if (slotContext.entity() instanceof ServerPlayer player
                    && player.getCooldowns().isOnCooldown(this)) {
                return;
            }

            AttributeModifier modifier = new AttributeModifier(
                    STRENGTH_MODIFIER_ID,
                    0.2,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );

            var attackAttr = slotContext.entity().getAttribute(Attributes.ATTACK_DAMAGE);
            if (attackAttr != null && !attackAttr.hasModifier(STRENGTH_MODIFIER_ID)) {
                attackAttr.addTransientModifier(modifier);
            }

            if (slotContext.entity() instanceof ServerPlayer player) {
                player.connection.send(new ClientboundSetTitlesAnimationPacket(30, 40, 30));
                player.connection.send(new ClientboundSetTitleTextPacket(
                        Component.literal("THE LOVERS")
                                .withStyle(style -> style
                                        .withColor(TextColor.fromRgb(0xFF69B4))
                                        .withBold(true))
                ));
                player.connection.send(new ClientboundSetSubtitleTextPacket(
                        Component.literal("\"im feeling romantical\"")
                                .withStyle(style -> style
                                        .withColor(TextColor.fromRgb(0xFF69B4))
                                        .withItalic(true))
                ));
            }
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (!slotContext.entity().level().isClientSide()) {
            if (slotContext.entity() instanceof ServerPlayer player) {
                player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            }

            var attackAttr = slotContext.entity().getAttribute(Attributes.ATTACK_DAMAGE);
            if (attackAttr != null) {
                attackAttr.removeModifier(STRENGTH_MODIFIER_ID);
            }

            ServerDamageEvents.unlinkPlayer(slotContext.entity().getUUID());

            slotContext.entity().sendSystemMessage(
                    Component.literal("The tarot card's power fades away.")
            );
        }
    }
}
