/*
 * Copyright 2026 The normik Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.normik.descriptive.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.network.ClientNetworkHandler;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.common.network.packet.ServerStatusPayload;
import org.normik.descriptive.platform.DescriptivePlatform;
import org.normik.descriptive.server.DescriptiveServer;
import org.normik.descriptive.server.network.ServerNetworkHandler;

@SuppressWarnings("unused")
@Mod(DescriptiveNeoForge.MOD_ID)
public final class DescriptiveNeoForge {

    public static final String MOD_ID = "descriptive";

    public DescriptiveNeoForge(IEventBus modEventBus) {
        DescriptivePlatform.initialize(new NeoForgeDescriptivePlatform());
        Descriptive.initialize();

        modEventBus.addListener(this::registerPayloads);

        ServerNetworkHandler.initialize();
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                ServerNetworkHandler.onPlayerJoin(serverPlayer);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) ->
                ServerNetworkHandler.onPlayerDisconnect(event.getEntity().getUUID())
        );

        if (FMLEnvironment.getDist().isClient()) {
            DescriptiveNeoForgeClient.initialize(modEventBus);
        } else {
            DescriptiveServer.initialize();
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(String.valueOf(CustomNameData.CURRENT_PROTOCOL_VERSION)).optional();

        registrar.playBidirectional(
                CustomNameData.TYPE,
                CustomNameData.CODEC,
                (payload, context) -> {
                    if (context.flow().isClientbound()) {
                        ClientNetworkHandler.onReceiveCustomNameData(payload);
                    } else if (context.player() instanceof ServerPlayer serverPlayer) {
                        ServerNetworkHandler.onReceiveCustomNameData(serverPlayer, payload);
                    }
                }
        );

        registrar.playToClient(
                ServerStatusPayload.TYPE,
                ServerStatusPayload.CODEC,
                (payload, _) -> ClientNetworkHandler.onReceiveServerStatus(payload)
        );
    }
}
