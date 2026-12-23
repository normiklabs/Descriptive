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

package org.normik.descriptive.common.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import org.normik.descriptive.client.animation.AnimatedStyleMarker;

public class TextReplacer {

    public static Component replaceText(Component original, String target, Component replacement) {
        if (original == null || target == null || target.isEmpty()) return original;
        if (!original.getString().contains(target)) return original;

        Style originalStyle = original.getStyle();
        ComponentContents content = original.getContents();

        if (!AnimatedStyleMarker.shouldAnimate(originalStyle)
                && content instanceof PlainTextContents plainContent) {
            String text = plainContent.text();
            if (findExactMatch(text, target, 0) != -1) {
                MutableComponent result = replaceInString(text, target, replacement, originalStyle);
                for (Component sibling : original.getSiblings())
                    result.append(replaceText(sibling, target, replacement));
                return result;
            }
        }

        if (original.getSiblings().isEmpty()) return original;

        boolean anySiblingChanged = false;
        MutableComponent result = MutableComponent.create(content).setStyle(originalStyle);
        for (Component sibling : original.getSiblings()) {
            Component replaced = replaceText(sibling, target, replacement);
            if (replaced != sibling) anySiblingChanged = true;
            result.append(replaced);
        }
        return anySiblingChanged ? result : original;
    }

    public static int findExactMatch(String text, String target, int fromIndex) {
        int maxStart = text.length() - target.length();
        int idx = Math.max(0, fromIndex);
        while (idx <= maxStart) {
            int found = text.indexOf(target, idx);
            if (found == -1) return -1;
            int afterIdx = found + target.length();
            if (isWordBoundary(text, found - 1) && isWordBoundary(text, afterIdx)) return found;
            idx = found + 1;
        }
        return -1;
    }

    private static boolean isWordBoundary(String text, int index) {
        if (index < 0 || index >= text.length()) return true;
        char c = text.charAt(index);
        return !Character.isLetterOrDigit(c) && c != '_';
    }

    private static MutableComponent replaceInString(String text, String target, Component replacement, Style surroundingStyle) {
        MutableComponent result = Component.empty();
        int lastIndex = 0;
        int index;

        while ((index = findExactMatch(text, target, lastIndex)) != -1) {
            if (index > lastIndex)
                result.append(Component.literal(text.substring(lastIndex, index)).setStyle(surroundingStyle));

            MutableComponent replacementCopy = replacement.copy();
            Style replacementStyle = replacementCopy.getStyle();
            Style mergedStyle = replacementStyle;

            if (surroundingStyle.getClickEvent() != null)
                mergedStyle = mergedStyle.withClickEvent(surroundingStyle.getClickEvent());
            if (surroundingStyle.getHoverEvent() != null)
                mergedStyle = mergedStyle.withHoverEvent(surroundingStyle.getHoverEvent());

            if (AnimatedStyleMarker.shouldAnimate(replacementStyle)) {
                var playerUuid = AnimatedStyleMarker.getPlayerForStyle(replacementStyle);
                if (playerUuid != null) mergedStyle = AnimatedStyleMarker.mark(mergedStyle, playerUuid);
            }

            replacementCopy.setStyle(mergedStyle);
            result.append(replacementCopy);
            lastIndex = index + target.length();
        }

        if (lastIndex < text.length())
            result.append(Component.literal(text.substring(lastIndex)).setStyle(surroundingStyle));

        return result;
    }
}
