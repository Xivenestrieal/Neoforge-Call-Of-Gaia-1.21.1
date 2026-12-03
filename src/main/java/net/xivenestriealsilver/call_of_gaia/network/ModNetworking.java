package net.xivenestriealsilver.call_of_gaia.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = "call_of_gaia", bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                TarotAbilityPayload.TYPE,
                TarotAbilityPayload.STREAM_CODEC,
                TarotAbilityPayload::handleOnServer
        );

        // Add these two:
        registrar.playToServer(
                CastSpellPayload.TYPE,
                CastSpellPayload.STREAM_CODEC,
                CastSpellPayload::handleOnServer
        );
        registrar.playToServer(
                SetSpellDefaultPayload.TYPE,
                SetSpellDefaultPayload.STREAM_CODEC,
                SetSpellDefaultPayload::handleOnServer
        );
    }
}

