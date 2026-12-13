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

package org.normik.descriptive.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.DescriptiveClient;
import org.normik.descriptive.client.animation.AnimatedStyleMarker;
import org.normik.descriptive.client.animation.PlayerAnimationContext;
import org.normik.descriptive.client.gui.DescriptiveConfigScreen;
import org.normik.descriptive.client.network.ClientNetworkHandler;
import org.normik.descriptive.client.network.CustomNameCache;
import org.normik.descriptive.client.network.ServerStatusCache;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.common.util.NameBuilder;
import org.normik.descriptive.config.DescriptiveClientConfig;
import org.normik.descriptive.platform.DescriptivePlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.UUID;

@SuppressWarnings("unused")
public class DescriptiveCommand {

    public static <S> void register(CommandDispatcher<S> dispatcher) {
        dispatcher.register(LiteralArgumentBuilder.<S>literal("descriptive")
                .then(LiteralArgumentBuilder.<S>literal("config").executes(_ -> { openConfig(); return 1; }))
                .then(LiteralArgumentBuilder.<S>literal("debug").executes(_ -> { debug(); return 1; }))
                .then(LiteralArgumentBuilder.<S>literal("rebroadcast").executes(_ -> rebroadcast()))
                .then(LiteralArgumentBuilder.<S>literal("test_broadcast").executes(_ -> testBroadcast()))
                .then(LiteralArgumentBuilder.<S>literal("test_render").executes(_ -> testRender()))
                .then(LiteralArgumentBuilder.<S>literal("help").executes(_ -> { help(); return 1; }))
                .executes(_ -> { help(); return 1; })
        );
    }

    private static void openConfig() {
        Minecraft client = Minecraft.getInstance();
        Screen current = client.gui.screen();
        client.execute(() -> client.gui.setScreen(new DescriptiveConfigScreen(current)));
    }

    private static void debug() {
        Minecraft client = Minecraft.getInstance();
        sendMessage("§6=== Descriptive Debug ===");

        if (client.player != null) {
            DescriptiveClientConfig config = DescriptiveClient.getInstance().getConfig();
            sendMessage("§aLocal Player:");
            sendMessage("  Name: §f" + client.player.getName().getString());
            sendMessage("  UUID: §f" + client.player.getUUID());
            sendMessage("  Color: §f#" + String.format("%06X", config.getColor()));
            sendMessage("  Bold: §f" + config.isBold() + " §7| Italic: §f" + config.isItalic() +
                    " §7| Underline: §f" + config.isUnderlined() + " §7| Strike: §f" + config.isStrikethrough());
            sendMessage("");
            sendMessage("§aAnimation:");
            sendMessage("  Speed: §f" + config.getAnimationSpeed() + "x");
            sendMessage("  Types: §f" + config.getAnimationTypes());
        }

        sendMessage("");
        sendMessage("§aNetwork:");
        if (client.getConnection() != null) {
            sendMessage("  Connected: §aYES");
            sendMessage("  Mode: " + getNetworkMode(client));
            if (ClientNetworkHandler.isUsingEchoSync()) {
                sendMessage("  EchoSync State: §f" + ClientNetworkHandler.getEchoSyncState());
                String topic = ClientNetworkHandler.getEchoSyncTopic();
                if (topic != null) {
                    sendMessage("  EchoSync Topic: §f" + topic);
                }
            }
            sendMessage("  Server allows Descriptive: §f" + ServerStatusCache.isServerAllowsDescriptive());
        } else {
            sendMessage("  Connected: §cNO");
        }

        sendMessage("");
        sendMessage("§aCache: §f" + CustomNameCache.size() + " player(s)");

        if (CustomNameCache.size() > 0) {
            CustomNameCache.getAllEntries().forEach((uuid, data) -> {
                sendMessage("  §f" + uuid);
                sendMessage("    Color: §f#" + String.format("%06X", data.color()));
                sendMessage("    Bold: §f" + data.bold() + " §7| Italic: §f" + data.italic() +
                        " §7| Underline: §f" + data.underlined() + " §7| Strike: §f" + data.strikethrough());
                sendMessage("    Anim Speed: §f" + data.animationSpeed() + "x §7| Types: §f" + data.animationTypes());
            });
        }

        sendMessage("§6========================");
    }

