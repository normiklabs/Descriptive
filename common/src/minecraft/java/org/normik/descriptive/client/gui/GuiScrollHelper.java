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

package org.normik.descriptive.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared scrollbar rendering and scroll delta helpers for Descriptive configuration screens. */
final class GuiScrollHelper {
    private static final int SCROLL_STEP_PX = 18;

    private GuiScrollHelper() {}

    static int applyScroll(int currentOffset, double verticalAmount, int maxScroll) {
        if (maxScroll <= 0) return 0;
        int delta = verticalAmount > 0 ? SCROLL_STEP_PX : verticalAmount < 0 ? -SCROLL_STEP_PX : 0;
        return Math.clamp(currentOffset - delta, 0, maxScroll);
    }

    static void drawScrollbar(GuiGraphicsExtractor graphics, int right, int top, int bottom,
                              int scrollOffset, int contentHeight, int maxScroll) {
        if (maxScroll <= 0) return;
        int trackH = bottom - top;
        int thumbH = Math.max(16, trackH * trackH / Math.max(trackH, contentHeight));
        int thumbY = top + scrollOffset * (trackH - thumbH) / maxScroll;
        int x = right + 5;
        graphics.fill(x, top, x + 2, bottom, 0x33000000);
        graphics.fill(x, thumbY, x + 2, thumbY + thumbH, 0x99FFFFFF);
    }
}
