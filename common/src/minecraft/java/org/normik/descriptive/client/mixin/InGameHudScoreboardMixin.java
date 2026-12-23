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

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.jspecify.annotations.Nullable;
import org.normik.descriptive.common.util.PlayerNameReplacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTeam.class)
public class InGameHudScoreboardMixin {

    @Inject(
            method = "formatNameForTeam(Lnet/minecraft/world/scores/Team;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void descriptive$modifyDecoratedName(@Nullable Team team, Component name,
                                                        CallbackInfoReturnable<MutableComponent> cir) {
        if (PlayerNameReplacer.containsAnimatedMarker(name)) return;

        MutableComponent decorated = cir.getReturnValue();
        if (decorated == null) return;

        Component replaced = PlayerNameReplacer.replaceInComponent(decorated);
        if (replaced != decorated) {
            cir.setReturnValue(replaced instanceof MutableComponent mutable ? mutable : replaced.copy());
        }
    }
}
