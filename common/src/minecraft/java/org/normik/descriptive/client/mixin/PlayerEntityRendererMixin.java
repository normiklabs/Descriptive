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

package org.normik.descriptive.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Avatar;
import org.normik.descriptive.client.animation.PlayerAnimationContext;
import org.normik.descriptive.client.network.CustomNameCache;
import org.normik.descriptive.common.util.NameBuilder;
import org.normik.descriptive.common.util.TextReplacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(AvatarRenderer.class)
public class PlayerEntityRendererMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("RETURN")
    )
    private void afterUpdateRenderState(Avatar player,
                                        AvatarRenderState state,
                                        float tickDelta,
                                        CallbackInfo ci) {
        if (state.nameTag == null) return;
        try {
            UUID playerUuid = player.getUUID();
            Minecraft client = Minecraft.getInstance();
            boolean isLocalPlayer = client.player != null && client.player.getUUID().equals(playerUuid);
            if (!isLocalPlayer && !CustomNameCache.has(playerUuid)) return;

            String playerName = player.getName().getString();
            PlayerAnimationContext.setCurrentPlayer(playerUuid);
            Component customName = NameBuilder.buildCustomName(playerUuid, playerName);
            if (!customName.getStyle().equals(Style.EMPTY)) {
                state.nameTag = TextReplacer.replaceText(state.nameTag, playerName, customName);
            }
        } catch (Exception ignored) {
            PlayerAnimationContext.clear();
        }
    }
}
