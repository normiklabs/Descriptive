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

import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import org.normik.descriptive.client.animation.AnimatedStyleMarker;
import org.normik.descriptive.client.animation.AnimationRenderer;
import org.normik.descriptive.client.animation.EffectSettings;
import org.normik.descriptive.client.animation.PlayerAnimationContext;
import org.normik.descriptive.client.animation.TransformedGlyphRenderable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public class TextRendererDrawerMixin {

    @Unique private EffectSettings descriptive$currentEffect = null;
    @Unique private UUID descriptive$currentPlayerUuid = null;
    @Unique private UUID descriptive$lastAnimatedPlayer = null;

    @Inject(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At("HEAD")
    )
    private void descriptive$beforeGlyphCreate(int index, Style style, BakedGlyph glyph,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (!AnimatedStyleMarker.shouldAnimate(style)) {
            descriptive$currentPlayerUuid = null;
            descriptive$lastAnimatedPlayer = null;
            descriptive$currentEffect = null;
            return;
        }

        UUID markerUuid = AnimatedStyleMarker.getPlayerForStyle(style);
        UUID playerUuid = markerUuid != null ? markerUuid : PlayerAnimationContext.getCurrentPlayer();
        if (playerUuid == null) {
            descriptive$currentPlayerUuid = null;
            descriptive$lastAnimatedPlayer = null;
            descriptive$currentEffect = null;
            return;
        }

        if (index == 0 || !playerUuid.equals(descriptive$lastAnimatedPlayer)) {
            AnimationRenderer.resetCharIndex();
        }
        descriptive$currentPlayerUuid = playerUuid;
        descriptive$lastAnimatedPlayer = playerUuid;

        if (!AnimationRenderer.shouldAnimate(playerUuid)) {
            descriptive$currentEffect = null;
            return;
        }

        int charIndex = AnimationRenderer.getCurrentCharIndex();
        descriptive$currentEffect = new EffectSettings(charIndex);
        AnimationRenderer.applyEffects(descriptive$currentEffect, playerUuid);
    }

    @Redirect(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;createGlyph(FFIILnet/minecraft/network/chat/Style;FF)Lnet/minecraft/client/gui/font/TextRenderable$Styled;")
    )
    private TextRenderable.Styled descriptive$redirectCreateGlyph(BakedGlyph glyph,
                                                                  float x, float y, int color, int shadowColor,
                                                                  Style style, float boldOffset, float shadowOffset) {
        if (descriptive$currentPlayerUuid == null || descriptive$currentEffect == null) {
            return glyph.createGlyph(x, y, color, shadowColor, style, boldOffset, shadowOffset);
        }

        AnimationRenderer.incrementCharIndex();

        EffectSettings effect = descriptive$currentEffect;
        if (effect.a <= 0.01f) {
            return null;
        }

        float glyphX = x + effect.offsetX;
        float glyphY = y + effect.offsetY;
        int glyphColor = descriptive$applyEffectColor(color, effect);
        int glyphShadowColor = descriptive$applyEffectAlpha(shadowColor, effect);

        TextRenderable.Styled baseGlyph = glyph.createGlyph(
                glyphX, glyphY, glyphColor, glyphShadowColor, style, boldOffset, shadowOffset
        );
        return descriptive$wrapGlyph(baseGlyph, effect);
    }

    @ModifyArg(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;",
                    ordinal = 0),
            index = 5)
    private int descriptive$modifyStrikeColor(int originalColor) {
        return descriptive$applyEffectColor(originalColor, descriptive$currentEffect);
    }

    @ModifyArg(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;",
                    ordinal = 0),
            index = 6)
    private int descriptive$modifyStrikeShadowColor(int originalShadowColor) {
        return descriptive$applyEffectAlpha(originalShadowColor, descriptive$currentEffect);
    }

    @ModifyArg(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;",
                    ordinal = 1),
            index = 5)
    private int descriptive$modifyUnderlineColor(int originalColor) {
        return descriptive$applyEffectColor(originalColor, descriptive$currentEffect);
    }

    @ModifyArg(
            method = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;",
                    ordinal = 1),
            index = 6)
    private int descriptive$modifyUnderlineShadowColor(int originalShadowColor) {
        return descriptive$applyEffectAlpha(originalShadowColor, descriptive$currentEffect);
    }

    @Unique
    private TextRenderable.Styled descriptive$wrapGlyph(TextRenderable.Styled glyph, EffectSettings effect) {
        if (glyph == null || effect == null || (effect.rotationRadians == 0.0f
                && effect.scaleX == 1.0f && effect.scaleY == 1.0f
                && effect.skewX == 0.0f && effect.skewY == 0.0f)) {
            return glyph;
        }
        return new TransformedGlyphRenderable(
                glyph,
                effect.rotationRadians,
                effect.pivotXFactor,
                effect.pivotYFactor,
                effect.scaleX,
                effect.scaleY,
                effect.skewX,
                effect.skewY
        );
    }

    @Unique
    private int descriptive$applyEffectColor(int originalColor, EffectSettings effect) {
        if (effect == null || descriptive$currentPlayerUuid == null) {
            return originalColor;
        }

        int r = Math.clamp((int) (effect.r * 255), 0, 255);
        int g = Math.clamp((int) (effect.g * 255), 0, 255);
        int b = Math.clamp((int) (effect.b * 255), 0, 255);
        int alpha = Math.clamp((int) (((originalColor >>> 24) & 0xFF) * effect.a), 0, 255);
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    @Unique
    private int descriptive$applyEffectAlpha(int originalColor, EffectSettings effect) {
        if (effect == null || descriptive$currentPlayerUuid == null) {
            return originalColor;
        }
        int alpha = Math.clamp((int) (((originalColor >>> 24) & 0xFF) * effect.a), 0, 255);
        return (alpha << 24) | (originalColor & 0x00FFFFFF);
    }
}
