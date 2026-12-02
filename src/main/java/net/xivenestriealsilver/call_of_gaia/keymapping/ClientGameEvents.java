package net.xivenestriealsilver.call_of_gaia.keymapping;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.AbstractTarotCardItem;
import net.xivenestriealsilver.call_of_gaia.network.TarotAbilityPayload;

@EventBusSubscriber(modid = "call_of_gaia", value = Dist.CLIENT)
public class ClientGameEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (ModKeyMappings.PRESS_TAROT.get().consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            if (AbstractTarotCardItem.getEquippedCardId(mc.player) == AbstractTarotCardItem.NONE) {
                return;
            }

            int targetId = mc.crosshairPickEntity != null ? mc.crosshairPickEntity.getId() : -1;
            PacketDistributor.sendToServer(new TarotAbilityPayload(targetId));
        }
    }
}
