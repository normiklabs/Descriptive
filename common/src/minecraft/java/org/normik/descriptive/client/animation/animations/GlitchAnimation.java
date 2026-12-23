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
import java.util.Random;

public final class GlitchAnimation implements Animation {
    @Override
    public String getName() {
        return "Glitch";
    }

    @Override
    public void apply(EffectSettings s, float time, List<Integer> gradientColors) {
        double phase = time * 25.0;
        int pulse = (int) phase % 3;
        Random r = new Random(s.index + (long) (phase * 1000.0));
        r.nextFloat();
        if (pulse == 1 && r.nextFloat() < 0.015f) {
            s.offsetX += (r.nextFloat() - 0.5f) * 8.0f;
            s.offsetY += (r.nextFloat() - 0.5f) * 4.0f;
        }
        if (r.nextFloat() < 0.003f) {
            float b = r.nextFloat() < 0.3f ? 0.0f : 0.3f;
            s.r *= b;
            s.g *= b;
            s.b *= b;
        }
        Random r2 = new Random((long) (phase * 2.0) * 1000L * 12345L);
        if (r2.nextFloat() < 0.08f) {
            float off = 0.75f + r2.nextFloat() * 0.75f;
            if (r2.nextBoolean()) off = -off;
            s.offsetX += off;
            if (r2.nextBoolean()) s.r = Math.min(1.0f, s.r + 0.5f);
            else s.b = Math.min(1.0f, s.b + 0.5f);
        }
    }
}
