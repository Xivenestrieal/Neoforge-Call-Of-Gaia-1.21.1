package net.xivenestriealsilver.call_of_gaia.event;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.AbstractTarotCardItem;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = "call_of_gaia")
public class ServerDamageEvents {

    public static final Map<UUID, UUID> LINKED_PLAYERS = new HashMap<>();
    private static final ThreadLocal<Boolean> IS_SPLITTING = ThreadLocal.withInitial(() -> false);

    public static void unlinkPlayer(UUID playerUuid) {
        UUID partnerUuid = LINKED_PLAYERS.remove(playerUuid);
        if (partnerUuid != null) {
            LINKED_PLAYERS.remove(partnerUuid);
        }
    }


    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (IS_SPLITTING.get()) return;

        if (!(event.getEntity() instanceof ServerPlayer self)) return;
        if (!(self.level() instanceof ServerLevel serverLevel)) return;

        UUID partnerUuid = LINKED_PLAYERS.get(self.getUUID());
        if (partnerUuid == null) return;

        ServerPlayer lover = serverLevel.getServer().getPlayerList().getPlayer(partnerUuid);
        if (lover == null || !lover.isAlive() || lover.level() != serverLevel) return;

        // Verify at least one of the linked players still has The Lovers (ID 6) equipped
        boolean victimHasLovers = AbstractTarotCardItem.getEquippedCardId(self) == AbstractTarotCardItem.THE_LOVERS;
        boolean partnerHasLovers = AbstractTarotCardItem.getEquippedCardId(lover) == AbstractTarotCardItem.THE_LOVERS;

        if (!victimHasLovers && !partnerHasLovers) {
            unlinkPlayer(self.getUUID());
            return;
        }

        float totalDamage = event.getContainer().getNewDamage();
        if (totalDamage <= 0.0F) return;

        float splitDamage = totalDamage / 2.0F;

        // Halve the damage on the primary target
        event.getContainer().setNewDamage(splitDamage);

        // Apply the other half to the linked partner
        IS_SPLITTING.set(true);
        try {
            lover.hurt(event.getSource(), splitDamage);
        } finally {
            IS_SPLITTING.set(false);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            UUID partnerUuid = LINKED_PLAYERS.get(player.getUUID());
            unlinkPlayer(player.getUUID());

            if (partnerUuid != null && player.getServer() != null) {
                ServerPlayer partner = player.getServer().getPlayerList().getPlayer(partnerUuid);
                if (partner != null && partner.isAlive()) {
                    partner.hurt(partner.damageSources().fellOutOfWorld(), Float.MAX_VALUE);
                }
            }
        }
    }


    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        unlinkPlayer(event.getEntity().getUUID());
    }
}
