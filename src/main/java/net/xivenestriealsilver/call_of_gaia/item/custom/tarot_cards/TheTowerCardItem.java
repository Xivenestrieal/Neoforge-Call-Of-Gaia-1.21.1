package net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.xivenestriealsilver.call_of_gaia.CallOfGaia;
import net.xivenestriealsilver.call_of_gaia.attachment.DefensiveStance;
import net.xivenestriealsilver.call_of_gaia.handlers.ServerMovementHandler;
import net.xivenestriealsilver.call_of_gaia.attachment.ModAttachments;
import net.xivenestriealsilver.call_of_gaia.item.ModItems;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.Objects;

import static net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.AbstractTarotCardItem.THE_TOWER;
import static net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.AbstractTarotCardItem.getEquippedCardId;

@EventBusSubscriber(modid = "call_of_gaia", bus = EventBusSubscriber.Bus.GAME)
public class TheTowerCardItem extends AbstractTarotCardItem {

    private static final int COOLDOWN_TICKS = 20 * 1;

    private static final ResourceLocation TOWER_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath("call_of_gaia", "tarot_tower_armor");
    private static final ResourceLocation TOWER_TOUGHNESS_ID =
            ResourceLocation.fromNamespaceAndPath("call_of_gaia", "tarot_tower_toughness");

    public TheTowerCardItem(Properties properties) {
        super(properties, THE_TOWER);
    }



    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof ServerPlayer serverPlayer)) return;
        if (serverPlayer.getCooldowns().isOnCooldown(this)) return;

        AttributeInstance armorAttr = serverPlayer.getAttribute(Attributes.ARMOR);
        AttributeInstance toughnessAttr = serverPlayer.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (armorAttr == null || toughnessAttr == null) return;

        boolean isMoving = ServerMovementHandler.isPlayerMoving(serverPlayer);
        if (!isMoving && serverPlayer.level().getGameTime() % 5L == 0L) {
            serverPlayer.serverLevel().sendParticles(
                    ParticleTypes.END_ROD,
                    serverPlayer.getX(),
                    serverPlayer.getY() + 1.0D,
                    serverPlayer.getZ(),
                    3, 0.35D, 0.5D, 0.35D, 0.01D
            );
        }

        double multiplier = isMoving ? 0.2 : 0.4;

        // 1. Get existing modifiers so we can subtract them before calculating the new bonus
        AttributeModifier currentArmorMod = armorAttr.getModifier(TOWER_ARMOR_ID);
        AttributeModifier currentToughnessMod = toughnessAttr.getModifier(TOWER_TOUGHNESS_ID);

        double baseArmor = armorAttr.getValue() - (currentArmorMod != null ? currentArmorMod.amount() : 0.0);
        double baseToughness = toughnessAttr.getValue() - (currentToughnessMod != null ? currentToughnessMod.amount() : 0.0);

        double newArmorBonus = Math.round(baseArmor * multiplier);
        double newToughnessBonus = Math.round(baseToughness * multiplier);

        // 2. Only update Armor if the bonus changed (or if it dropped to 0 while a modifier exists)
        if (currentArmorMod == null || currentArmorMod.amount() != newArmorBonus) {
            if (currentArmorMod != null) {
                armorAttr.removeModifier(TOWER_ARMOR_ID);
            }
            if (newArmorBonus > 0) {
                armorAttr.addTransientModifier(new AttributeModifier(
                        TOWER_ARMOR_ID,
                        newArmorBonus,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }

        // 3. Only update Toughness if the bonus changed
        if (currentToughnessMod == null || currentToughnessMod.amount() != newToughnessBonus) {
            if (currentToughnessMod != null) {
                toughnessAttr.removeModifier(TOWER_TOUGHNESS_ID);
            }
            if (newToughnessBonus > 0) {
                toughnessAttr.addTransientModifier(new AttributeModifier(
                        TOWER_TOUGHNESS_ID,
                        newToughnessBonus,
                        AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }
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

            if (slotContext.entity() instanceof ServerPlayer player) {
                DefensiveStance current = player.getData(ModAttachments.STANCE);

                player.connection.send(new ClientboundSetTitlesAnimationPacket(30, 40, 30));
                player.connection.send(new ClientboundSetTitleTextPacket(
                        Component.literal("THE TOWER")
                                .withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD)
                ));
                player.connection.send(new ClientboundSetSubtitleTextPacket(
                        Component.literal("the immovable object™")
                                .withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC)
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

            AttributeInstance armorAttr = slotContext.entity().getAttribute(Attributes.ARMOR);
            AttributeInstance toughnessAttr = slotContext.entity().getAttribute(Attributes.ARMOR_TOUGHNESS);

            if (armorAttr != null) armorAttr.removeModifier(TOWER_ARMOR_ID);
            if (toughnessAttr != null) toughnessAttr.removeModifier(TOWER_TOUGHNESS_ID);

            slotContext.entity().sendSystemMessage(
                    Component.literal("The Tower's stability crumbles away.")
            );
        }
    }

    // Triggered by your existing tarot card ability keybind!
    public static void activateAbility(ServerPlayer serverPlayer) {
        if (!Objects.equals(getEquippedCardId(serverPlayer), THE_TOWER) || serverPlayer.getCooldowns().isOnCooldown(ModItems.THE_TOWER_CARD.get())) return;


        DefensiveStance current = serverPlayer.getData(ModAttachments.STANCE);
        DefensiveStance next = current.next();
        serverPlayer.setData(ModAttachments.STANCE, next);

        serverPlayer.displayClientMessage(
                Component.literal("STANCE: " + next.name()).withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD),
                true
        );

        // true = shows above the hotbar (action bar) instead of spamming chat
        ;
    }

    // Listens for damage and applies resistance if The Tower is equipped
    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;
        if (getEquippedCardId(serverPlayer) != THE_TOWER) return;

        DefensiveStance stance = serverPlayer.getData(ModAttachments.STANCE);
        DamageSource source = event.getSource();
        float multiplier = 1.0f;
//TODO Make this catch modded attacks
        switch (stance) {
            case PHYSICAL -> {
                if ((source.is(DamageTypeTags.IS_PLAYER_ATTACK) || (source.is(DamageTypeTags.IS_PROJECTILE) || source.getDirectEntity() instanceof LivingEntity) && !source.is(DamageTypeTags.WITCH_RESISTANT_TO ))) {
                    multiplier = 0.75f;
                }
            }
            case MAGIC -> {
                if (source.is(DamageTypeTags.WITCH_RESISTANT_TO) || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC) || source.is(DamageTypes.FREEZE) || source.is(DamageTypes.FIREBALL)) {
                    multiplier = 0.70f;
                }
            }
        }

        if (multiplier < 1.0f) {
            event.setNewDamage(event.getNewDamage() * multiplier);
        }
    }
}
