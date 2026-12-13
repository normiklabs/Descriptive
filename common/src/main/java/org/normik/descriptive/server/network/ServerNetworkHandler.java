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

package org.normik.descriptive.server.network;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.common.network.packet.ServerStatusPayload;
import org.normik.descriptive.config.DescriptiveServerConfig;
import org.normik.descriptive.platform.DescriptivePlatform;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings({"resource", "unused"})
public class ServerNetworkHandler {

    private static final Map<UUID, CustomNameData> serverCache = new ConcurrentHashMap<>();
    private static DescriptiveServerConfig config;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) return;
        initialized = true;

        config = new DescriptiveServerConfig(
                DescriptivePlatform.get().getConfigDir().resolve("descriptive-server.toml")
        );
        config.load();
    }

    public static void onReceiveCustomNameData(ServerPlayer sender, CustomNameData payload) {
        if (config == null || !config.isEnabled()) return;
        MinecraftServer server = sender.level().getServer();
        server.execute(() -> {
            UUID senderUuid = sender.getUUID();
            CustomNameData verifiedPayload = payload.playerUuid().equals(senderUuid)
                    ? payload
                    : new CustomNameData(
                            payload.protocolVersion(),
                            senderUuid,
                            payload.color(),
                            payload.bold(),
                            payload.italic(),
                            payload.underlined(),
                            payload.strikethrough(),
                            payload.animationTypes(),
                            payload.animationSpeed(),
                            payload.animationEnabled(),
                            payload.gradientColors()
                    );
            serverCache.put(senderUuid, verifiedPayload);
            for (ServerPlayer serverPlayer : server.getPlayerList().getPlayers()) {
                if (serverPlayer.getUUID().equals(senderUuid)) continue;
                try {
                    DescriptivePlatform.get().sendToPlayer(serverPlayer, verifiedPayload);
                } catch (Exception e) {
                    Descriptive.LOGGER.error("[SERVER] Failed to relay packet to player", e);
                }
            }
        });
    }

    public static void onPlayerJoin(ServerPlayer joiningPlayer) {
        if (config == null) return;
        UUID joiningUuid = joiningPlayer.getUUID();
        MinecraftServer server = joiningPlayer.level().getServer();
        server.execute(() -> {
            try {
                DescriptivePlatform.get().sendToPlayer(joiningPlayer, new ServerStatusPayload(config.isEnabled()));
            } catch (Exception e) {
                Descriptive.LOGGER.error("[SERVER] Failed to send status payload on join", e);
            }

            if (!config.isEnabled()) return;

            for (Map.Entry<UUID, CustomNameData> entry : serverCache.entrySet()) {
                if (entry.getKey().equals(joiningUuid)) continue;
                try {
                    DescriptivePlatform.get().sendToPlayer(joiningPlayer, entry.getValue());
                } catch (Exception e) {
                    Descriptive.LOGGER.error("[SERVER] Failed to send cached name on join", e);
                }
            }
        });
    }

    public static void onPlayerDisconnect(UUID playerUuid) {
        serverCache.remove(playerUuid);
    }
}
