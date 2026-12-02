package net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import top.theillusivec4.curios.api.SlotContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = "call_of_gaia")
public class TheLoversCardItem extends AbstractTarotCardItem {

    private static final int COOLDOWN_TICKS = 20 * 900;
    private static final double LINK_RANGE = 16.0;

    private static final ResourceLocation LOVERS_HEALTH_ID =
            ResourceLocation.fromNamespaceAndPath("call_of_gaia", "tarot_love_health");
    private static final ResourceLocation LOVERS_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath("call_of_gaia", "tarot_love_armor");

    // Clearly tracks who initiated the link vs. who is the lover
    public record LinkData(UUID initiator, UUID lover) {
        public UUID getOther(UUID self) {
            return self.equals(initiator) ? lover : initiator;
        }

        public boolean isInitiator(UUID self) {
            return self.equals(initiator);
        }
    }

    public static final Map<UUID, LinkData> ACTIVE_LINKS = new HashMap<>();
    private static final ThreadLocal<Boolean> IS_SPLITTING = ThreadLocal.withInitial(() -> false);

    public TheLoversCardItem(Properties properties) {
        super(properties, THE_LOVERS);
    }

    // =========================================================================
    // CURIO EQUIP / UNEQUIP
    // =========================================================================

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return !(slotContext.entity() instanceof ServerPlayer player)
                || !player.getCooldowns().isOnCooldown(this);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (!slotContext.entity().level().isClientSide() && slotContext.entity() instanceof ServerPlayer player) {
            if (player.getCooldowns().isOnCooldown(this)) return;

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

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (!slotContext.entity().level().isClientSide()) {
            if (slotContext.entity() instanceof ServerPlayer player) {
                player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            }

            unlinkPlayer(slotContext.entity().getUUID());

            slotContext.entity().sendSystemMessage(
                    Component.literal("The tarot card's power fades away.")
            );
        }
    }

    // =========================================================================
    // BUTTON ACTIVATION & LINK MANAGEMENT
    // =========================================================================

    /**
     * Call this from your server-side keybind packet handler when the player presses the ability button.
     */
    public static void activateAbility(ServerPlayer initiator) {
        if (getEquippedCardId(initiator) != THE_LOVERS) return;

        // Unlink if already linked to someone
        if (ACTIVE_LINKS.containsKey(initiator.getUUID())) {
            unlinkPlayer(initiator.getUUID());
            initiator.sendSystemMessage(Component.literal("The Lovers link has been severed."));

            initiator.setHealth(initiator.getHealth()/8);
            return;
        }

        ServerPlayer targetLover = findLookedAtPlayer(initiator, LINK_RANGE);
        if (targetLover == null) {
            initiator.sendSystemMessage(Component.literal("No player in sight to link with."));
            return;
        }

        linkPlayers(initiator, targetLover);
    }

    public static void linkPlayers(ServerPlayer initiator, ServerPlayer lover) {
        unlinkPlayer(initiator.getUUID());
        unlinkPlayer(lover.getUUID());

        LinkData link = new LinkData(initiator.getUUID(), lover.getUUID());
        ACTIVE_LINKS.put(initiator.getUUID(), link);
        ACTIVE_LINKS.put(lover.getUUID(), link);

        applyStatBoost(initiator, lover);

        initiator.sendSystemMessage(Component.literal("You bound your soul to " + lover.getName().getString() + "!"));
        lover.sendSystemMessage(Component.literal(initiator.getName().getString() + " bound their soul to you!"));
    }

