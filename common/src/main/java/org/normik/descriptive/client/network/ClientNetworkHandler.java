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

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.DescriptiveClient;
import org.normik.descriptive.client.network.echo.EchoSyncClient;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.common.network.packet.ServerStatusPayload;
import org.normik.descriptive.config.DescriptiveClientConfig;
import org.normik.descriptive.platform.DescriptivePlatform;
import org.normik.echosync.api.ConnectionState;

@SuppressWarnings("unused")
public class ClientNetworkHandler {

    private static EchoSyncClient echoSyncClient;
    private static boolean usingEchoSync = false;

    public static void initialize() {
        if (echoSyncClient != null) return;
        Descriptive.LOGGER.info("Initializing ClientNetworkHandler");
        echoSyncClient = new EchoSyncClient();
        Descriptive.LOGGER.info("ClientNetworkHandler initialized");
    }

    public static void onReceiveCustomNameData(CustomNameData payload) {
        if (payload.protocolVersion() != CustomNameData.CURRENT_PROTOCOL_VERSION) {
            Descriptive.LOGGER.warn("Incompatible protocol version: {} (expected {})",
                    payload.protocolVersion(), CustomNameData.CURRENT_PROTOCOL_VERSION);
            return;
        }
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (client.player != null && client.player.getUUID().equals(payload.playerUuid())) return;
            CustomNameCache.put(payload);
        });
    }

    public static void onReceiveServerStatus(ServerStatusPayload payload) {
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            ServerStatusCache.setServerAllowsDescriptive(payload.enabled());
            if (!payload.enabled() && client.player != null) {
                client.player.sendSystemMessage(
                        Component.literal("§7[Descriptive] §cThis server has disabled custom name display. Only your own name is animated.")
                );
            }
        });
    }

    public static void onClientJoin(String serverAddress) {
        Descriptive.LOGGER.info("Client joined server");
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (client.player != null) {
                detectModeAndBroadcast(client, serverAddress);
            }
        });
    }

    public static void onClientDisconnect() {
        Descriptive.LOGGER.info("Disconnected from server");
        if (usingEchoSync && echoSyncClient != null) {
            echoSyncClient.disconnect();
            usingEchoSync = false;
        }
        CustomNameCache.clear();
        ServerStatusCache.reset();
    }

    private static void detectModeAndBroadcast(Minecraft client, String serverAddress) {
        if (client.isLocalServer()
                || client.getSingleplayerServer() != null
                || DescriptivePlatform.get().canSendToServer(CustomNameData.TYPE)) {
            Descriptive.LOGGER.info("Using DIRECT mode");
            usingEchoSync = false;
            broadcastDirect(client);
        } else {
            Descriptive.LOGGER.info("Using ECHOSYNC mode");
            usingEchoSync = true;
            connectToEchoSync(client, serverAddress);
        }
    }

    public static @Nullable CustomNameData buildLocalCustomNameData() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return null;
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
        CustomNameData data = buildLocalCustomNameData();
        if (data == null) return;
        try {
            DescriptivePlatform.get().sendToServer(data);
        } catch (Exception e) {
            Descriptive.LOGGER.error("Failed to send packet", e);
        }
    }

    private static void connectToEchoSync(Minecraft client, String serverAddress) {
        if (client.player == null || echoSyncClient == null) return;
        echoSyncClient.connect(serverAddress, client.player.getUUID(), buildLocalCustomNameData());
    }

    private static void broadcastViaEchoSync() {
        if (echoSyncClient == null) return;
        CustomNameData data = buildLocalCustomNameData();
        if (data != null) {
            echoSyncClient.broadcastCustomName(data);
        }
    }

    public static void updateCustomName() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null) return;
        if (usingEchoSync) {
            broadcastViaEchoSync();
        } else {
            broadcastDirect(client);
        }
    }

    public static boolean isUsingEchoSync() {
        return usingEchoSync;
    }

    public static ConnectionState getEchoSyncState() {
        return echoSyncClient != null ? echoSyncClient.state() : ConnectionState.DISCONNECTED;
    }

    public static @Nullable String getEchoSyncTopic() {
        return echoSyncClient != null ? echoSyncClient.activeTopic() : null;
    }
}
