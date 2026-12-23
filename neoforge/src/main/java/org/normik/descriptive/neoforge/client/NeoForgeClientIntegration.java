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

package org.normik.descriptive.neoforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.DescriptiveClient;
import org.normik.descriptive.client.gui.DescriptiveConfigScreen;
import org.normik.descriptive.client.network.CustomNameCache;
import org.normik.descriptive.client.network.ServerStatusCache;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.common.util.PlayerNameReplacer;
import org.normik.descriptive.config.DescriptiveClientConfig;
import org.normik.descriptive.neoforge.network.NeoForgeCustomNamePayload;
import org.normik.descriptive.neoforge.network.NeoForgeServerStatusPayload;

import java.util.List;
import java.util.ListIterator;

@EventBusSubscriber(modid = Descriptive.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientIntegration {
    private static KeyMapping configKey;
    private static boolean usingDirectNetwork;

    private NeoForgeClientIntegration() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            DescriptiveClientConfig config = new DescriptiveClientConfig(
                    FMLPaths.CONFIGDIR.get().resolve("descriptive-client.toml"),
                    NeoForgeClientIntegration::updateCustomName);
            config.load();
            DescriptiveClient.initialize(config);
        });
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        KeyMapping.Category category = new KeyMapping.Category(
                Identifier.fromNamespaceAndPath(Descriptive.MOD_ID, "key_category"));
        event.registerCategory(category);
        configKey = new KeyMapping("key.descriptive.config", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_U, category);
        event.register(configKey);
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("descriptive")
                .then(Commands.literal("config").executes(_ -> {
                    Minecraft client = Minecraft.getInstance();
                    var current = client.gui.screen();
                    client.execute(() -> client.gui.setScreen(new DescriptiveConfigScreen(current)));
                    return 1;
                }))
                .then(Commands.literal("rebroadcast").executes(ctx -> {
                    if (!ServerStatusCache.isServerAllowsDescriptive()) {
                        ctx.getSource().sendSystemMessage(Component.literal(
                                "§c✗ Server rejects Descriptive packets. Rebroadcast is not effective."));
                        return 0;
                    }
                    updateCustomName();
                    ctx.getSource().sendSystemMessage(Component.literal("§a✓ Re-broadcasted custom name."));
                    return 1;
                }))
                .then(Commands.literal("help").executes(ctx -> {
                    ctx.getSource().sendSystemMessage(Component.literal("§6=== Descriptive Commands ==="));
                    ctx.getSource().sendSystemMessage(Component.literal("§e/descriptive config §7- Open settings"));
                    ctx.getSource().sendSystemMessage(Component.literal("§e/descriptive rebroadcast §7- Re-broadcast your name"));
                    ctx.getSource().sendSystemMessage(Component.literal("§e/descriptive help §7- Show this help"));
                    return 1;
                }))
                .executes(ctx -> {
                    ctx.getSource().sendSystemMessage(Component.literal("§e/descriptive config §7- Open settings"));
                    return 1;
                }));
    }

    @SubscribeEvent
    public static void registerClientPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(NeoForgeCustomNamePayload.TYPE, (payload, context) -> {
            CustomNameData data = payload.data();
            if (data.protocolVersion() != CustomNameData.CURRENT_PROTOCOL_VERSION) {
                Descriptive.LOGGER.warn("Incompatible protocol version: {} (expected {})",
                        data.protocolVersion(), CustomNameData.CURRENT_PROTOCOL_VERSION);
                return;
            }
            if (context.player().getUUID().equals(data.playerUuid())) return;
            context.enqueueWork(() -> CustomNameCache.put(data));
        });
        event.register(NeoForgeServerStatusPayload.TYPE, (payload, context) ->
                context.enqueueWork(() -> {
                    ServerStatusCache.setServerAllowsDescriptive(payload.enabled());
                    if (!payload.enabled()) {
                        context.player().sendSystemMessage(Component.literal(
                                "§7[Descriptive] §cThis server has disabled custom name display. Only your own name is animated."));
                    } else {
                        Minecraft client = Minecraft.getInstance();
                        if (!usingDirectNetwork && hasDirectChannel(client) && client.player != null) {
                            usingDirectNetwork = true;
                            ClientPacketDistributor.sendToServer(
                                    new NeoForgeCustomNamePayload(buildNameData(client.player)));
                        }
                    }
                }));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (configKey == null) return;
        Minecraft client = Minecraft.getInstance();
        while (configKey.consumeClick()) {
            if (client.gui.screen() == null) {
                client.gui.setScreen(new DescriptiveConfigScreen(null));
            }
        }
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        Minecraft client = Minecraft.getInstance();
        CustomNameData data = buildNameData(event.getPlayer());
        if (hasDirectChannel(client)) {
            usingDirectNetwork = true;
            ClientPacketDistributor.sendToServer(new NeoForgeCustomNamePayload(data));
            return;
        }
        usingDirectNetwork = false;
        Descriptive.LOGGER.info("Server has no Descriptive networking; custom names remain local");
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        usingDirectNetwork = false;
        CustomNameCache.clear();
        ServerStatusCache.reset();
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        List<Component> lines = event.getToolTip();
        ListIterator<Component> iterator = lines.listIterator();
        while (iterator.hasNext()) {
            Component line = iterator.next();
            Component result = PlayerNameReplacer.replaceInComponent(line);
            if (result != line) iterator.set(result);
        }
    }

    public static void updateCustomName() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null || !hasDirectChannel(client)) return;
        usingDirectNetwork = true;
        CustomNameData data = buildNameData(client.player);
        ClientPacketDistributor.sendToServer(new NeoForgeCustomNamePayload(data));
    }

    private static boolean hasDirectChannel(Minecraft client) {
        if (client.isLocalServer()) return true;
        var listener = client.getConnection();
        return listener != null && listener.hasChannel(NeoForgeCustomNamePayload.TYPE.id());
    }

    private static CustomNameData buildNameData(Player player) {
        DescriptiveClientConfig config = DescriptiveClient.getInstance().getConfig();
        return CustomNameData.create(player.getUUID(), config.getColor(), config.isBold(),
                config.isItalic(), config.isUnderlined(), config.isStrikethrough(),
                config.getAnimationTypes(), config.getAnimationSpeed(),
                config.isAnimationEnabled(), config.getGradientColors());
    }
}
