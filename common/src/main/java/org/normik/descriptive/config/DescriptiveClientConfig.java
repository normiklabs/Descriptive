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

package org.normik.descriptive.config;

import org.normik.descriptive.Descriptive;
import org.normik.descriptive.common.network.packet.CustomNameData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class DescriptiveClientConfig {

    private final Path configPath;
    private final Runnable customNameUpdater;

    private int color                        = 0xFFFFFF;
    private boolean bold                     = false;
    private boolean italic                   = false;
    private boolean underlined               = false;
    private boolean strikethrough            = false;
    private float animationSpeed             = 1.0f;
    private List<String> animationTypes      = new ArrayList<>();
    private List<Integer> gradientColors     = new ArrayList<>(List.of(0xFF0000, 0x0000FF));
    private Set<UUID> disabledPlayers        = new HashSet<>();

    public DescriptiveClientConfig(Path configPath, Runnable customNameUpdater) {
        this.configPath = configPath;
        this.customNameUpdater = customNameUpdater;
    }

    public void load() {
        if (!Files.exists(configPath)) { save(); return; }
        try {
            for (String raw : Files.readAllLines(configPath)) {
                String line = stripComment(raw).trim();
                if (!line.contains("=")) continue;

                String key   = line.substring(0, line.indexOf('=')).trim();
                String value = line.substring(line.indexOf('=') + 1).trim();

                switch (key) {
                    case "color"          -> color         = parseHex(value);
                    case "bold"           -> bold          = Boolean.parseBoolean(value);
                    case "italic"         -> italic        = Boolean.parseBoolean(value);
                    case "underlined"     -> underlined    = Boolean.parseBoolean(value);
                    case "strikethrough"  -> strikethrough = Boolean.parseBoolean(value);
                    case "animation_speed" -> animationSpeed = parseFloat(value);
                    case "animation_types" -> animationTypes = parseStringList(value);
                    case "gradient_colors" -> {
                        List<Integer> parsed = parseHexList(value);
                        gradientColors = parsed.size() >= 2 ? parsed : new ArrayList<>(List.of(0xFF0000, 0x0000FF));
                    }
                    case "disabled_players" -> disabledPlayers = parseUuidList(value);
                }
            }
        } catch (Exception e) {
            Descriptive.LOGGER.error("[Descriptive] Failed to load client config", e);
            save();
        }
    }

    public void save() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Name color as a hex value\n");
        sb.append("color = \"").append(String.format("#%06X", color & 0xFFFFFF)).append("\"\n\n");
        sb.append("# Gradient colors as hex values\n");
        sb.append("gradient_colors = ").append(toHexList(gradientColors)).append("\n\n");
        sb.append("# Text formatting\n");
        sb.append("bold          = ").append(bold).append("\n");
        sb.append("italic        = ").append(italic).append("\n");
        sb.append("underlined    = ").append(underlined).append("\n");
        sb.append("strikethrough = ").append(strikethrough).append("\n\n");
        sb.append("# Animation speed multiplier (0.1 - 5.0)\n");
        sb.append("animation_speed = ").append(animationSpeed).append("\n\n");
        sb.append("# Active animation types\n");
        sb.append("animation_types = ").append(toStringList(animationTypes)).append("\n\n");
        sb.append("# UUIDs of players whose Descriptive rendering is disabled\n");
        sb.append("disabled_players = ").append(toUuidList(disabledPlayers)).append("\n\n");
        sb.append("\n");

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, sb.toString());
            customNameUpdater.run();
        } catch (IOException e) {
            Descriptive.LOGGER.error("[Descriptive] Failed to save client config", e);
        }
    }

    private static String stripComment(String line) {
        int i = line.indexOf('#');
        if (i == -1) return line;
        boolean inQuote = false;
        for (int j = 0; j < line.length(); j++) {
            char c = line.charAt(j);
            if (c == '"') inQuote = !inQuote;
            if (c == '#' && !inQuote) return line.substring(0, j);
        }
        return line;
    }

    private static int parseHex(String value) {
        try { return Integer.parseUnsignedInt(value.replace("\"", "").replace("#", "").trim(), 16) & 0xFFFFFF; }
        catch (NumberFormatException e) { return 0xFFFFFF; }
    }

    private static float parseFloat(String value) {
        try {
            float parsed = Float.parseFloat(value.trim());
            return Float.isFinite(parsed)
                    ? Math.clamp(parsed, CustomNameData.MIN_ANIMATION_SPEED, CustomNameData.MAX_ANIMATION_SPEED)
                    : 1.0f;
        } catch (NumberFormatException e) {
            return 1.0f;
        }
    }

    private static List<String> parseStringList(String value) {
        List<String> result = new ArrayList<>();
        String inner = value.trim();
        if (!inner.startsWith("[") || !inner.endsWith("]")) return result;
        inner = inner.substring(1, inner.length() - 1).trim();
        if (inner.isEmpty()) return result;
        for (String part : inner.split(",")) {
            String s = part.trim().replace("\"", "");
            if (!s.isEmpty()) result.add(s);
        }
        return result;
    }

    private static List<Integer> parseHexList(String value) {
        List<Integer> result = new ArrayList<>();
        for (String part : parseStringList(value)) {
            try { result.add(Integer.parseUnsignedInt(part.replace("#", "").trim(), 16) & 0xFFFFFF); }
            catch (NumberFormatException ignored) {}
        }
        return result;
    }

    private static Set<UUID> parseUuidList(String value) {
        Set<UUID> result = new HashSet<>();
        for (String part : parseStringList(value)) {
            try { result.add(UUID.fromString(part.trim())); }
            catch (IllegalArgumentException ignored) {}
        }
        return result;
    }

    private static String toStringList(List<String> list) {
        return formatQuotedList(list);
    }

    private static String toHexList(List<Integer> list) {
        return formatQuotedList(list.stream().map(c -> String.format("#%06X", c & 0xFFFFFF)).toList());
    }

    private static String toUuidList(Set<UUID> set) {
        return formatQuotedList(set.stream().map(UUID::toString).sorted().toList());
    }

    private static String formatQuotedList(Collection<String> items) {
        if (items.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String item : items) {
            if (!first) sb.append(", ");
            sb.append('"').append(item).append('"');
            first = false;
        }
        return sb.append(']').toString();
    }

    public void setColorInternal(int color)                { this.color = color & 0xFFFFFF; }
    public void setBoldInternal(boolean bold)              { this.bold = bold; }
    public void setItalicInternal(boolean italic)          { this.italic = italic; }
    public void setUnderlinedInternal(boolean underlined)  { this.underlined = underlined; }
    public void setStrikethroughInternal(boolean st)       { this.strikethrough = st; }
    public void setAnimationTypesInternal(List<String> t)  { this.animationTypes = new ArrayList<>(t); }
    public void setAnimationSpeedInternal(float speed) {
        this.animationSpeed = Float.isFinite(speed)
                ? Math.clamp(speed, CustomNameData.MIN_ANIMATION_SPEED, CustomNameData.MAX_ANIMATION_SPEED)
                : 1.0f;
    }
    public void setGradientColorsInternal(List<Integer> c) {
        this.gradientColors = c.size() >= 2
                ? new ArrayList<>(c.stream().map(v -> v & 0xFFFFFF).toList())
                : new ArrayList<>(List.of(0xFF0000, 0x0000FF));
    }

    public int getColor()                    { return color; }
    public boolean isBold()                  { return bold; }
    public boolean isItalic()                { return italic; }
    public boolean isUnderlined()            { return underlined; }
    public boolean isStrikethrough()         { return strikethrough; }
    public float getAnimationSpeed()         { return animationSpeed; }
    public boolean isAnimationEnabled()      { return !animationTypes.isEmpty(); }
    public List<String> getAnimationTypes()  { return new ArrayList<>(animationTypes); }
    public List<Integer> getGradientColors() { return new ArrayList<>(gradientColors); }
    public boolean isPlayerDisabled(UUID uuid)          { return disabledPlayers.contains(uuid); }
    public Set<UUID> getDisabledPlayers()               { return new HashSet<>(disabledPlayers); }
    public void setDisabledPlayers(Set<UUID> disabled)  { this.disabledPlayers = new HashSet<>(disabled); }
}
