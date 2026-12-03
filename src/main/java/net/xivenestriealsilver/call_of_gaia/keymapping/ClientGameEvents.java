package net.xivenestriealsilver.call_of_gaia.keymapping;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards.AbstractTarotCardItem;
import net.xivenestriealsilver.call_of_gaia.magic.ModSpells;
import net.xivenestriealsilver.call_of_gaia.magic.SpellWheelScreen;
import net.xivenestriealsilver.call_of_gaia.network.TarotAbilityPayload;

import java.util.List;

@EventBusSubscriber(modid = "call_of_gaia", value = Dist.CLIENT)
public class ClientGameEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (ModKeyMappings.PRESS_ACTIVATE_TAROT.get().consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            if (AbstractTarotCardItem.getEquippedCardId(mc.player) == AbstractTarotCardItem.NONE) {
                return;
            }

            PacketDistributor.sendToServer(new TarotAbilityPayload());
        }

        // Temporary spell list until you add a learned-spells system
        // Automatically grabs all registered spells from ModSpells.SPELL_REGISTRY
        List<ResourceLocation> availableSpells = ModSpells.SPELL_REGISTRY.keySet().stream().toList();

        // Toggle Mode (isHoldMode = false)
        while (ModKeyMappings.OPEN_SPELL_WHEEL_TOGGLE.get().consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                mc.setScreen(new SpellWheelScreen(false, availableSpells));
            }
        }

        // Hold Mode (isHoldMode = true)
        while (ModKeyMappings.OPEN_SPELL_WHEEL_HOLD.get().consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                mc.setScreen(new SpellWheelScreen(true, availableSpells));
            }
        }
    }
}