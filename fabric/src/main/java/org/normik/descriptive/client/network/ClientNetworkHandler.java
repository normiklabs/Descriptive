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

package org.normik.descriptive.client.network;

import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.DescriptiveClient;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.client.network.payload.CustomNamePayload;
import org.normik.descriptive.client.network.payload.ServerStatusPayload;
import org.normik.descriptive.config.DescriptiveClientConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ClientNetworkHandler {

    private static boolean usingDirectNetwork;

    @SuppressWarnings("resource")
    public static void initialize() {
        Descriptive.LOGGER.info("Initializing ClientNetworkHandler");
        ClientPlayNetworking.registerGlobalReceiver(CustomNamePayload.TYPE, (payload, context) -> {
            CustomNameData data = payload.data();
            if (data.protocolVersion() != CustomNameData.CURRENT_PROTOCOL_VERSION) {
                Descriptive.LOGGER.warn("Incompatible protocol version: {} (expected {})",
                        data.protocolVersion(), CustomNameData.CURRENT_PROTOCOL_VERSION);
                return;
            }
            Minecraft client = context.client();
            if (client.player != null && client.player.getUUID().equals(data.playerUuid())) return;
            client.execute(() -> CustomNameCache.put(data));
        });

        ClientPlayNetworking.registerGlobalReceiver(ServerStatusPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    ServerStatusCache.setServerAllowsDescriptive(payload.enabled());
                    if (!payload.enabled()) {
                        var player = context.client().player;
                        if (player != null) player.sendSystemMessage(
                                Component.literal("§7[Descriptive] §cThis server has disabled custom name display. Only your own name is animated.")
                        );
                    } else if (!usingDirectNetwork && hasDirectNetwork(context.client())) {
                        usingDirectNetwork = true;
                        broadcastDirect(context.client());
                    }
                }));

        ServerboundPlayChannelEvents.REGISTER.register((_, _, client, channels) -> {
            if (!channels.contains(CustomNamePayload.TYPE.id())) return;
            client.execute(() -> {
                if (client.player == null || usingDirectNetwork) return;
                usingDirectNetwork = true;
                Descriptive.LOGGER.info("Detected Descriptive server channel; broadcasting custom name");
                broadcastDirect(client);
            });
        });

        ClientPlayConnectionEvents.JOIN.register((_, _, client) -> {
            Descriptive.LOGGER.info("Client joined server");
            client.execute(() -> {
                if (client.player == null) return;
                usingDirectNetwork = hasDirectNetwork(client);
                if (usingDirectNetwork) {
                    Descriptive.LOGGER.info("Using direct Descriptive networking");
                    broadcastDirect(client);
                } else {
                    Descriptive.LOGGER.info("Server has no Descriptive networking; custom names remain local");
                }
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> {
            Descriptive.LOGGER.info("Disconnected from server");
            usingDirectNetwork = false;
            CustomNameCache.clear();
            ServerStatusCache.reset();
        });

        Descriptive.LOGGER.info("ClientNetworkHandler initialized");
    }

    private static boolean hasDirectNetwork(Minecraft client) {
        return client.isLocalServer() || client.getSingleplayerServer() != null
                || ClientPlayNetworking.canSend(CustomNamePayload.TYPE);
    }

    private static CustomNameData buildCustomNameData(Minecraft client) {
        assert client.player != null;
        DescriptiveClientConfig config = DescriptiveClient.getInstance().getConfig();
        return CustomNameData.create(
                client.player.getUUID(),
                config.getColor(), config.isBold(), config.isItalic(),
                config.isUnderlined(), config.isStrikethrough(),
                config.getAnimationTypes(), config.getAnimationSpeed(),
                config.isAnimationEnabled(), config.getGradientColors()
        );
    }

    private static void broadcastDirect(Minecraft client) {
        if (client.player == null) return;
        try { ClientPlayNetworking.send(new CustomNamePayload(buildCustomNameData(client))); }
        catch (Exception e) { Descriptive.LOGGER.error("Failed to send packet", e); }
    }

    public static void updateCustomName() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null || !hasDirectNetwork(client)) return;
        broadcastDirect(client);
    }

    public static boolean isUsingDirectNetwork() { return usingDirectNetwork; }
}
