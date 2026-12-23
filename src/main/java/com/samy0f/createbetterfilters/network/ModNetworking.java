package com.samy0f.createbetterfilters.network;

import com.samy0f.createbetterfilters.Createbetterfilters;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Createbetterfilters.MOD_ID)
public class ModNetworking {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        // optional() lets a client with this mod join a server without it. Without optional(), NeoForge
        // refuses the connection because the server does not have the channel.
        PayloadRegistrar registrar = event.registrar("1").optional();

        registrar.playToServer(
                SetGhostItemPayload.TYPE,
                SetGhostItemPayload.STREAM_CODEC,
                SetGhostItemPayload::handle
        );
    }
}
