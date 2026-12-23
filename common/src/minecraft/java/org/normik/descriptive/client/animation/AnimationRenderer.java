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

package org.normik.descriptive.client.animation;

import org.normik.descriptive.client.DescriptiveClient;
import org.normik.descriptive.client.network.CustomNameCache;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.config.DescriptiveClientConfig;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.UUID;

public class AnimationRenderer {

    private static final ThreadLocal<Integer> CHAR_INDEX = ThreadLocal.withInitial(() -> 0);

    public static void resetCharIndex() { CHAR_INDEX.set(0); }

    public static int getCurrentCharIndex() { return CHAR_INDEX.get(); }

    public static void incrementCharIndex() {
        CHAR_INDEX.set(CHAR_INDEX.get() + 1);
    }

    public static void applyEffects(EffectSettings settings, UUID playerUuid) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        List<String> activeAnimations;
        float speed;
        int baseColor;
        List<Integer> gradientColors;

        if (client.player.getUUID().equals(playerUuid)) {
            DescriptiveClientConfig config = DescriptiveClient.getInstance().getConfig();
            activeAnimations = config.getAnimationTypes();
            speed            = config.getAnimationSpeed();
            baseColor        = config.getColor();
            gradientColors   = config.getGradientColors();
        } else {
            CustomNameData data = CustomNameCache.get(playerUuid);
            if (data == null || !data.animationEnabled()) return;
            activeAnimations = data.animationTypes();
            speed            = data.animationSpeed();
            baseColor        = data.color();
            gradientColors   = data.gradientColors();
        }

        if (activeAnimations.isEmpty()) return;

        int effectiveBase = baseColor;
        if (activeAnimations.contains("gradient") && !gradientColors.isEmpty())
            effectiveBase = gradientColors.getFirst();

        settings.r = ((effectiveBase >> 16) & 0xFF) / 255.0f;
        settings.g = ((effectiveBase >>  8) & 0xFF) / 255.0f;
        settings.b = ( effectiveBase        & 0xFF) / 255.0f;

        long rawMillis = client.level.getGameTime() * 50L
                + (long) (client.getDeltaTracker().getGameTimeDeltaPartialTick(false) * 50f);
        long millis = rawMillis % 100000L;
        float time  = millis * 0.001f * speed;

        for (String animType : activeAnimations) {
            AnimationRegistry.get(animType).apply(settings, time, gradientColors);
        }
    }

    public static boolean shouldAnimate(UUID playerUuid) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return false;
        if (client.player.getUUID().equals(playerUuid))
            return DescriptiveClient.getInstance().getConfig().isAnimationEnabled();
        CustomNameData data = CustomNameCache.get(playerUuid);
        return data != null && data.animationEnabled() && !data.animationTypes().isEmpty();
    }
}