    private static String getNetworkMode(Minecraft client) {
        if (!ServerStatusCache.isServerAllowsDescriptive()) return "§cREJECTED";
        if (client.isLocalServer() || client.getSingleplayerServer() != null) return "§aDIRECT §7(local)";
        if (ClientNetworkHandler.isUsingEchoSync()) return "§bECHOSYNC";
        return "§aDIRECT";
    }

    private static int rebroadcast() {
        if (!ServerStatusCache.isServerAllowsDescriptive()) {
            sendMessage("§c✗ Server rejects Descriptive packets. Rebroadcast is not effective.");
            return 0;
        }
        ClientNetworkHandler.updateCustomName();
        sendMessage("§a✓ Re-broadcasted custom name.");
        return 1;
    }

    private static int testBroadcast() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            sendMessage("§cNot in game!");
            return 0;
        }

        if (!ServerStatusCache.isServerAllowsDescriptive()) {
            sendMessage("§c✗ Server rejects Descriptive packets. Broadcast is not effective.");
            return 0;
        }

        CustomNameData data = ClientNetworkHandler.buildLocalCustomNameData();
        if (data == null) return 0;

        try {
            if (DescriptivePlatform.get().canSendToServer(CustomNameData.TYPE)) {
                DescriptivePlatform.get().sendToServer(data);
                sendMessage("§a✓ Direct packet sent successfully!");
            } else if (ClientNetworkHandler.isUsingEchoSync()) {
                ClientNetworkHandler.updateCustomName();
                sendMessage("§a✓ EchoSync packet broadcast triggered (state: " + ClientNetworkHandler.getEchoSyncState() + ")!");
            } else {
                sendMessage("§c✗ Cannot send packet (server doesn't support it and EchoSync is inactive)");
            }
        } catch (Exception e) {
            sendMessage("§c✗ Error: " + e.getMessage());
            Descriptive.LOGGER.error("Failed to send test packet", e);
        }

        return 1;
    }

    private static int testRender() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            sendMessage("§cNot in game!");
            return 0;
        }

        sendMessage("§6=== Render Test ===");

        for (var player : client.level.players()) {
            String playerName = player.getName().getString();
            var playerUuid = player.getUUID();

            boolean inCache = CustomNameCache.has(playerUuid);
            sendMessage("§e" + playerName + " §7- Cache: " + (inCache ? "§aYES" : "§cNO"));

            PlayerAnimationContext.setCurrentPlayer(playerUuid);
            Component customName = NameBuilder.buildCustomName(playerUuid, playerName);
            boolean isMarked = AnimatedStyleMarker.shouldAnimate(customName.getStyle());
            sendMessage("  Marked: " + (isMarked ? "§aYES" : "§cNO"));

            if (isMarked) {
                UUID markedUuid = AnimatedStyleMarker.getPlayerForStyle(customName.getStyle());
                sendMessage("  UUID: " + (playerUuid.equals(markedUuid) ? "§aCORRECT" : "§cWRONG"));
            }

            PlayerAnimationContext.clear();
        }

        return 1;
    }

    private static void help() {
        sendMessage("§6=== Descriptive Commands ===");
        sendMessage("§e/descriptive config §7- Open settings");
        sendMessage("§e/descriptive debug §7- Show debug info");
        sendMessage("§e/descriptive rebroadcast §7- Re-broadcast your name");
        sendMessage("§e/descriptive test_broadcast §7- Test packet sending");
        sendMessage("§e/descriptive test_render §7- Test rendering");
        sendMessage("§e/descriptive help §7- Show this help");
    }

    private static void sendMessage(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.sendSystemMessage(Component.literal(message));
        }
    }
}
