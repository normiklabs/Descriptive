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

public final class BounceAnimation implements Animation {
    @Override
    public String getName() {
        return "Bounce";
    }

    @Override
    public void apply(EffectSettings s, float time, List<Integer> gradientColors) {
        float t = (time - s.index * 0.2f) % 1.0f;
        if (t < 0) t += 1.0f;
        float off = 0.0f;
        if (t < 0.2f) {
            off = Mth.sin((t / 0.2f) * (float) (Math.PI / 2.0));
        } else if (t < 0.8f) {
            float bt = (t - 0.2f) / 0.6f;
            if (bt < 1.0f / 2.75f) {
                off = 7.5625f * bt * bt;
            } else if (bt < 2.0f / 2.75f) {
                bt -= 1.5f / 2.75f;
                off = 7.5625f * bt * bt + 0.75f;
            } else if (bt < 2.5f / 2.75f) {
                bt -= 2.25f / 2.75f;
                off = 7.5625f * bt * bt + 0.9375f;
            } else {
                bt -= 2.625f / 2.75f;
                off = 7.5625f * bt * bt + 0.984375f;
            }
            off = 1.0f - off;
        }
        s.offsetY -= off * 4.0f;
    }
}
