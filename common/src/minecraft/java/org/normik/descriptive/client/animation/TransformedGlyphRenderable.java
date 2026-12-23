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

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.NonNull;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public class TransformedGlyphRenderable implements TextRenderable.Styled {

    private final TextRenderable.Styled delegate;
    private final float rotationRadians;
    private final float pivotXFactor;
    private final float pivotYFactor;
    private final float scaleX;
    private final float scaleY;
    private final float skewX;
    private final float skewY;

    public TransformedGlyphRenderable(TextRenderable.Styled delegate, float rotationRadians,
                                      float pivotXFactor, float pivotYFactor, float scaleX,
                                      float scaleY, float skewX, float skewY) {
        this.delegate = delegate;
        this.rotationRadians = rotationRadians;
        this.pivotXFactor = pivotXFactor;
        this.pivotYFactor = pivotYFactor;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.skewX = skewX;
        this.skewY = skewY;
    }

    @Override
    public void render(@NonNull Matrix4fc matrix, @NonNull VertexConsumer vertexConsumer, int light, boolean shadow) {
        if (rotationRadians == 0.0f && scaleX == 1.0f && scaleY == 1.0f
                && skewX == 0.0f && skewY == 0.0f) {
            delegate.render(matrix, vertexConsumer, light, shadow);
            return;
        }

        float pivotX = left() + (right() - left()) * pivotXFactor;
        float pivotY = top() + (bottom() - top()) * pivotYFactor;

        Matrix4f transformed = new Matrix4f(matrix)
                .translate(pivotX, pivotY, 0.0f)
                .rotateZ(rotationRadians)
                .scale(scaleX, scaleY, 1.0f)
                .mul(new Matrix4f().m10(skewX).m01(skewY))
                .translate(-pivotX, -pivotY, 0.0f);
        delegate.render(transformed, vertexConsumer, light, shadow);
    }

    @Override
    public @NonNull RenderType renderType(Font.@NonNull DisplayMode displayMode) {
        return delegate.renderType(displayMode);
    }

    @Override
    public @NonNull GpuTextureView textureView() {
        return delegate.textureView();
    }

    @Override
    public @NonNull RenderPipeline guiPipeline() {
        return delegate.guiPipeline();
    }

    @Override
    public float left() {
        return delegate.left();
    }

    @Override
    public float top() {
        return delegate.top();
    }

    @Override
    public float right() {
        return delegate.right();
    }

    @Override
    public float bottom() {
        return delegate.bottom();
    }

    @Override
    public @NonNull Style style() {
        return delegate.style();
    }

    @Override
    public float activeLeft() {
        return delegate.activeLeft();
    }

    @Override
    public float activeTop() {
        return delegate.activeTop();
    }

    @Override
    public float activeRight() {
        return delegate.activeRight();
    }

    @Override
    public float activeBottom() {
        return delegate.activeBottom();
    }
}
