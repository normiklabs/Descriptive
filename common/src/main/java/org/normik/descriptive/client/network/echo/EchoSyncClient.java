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

package org.normik.descriptive.client.network.echo;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.network.ClientNetworkHandler;
import org.normik.descriptive.client.network.CustomNameCache;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.echosync.api.ConnectionState;
import org.normik.echosync.api.EchoPacket;
import org.normik.echosync.api.EchoSync;
import org.normik.echosync.api.EchoSyncChannel;
import org.normik.echosync.api.Subscription;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@SuppressWarnings("unused")
public final class EchoSyncClient {

    private static final Gson GSON = new Gson();
    private static final String SUB_TOPIC = "nametags";

    private final EchoSyncChannel channel;
    private volatile Subscription topicSubscription;
    private volatile String activeTopic;
    private volatile UUID localPlayerUuid;

    @SuppressWarnings("resource")
    public EchoSyncClient() {
        this.channel = EchoSync.channel(Descriptive.ECHOSYNC_NAMESPACE, Descriptive.ECHOSYNC_API_KEY);
        this.channel.onStateChange(this::onStateChange);
    }

    public static String forMinecraftServer(String serverAddress, String subTopic) {
        String normalized = serverAddress.trim().toLowerCase(Locale.ROOT);
        String serverHash = Integer.toUnsignedString(normalized.hashCode(), 16);
        return "pub:srv_" + serverHash + ":" + subTopic;
    }

    public synchronized void connect(String serverAddress, UUID playerUuid, CustomNameData initialData) {
        disconnect();
        this.localPlayerUuid = playerUuid;
        String topic = forMinecraftServer(serverAddress, SUB_TOPIC);
        this.activeTopic = topic;

        try {
            this.topicSubscription = this.channel.subscribe(topic, this::onPacket);
            Descriptive.LOGGER.info("[EchoSync] Subscribed to topic {} (state={})", topic, this.channel.state());
            if (this.channel.state() == ConnectionState.CONNECTED && initialData != null) {
                sendPayload(topic, "join", initialData);
            }
        } catch (Exception e) {
            Descriptive.LOGGER.error("[EchoSync] Failed to subscribe to topic {}", topic, e);
        }
    }

    public synchronized void disconnect() {
        Subscription sub = this.topicSubscription;
        this.topicSubscription = null;
        this.activeTopic = null;
        if (sub != null) {
            try {
                sub.close();
            } catch (Exception e) {
                Descriptive.LOGGER.error("[EchoSync] Error closing topic subscription", e);
            }
        }
    }

    public void broadcastCustomName(CustomNameData data) {
        String topic = this.activeTopic;
        if (topic == null || data == null) return;
        if (this.channel.state() != ConnectionState.CONNECTED) return;
        sendPayload(topic, "custom_name", data);
    }

    public ConnectionState state() {
        return this.channel.state();
    }

    public String activeTopic() {
        return this.activeTopic;
    }

    private void onStateChange(ConnectionState state) {
        Descriptive.LOGGER.info("[EchoSync] Channel state transitioned to {}", state);
        if (state == ConnectionState.CONNECTED) {
            String topic = this.activeTopic;
            if (topic != null) {
                Minecraft client = Minecraft.getInstance();
                client.execute(() -> {
                    CustomNameData data = ClientNetworkHandler.buildLocalCustomNameData();
                    if (data != null && topic.equals(this.activeTopic)) {
                        sendPayload(topic, "join", data);
                    }
                });
            }
        } else if (state == ConnectionState.QUOTA_EXCEEDED) {
            Descriptive.LOGGER.warn("[EchoSync] Monthly packet quota exceeded for {}", Descriptive.ECHOSYNC_NAMESPACE);
        }
    }