    public static void unlinkPlayer(UUID playerUuid) {
        LinkData link = ACTIVE_LINKS.remove(playerUuid);
        if (link == null) return;

        ACTIVE_LINKS.remove(link.initiator());
        ACTIVE_LINKS.remove(link.lover());

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            ServerPlayer initiator = server.getPlayerList().getPlayer(link.initiator());
            if (initiator != null) {
                removeStatBoost(initiator);
            }
        }
    }

    private static void applyStatBoost(ServerPlayer initiator, ServerPlayer lover) {
        // Initiator gains 25% of the lover's max health and armor
        double bonusHealth = lover.getMaxHealth() * 0.25;
        double bonusArmor = lover.getArmorValue() * 0.25;

        AttributeInstance healthAttr = initiator.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null && bonusHealth > 0) {
            healthAttr.addOrUpdateTransientModifier(new AttributeModifier(
                    LOVERS_HEALTH_ID, bonusHealth, AttributeModifier.Operation.ADD_VALUE
            ));
        }

        AttributeInstance armorAttr = initiator.getAttribute(Attributes.ARMOR);
        if (armorAttr != null && bonusArmor > 0) {
            armorAttr.addOrUpdateTransientModifier(new AttributeModifier(
                    LOVERS_ARMOR_ID, bonusArmor, AttributeModifier.Operation.ADD_VALUE
            ));
        }
    }

    private static void removeStatBoost(ServerPlayer initiator) {
        AttributeInstance healthAttr = initiator.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.removeModifier(LOVERS_HEALTH_ID);
            if (initiator.getHealth() > initiator.getMaxHealth()) {
                initiator.setHealth(initiator.getMaxHealth());
            }
        }

        AttributeInstance armorAttr = initiator.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(LOVERS_ARMOR_ID);
        }
    }

    private static ServerPlayer findLookedAtPlayer(ServerPlayer source, double range) {
        Vec3 eyePos = source.getEyePosition();
        Vec3 lookVec = source.getLookAngle();
        Vec3 endPos = eyePos.add(lookVec.scale(range));
        AABB searchBox = source.getBoundingBox().expandTowards(lookVec.scale(range)).inflate(1.0);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                source,
                eyePos,
                endPos,
                searchBox,
                entity -> entity instanceof ServerPlayer target && target != source && target.isAlive(),
                range * range
        );

        return hit != null ? (ServerPlayer) hit.getEntity() : null;
    }

    // =========================================================================
    // SHARED DAMAGE, SHARED DEATH & LOGOUT EVENTS
    // =========================================================================

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (IS_SPLITTING.get()) return;

        if (!(event.getEntity() instanceof ServerPlayer self)) return;
        if (!(self.level() instanceof ServerLevel serverLevel)) return;

        LinkData link = ACTIVE_LINKS.get(self.getUUID());
        if (link == null) return;

        ServerPlayer other = serverLevel.getServer().getPlayerList().getPlayer(link.getOther(self.getUUID()));
        if (other == null || !other.isAlive() || other.level() != serverLevel) return;

// Verify the initiator still has The Lovers equipped
        ServerPlayer initiator = serverLevel.getServer().getPlayerList().getPlayer(link.initiator());
        if (initiator == null || getEquippedCardId(initiator) != THE_LOVERS) {
            unlinkPlayer(self.getUUID());
            return;
        }
        float totalDamage = event.getContainer().getNewDamage();
        if (totalDamage <= 0.0F) return;
        float splitDamage = totalDamage / 2.0F;
        event.getContainer().setNewDamage(splitDamage);
        IS_SPLITTING.set(true);
        try {
            other.hurt(event.getSource(), splitDamage);
        } finally {
            IS_SPLITTING.set(false);
        }
    }
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer deadPlayer) {
            LinkData link = ACTIVE_LINKS.get(deadPlayer.getUUID());
            if (link == null) return;
            UUID otherUuid = link.getOther(deadPlayer.getUUID());
            unlinkPlayer(deadPlayer.getUUID());
            if (deadPlayer.getServer() != null) {
                ServerPlayer other = deadPlayer.getServer().getPlayerList().getPlayer(otherUuid);
                if (other != null && other.isAlive()) {
                    other.hurt(other.damageSources().fellOutOfWorld(), Float.MAX_VALUE);
                }
            }
        }
    }
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        unlinkPlayer(event.getEntity().getUUID());
    }
}