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

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.network.payload.CustomNamePayload;
import org.normik.descriptive.client.network.payload.ServerStatusPayload;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.config.DescriptiveServerConfig;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("resource")
public class ServerNetworkHandler {

    private static final Map<UUID, CustomNameData> serverCache = new ConcurrentHashMap<>();
    private static DescriptiveServerConfig config;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) return;
        initialized = true;

        config = new DescriptiveServerConfig(
                FabricLoader.getInstance().getConfigDir().resolve("descriptive-server.toml"));
        config.load();

        ServerPlayNetworking.registerGlobalReceiver(CustomNamePayload.TYPE, (payload, context) -> {
            if (!config.isEnabled()) return;
            CustomNameData data = payload.data();
            if (data.protocolVersion() != CustomNameData.CURRENT_PROTOCOL_VERSION) return;
            UUID senderUuid = context.player().getUUID();
            if (!senderUuid.equals(data.playerUuid())) {
                Descriptive.LOGGER.warn("[SERVER] Rejected spoofed name packet from {}", context.player().getName().getString());
                return;
            }
            MinecraftServer server = context.server();
            server.execute(() -> {
                serverCache.put(senderUuid, data);
                for (ServerPlayer serverPlayer : server.getPlayerList().getPlayers()) {
                    if (serverPlayer.getUUID().equals(senderUuid)) continue;
                    if (!ServerPlayNetworking.canSend(serverPlayer, CustomNamePayload.TYPE)) continue;
                    try { ServerPlayNetworking.send(serverPlayer, new CustomNamePayload(data)); }
                    catch (Exception e) { Descriptive.LOGGER.error("[SERVER] Failed to broadcast packet to player", e); }
                }
            });
        });

        ServerPlayConnectionEvents.JOIN.register((handler, _, server) -> {
            UUID joiningUuid = handler.player.getUUID();
            server.execute(() -> {
                if (ServerPlayNetworking.canSend(handler.player, ServerStatusPayload.TYPE)) {
                    try { ServerPlayNetworking.send(handler.player, new ServerStatusPayload(config.isEnabled())); }
                    catch (Exception e) { Descriptive.LOGGER.error("[SERVER] Failed to send status payload on join", e); }
                }

                if (!config.isEnabled()) return;
                if (!ServerPlayNetworking.canSend(handler.player, CustomNamePayload.TYPE)) return;

                for (Map.Entry<UUID, CustomNameData> entry : serverCache.entrySet()) {
                    if (entry.getKey().equals(joiningUuid)) continue;
                    try { ServerPlayNetworking.send(handler.player, new CustomNamePayload(entry.getValue())); }
                    catch (Exception e) { Descriptive.LOGGER.error("[SERVER] Failed to send cached name on join", e); }
                }
            });
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, _) ->
                serverCache.remove(handler.player.getUUID()));
    }
}
