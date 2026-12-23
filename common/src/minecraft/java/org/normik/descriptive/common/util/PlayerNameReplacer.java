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

package org.normik.descriptive.common.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.Nullable;
import org.normik.descriptive.client.animation.AnimatedStyleMarker;
import org.normik.descriptive.client.animation.PlayerAnimationContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Shared utilities for discovering known players and styling their names inside Components or plain strings. */
public final class PlayerNameReplacer {
    private PlayerNameReplacer() {}

    public record KnownPlayer(UUID uuid, String name) {}

    public static List<KnownPlayer> getKnownPlayers(Minecraft client) {
        if (client.level == null) return List.of();
        Map<UUID, String> players = new LinkedHashMap<>();

        for (var player : client.level.players()) {
            String name = player.getName().getString();
            if (!name.isEmpty()) players.put(player.getUUID(), name);
        }

        var connection = client.getConnection();
        if (connection != null) {
            for (PlayerInfo info : connection.getOnlinePlayers()) {
                String name = info.getProfile().name();
                if (!name.isEmpty()) players.putIfAbsent(info.getProfile().id(), name);
            }
        }

        List<KnownPlayer> sorted = new ArrayList<>(players.size());
        players.forEach((uuid, name) -> sorted.add(new KnownPlayer(uuid, name)));
        sorted.sort(Comparator.comparingInt((KnownPlayer p) -> p.name().length()).reversed());
        return sorted;
    }

    public static @Nullable UUID findPlayerUuid(Minecraft client, String exactName) {
        if (exactName == null || exactName.isEmpty()) return null;
        for (KnownPlayer player : getKnownPlayers(client)) {
            if (exactName.equals(player.name())) return player.uuid();
        }
        return null;
    }

    public static Component replaceInComponent(@Nullable Component text) {
        if (text == null) return null;
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) return text;

        String raw = text.getString();
        if (raw.isEmpty()) return text;

        Component result = text;
        try {
            for (KnownPlayer player : getKnownPlayers(client)) {
                if (raw.contains(player.name())) {
                    PlayerAnimationContext.setCurrentPlayer(player.uuid());
                    Component customName = NameBuilder.buildCustomName(player.uuid(), player.name());
                    if (!customName.getStyle().equals(Style.EMPTY)) {
                        result = TextReplacer.replaceText(result, player.name(), customName);
                    }
                }
            }
        } catch (Exception ignored) {
            PlayerAnimationContext.clear();
            return text;
        }
        return result;
    }

    public static boolean containsAnimatedMarker(@Nullable Component text) {
        if (text == null) return false;
        return text.visit((style, ignored) ->
                        AnimatedStyleMarker.shouldAnimate(style)
                                ? Optional.of(true)
                                : Optional.empty(),
                false,
                text.getStyle()
        ).orElse(false);
    }

    public static @Nullable Component formatPlainString(String string, boolean stripBold) {
        if (string == null || string.isEmpty()) return null;
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) return null;

        String bestName = null;
        UUID bestUuid = null;
        int bestIdx = -1;

        for (KnownPlayer player : getKnownPlayers(client)) {
            int idx = TextReplacer.findExactMatch(string, player.name(), 0);
            if (idx == -1) continue;
            if (bestName == null
                    || player.name().length() > bestName.length()
                    || (player.name().length() == bestName.length() && idx < bestIdx)) {
                bestName = player.name();
                bestUuid = player.uuid();
                bestIdx = idx;
            }
        }

        if (bestName == null) return null;

        PlayerAnimationContext.setCurrentPlayer(bestUuid);
        Component customName = NameBuilder.buildCustomName(bestUuid, bestName);

        if (customName.getString().equals(bestName) && customName.getStyle().equals(Style.EMPTY)) {
            return null;
        }

        if (stripBold && customName.getStyle().isBold()) {
            Style strippedStyle = customName.getStyle().withBold(false);
            customName = Component.literal(customName.getString()).setStyle(strippedStyle);
        }

        String before = string.substring(0, bestIdx);
        String after = string.substring(bestIdx + bestName.length());

        MutableComponent result = Component.literal(before);
        result.append(customName);
        result.append(Component.literal(after));
        return result;
    }
}