    private void sendPayload(String topic, String type, CustomNameData data) {
        JsonObject msg = new JsonObject();
        msg.addProperty("type", type);
        msg.addProperty("color", data.color());
        msg.addProperty("bold", data.bold());
        msg.addProperty("italic", data.italic());
        msg.addProperty("underlined", data.underlined());
        msg.addProperty("strikethrough", data.strikethrough());
        msg.addProperty("animationEnabled", data.animationEnabled());

        JsonArray animArray = new JsonArray();
        for (String a : data.animationTypes()) {
            animArray.add(a);
        }
        msg.add("animationTypes", animArray);
        msg.addProperty("animationSpeed", data.animationSpeed());

        JsonArray gradArray = new JsonArray();
        for (int c : data.gradientColors()) {
            gradArray.add(c);
        }
        msg.add("gradientColors", gradArray);

        byte[] payload = GSON.toJson(msg).getBytes(StandardCharsets.UTF_8);
        this.channel.send(topic, payload).exceptionally(err -> {
            Descriptive.LOGGER.debug("[EchoSync] Failed to send packet on {}: {}", topic, err.getMessage());
            return null;
        });
    }

    private void onPacket(EchoPacket packet) {
        try {
            // Always use the Mojang-verified senderUuid stamped by the EchoSync relay
            UUID senderUuid = packet.senderUuid();
            if (senderUuid.equals(this.localPlayerUuid)) {
                return;
            }

            String json = new String(packet.payload(), StandardCharsets.UTF_8);
            JsonObject msg = GSON.fromJson(json, JsonObject.class);
            if (msg == null) return;

            String type = msg.has("type") ? msg.get("type").getAsString() : "custom_name";
            if ("custom_name".equals(type) || "join".equals(type)) {
                handleIncomingCustomName(senderUuid, msg);
                if ("join".equals(type)) {
                    Minecraft client = Minecraft.getInstance();
                    client.execute(() -> {
                        CustomNameData localData = ClientNetworkHandler.buildLocalCustomNameData();
                        if (localData != null) {
                            broadcastCustomName(localData);
                        }
                    });
                }
            }
        } catch (Exception e) {
            Descriptive.LOGGER.error("[EchoSync] Error processing incoming packet", e);
        }
    }

    private void handleIncomingCustomName(UUID senderUuid, JsonObject msg) {
        if (!msg.has("color")) return;

        int color = msg.get("color").getAsInt();
        boolean bold = msg.has("bold") && msg.get("bold").getAsBoolean();
        boolean italic = msg.has("italic") && msg.get("italic").getAsBoolean();
        boolean underlined = msg.has("underlined") && msg.get("underlined").getAsBoolean();
        boolean strikethrough = msg.has("strikethrough") && msg.get("strikethrough").getAsBoolean();

        List<String> animTypes = new ArrayList<>();
        float animSpeed = 1.0f;
        boolean animEnabled = false;
        List<Integer> gradColors = new ArrayList<>(List.of(0xFF0000, 0x0000FF));

        if (msg.has("animationEnabled")) {
            animEnabled = msg.get("animationEnabled").getAsBoolean();
            if (msg.has("animationTypes") && msg.get("animationTypes").isJsonArray()) {
                for (JsonElement e : msg.getAsJsonArray("animationTypes")) {
                    animTypes.add(e.getAsString());
                }
            }
            if (msg.has("animationSpeed")) {
                animSpeed = msg.get("animationSpeed").getAsFloat();
            }
        }

        if (msg.has("gradientColors") && msg.get("gradientColors").isJsonArray()) {
            gradColors = new ArrayList<>();
            for (JsonElement e : msg.getAsJsonArray("gradientColors")) {
                gradColors.add(e.getAsInt());
            }
        }

        CustomNameData data = CustomNameData.create(
                senderUuid,
                color,
                bold,
                italic,
                underlined,
                strikethrough,
                animTypes,
                animSpeed,
                animEnabled,
                gradColors
        );

        Minecraft client = Minecraft.getInstance();
        client.execute(() -> CustomNameCache.put(data));
    }
}
