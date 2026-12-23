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

import net.minecraft.util.Mth;
import org.normik.descriptive.client.animation.Animation;
import org.normik.descriptive.client.animation.EffectSettings;

import java.util.List;

public final class TurbulenceAnimation implements Animation {
    @Override
    public String getName() {
        return "Turbulence";
    }

    @Override
    public void apply(EffectSettings s, float time, List<Integer> gradientColors) {
        float t = time * 2.0f;
        s.offsetX += Mth.sin(t * 1.7f + s.index * 0.31f) * 1.5f;
        s.offsetY += Mth.sin(t * 2.3f + s.index * 0.27f) * 1.5f;
    }
}
