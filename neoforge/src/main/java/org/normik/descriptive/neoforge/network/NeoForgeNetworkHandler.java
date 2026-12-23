package org.normik.descriptive.neoforge.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.normik.descriptive.neoforge.server.NeoForgeServerHandler;

public final class NeoForgeNetworkHandler {
    private NeoForgeNetworkHandler() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Clients may join unmodded servers, but only exchange names with peers that support
        // the shared descriptive:sync channel. Missing payload support must not reject login.
        PayloadRegistrar registrar = event.registrar("3").optional();
        registrar.playBidirectional(NeoForgeCustomNamePayload.TYPE,
                NeoForgeCustomNamePayload.CODEC, NeoForgeServerHandler::handleNameData);
        registrar.playToClient(NeoForgeServerStatusPayload.TYPE, NeoForgeServerStatusPayload.CODEC);
    }
}
