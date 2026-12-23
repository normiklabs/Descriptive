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

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.normik.descriptive.client.animation.PlayerAnimationContext;
import org.normik.descriptive.common.util.NameBuilder;
import org.normik.descriptive.common.util.TextReplacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(PlayerTabOverlay.class)
public class PlayerListHudMixin {

    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void onGetPlayerName(PlayerInfo entry, CallbackInfoReturnable<Component> cir) {
        Component original = cir.getReturnValue();
        if (original == null) return;
        try {
            UUID playerUuid = entry.getProfile().id();
            String originalName = entry.getProfile().name();

            PlayerAnimationContext.setCurrentPlayer(playerUuid);
            Component customName = NameBuilder.buildCustomName(playerUuid, originalName);
            if (!customName.getStyle().equals(Style.EMPTY)) {
                Component replaced = TextReplacer.replaceText(original, originalName, customName);
                if (replaced != original) cir.setReturnValue(replaced);
            }
        } catch (Exception e) {
            PlayerAnimationContext.clear();
        }
    }
}
