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

package org.normik.descriptive.neoforge.server;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.config.DescriptiveServerConfig;
import org.normik.descriptive.neoforge.network.NeoForgeCustomNamePayload;
import org.normik.descriptive.neoforge.network.NeoForgeServerStatusPayload;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Descriptive.MOD_ID)
public final class NeoForgeServerHandler {
    private static final Map<UUID, CustomNameData> CACHE = new ConcurrentHashMap<>();
    private static final DescriptiveServerConfig CONFIG = loadConfig();

    private NeoForgeServerHandler() {}

    private static DescriptiveServerConfig loadConfig() {
        DescriptiveServerConfig config = new DescriptiveServerConfig(
                FMLPaths.CONFIGDIR.get().resolve("descriptive-server.toml"));
        config.load();
        return config;
    }

    public static void handleNameData(NeoForgeCustomNamePayload payload, IPayloadContext context) {
        if (!CONFIG.isEnabled()) return;
        if (!(context.player() instanceof ServerPlayer sender)) return;
        CustomNameData data = payload.data();
        if (data.protocolVersion() != CustomNameData.CURRENT_PROTOCOL_VERSION) return;
        UUID senderUuid = sender.getUUID();
        if (!senderUuid.equals(data.playerUuid())) {
            Descriptive.LOGGER.warn("[SERVER] Rejected spoofed name packet from {}", sender.getName().getString());
            return;
        }
        CACHE.put(senderUuid, data);
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getUUID().equals(senderUuid)) continue;
            if (!player.connection.hasChannel(NeoForgeCustomNamePayload.TYPE)) continue;
            PacketDistributor.sendToPlayer(player, new NeoForgeCustomNamePayload(data));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.connection.hasChannel(NeoForgeServerStatusPayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, new NeoForgeServerStatusPayload(CONFIG.isEnabled()));
        }
        if (!CONFIG.isEnabled()) return;
        if (!player.connection.hasChannel(NeoForgeCustomNamePayload.TYPE)) return;
        CACHE.forEach((uuid, data) -> {
            if (!uuid.equals(player.getUUID())) {
                PacketDistributor.sendToPlayer(player, new NeoForgeCustomNamePayload(data));
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        CACHE.remove(event.getEntity().getUUID());
    }
}
