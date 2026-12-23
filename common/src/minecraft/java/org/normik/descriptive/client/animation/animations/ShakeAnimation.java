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
import java.util.Random;

public final class ShakeAnimation implements Animation {
    @Override
    public String getName() {
        return "Shake";
    }

    @Override
    public void apply(EffectSettings s, float time, List<Integer> gradientColors) {
        int tick = Mth.floor(time * 22.0f + s.index * 0.37f);
        Random random = new Random(0x9E3779B97F4A7C15L + (long) s.index * 31L + tick * 17L);
        float amplitude = 1.6f;
        s.offsetX += (random.nextFloat() - 0.5f) * amplitude;
        s.offsetY += (random.nextFloat() - 0.5f) * amplitude;
    }
}
