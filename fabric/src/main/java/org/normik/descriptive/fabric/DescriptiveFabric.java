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

package org.normik.descriptive.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.common.network.packet.ServerStatusPayload;
import org.normik.descriptive.platform.DescriptivePlatform;
import org.normik.descriptive.server.network.ServerNetworkHandler;

@SuppressWarnings("unused")
public final class DescriptiveFabric implements ModInitializer {

    private static boolean serverNetworkingRegistered = false;

    @Override
    public void onInitialize() {
        DescriptivePlatform.initialize(new FabricDescriptivePlatform());
        Descriptive.initialize();
        registerPayloads();
        registerServerNetworking();
    }

    public static void registerPayloads() {
        try {
            PayloadTypeRegistry.serverboundPlay().register(CustomNameData.TYPE, CustomNameData.CODEC);
        } catch (IllegalArgumentException ignored) {}

        try {
            PayloadTypeRegistry.clientboundPlay().register(CustomNameData.TYPE, CustomNameData.CODEC);
        } catch (IllegalArgumentException ignored) {}

        try {
            PayloadTypeRegistry.clientboundPlay().register(ServerStatusPayload.TYPE, ServerStatusPayload.CODEC);
        } catch (IllegalArgumentException ignored) {}
    }

    public static synchronized void registerServerNetworking() {
        if (serverNetworkingRegistered) return;
        serverNetworkingRegistered = true;

        ServerNetworkHandler.initialize();

        ServerPlayNetworking.registerGlobalReceiver(
                CustomNameData.TYPE,
                (payload, context) -> ServerNetworkHandler.onReceiveCustomNameData(context.player(), payload)
        );

        ServerPlayConnectionEvents.JOIN.register(
                (handler, _, _) -> ServerNetworkHandler.onPlayerJoin(handler.player)
        );

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, _) -> ServerNetworkHandler.onPlayerDisconnect(handler.player.getUUID())
        );
    }
}
