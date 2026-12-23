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

package org.normik.descriptive.client.animation.animations;

import org.normik.descriptive.client.animation.Animation;
import org.normik.descriptive.client.animation.EffectSettings;

import java.util.List;

public final class GradientAnimation implements Animation {
    @Override
    public String getName() {
        return "Gradient";
    }

    @Override
    public void apply(EffectSettings s, float time, List<Integer> gradientColors) {
        if (gradientColors == null || gradientColors.size() < 2) return;
        float t = Math.min(s.index / 16.0f, 1.0f);
        int c1 = gradientColors.get(0);
        int c2 = gradientColors.get(1);
        int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        s.r = (r1 + (r2 - r1) * t) / 255.0f;
        s.g = (g1 + (g2 - g1) * t) / 255.0f;
        s.b = (b1 + (b2 - b1) * t) / 255.0f;
    }
}
