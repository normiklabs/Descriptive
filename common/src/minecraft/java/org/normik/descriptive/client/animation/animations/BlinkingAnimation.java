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

public final class BlinkingAnimation implements Animation {
    @Override
    public String getName() {
        return "Blinking";
    }

    @Override
    public void apply(EffectSettings s, float time, List<Integer> gradientColors) {
        float cycle = time % 1.0f;
        if (cycle < 0.0f) cycle += 1.0f;
        s.a = cycle < 0.6f ? 1.0f : 0.0f;
    }
}
