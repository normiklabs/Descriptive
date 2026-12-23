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

package org.normik.descriptive.common.network.packet;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Platform-independent representation of a player's Descriptive name style. */
public record CustomNameData(
        int protocolVersion,
        UUID playerUuid,
        int color,
        boolean bold,
        boolean italic,
        boolean underlined,
        boolean strikethrough,
        List<String> animationTypes,
        float animationSpeed,
        boolean animationEnabled,
        List<Integer> gradientColors
) {
    public static final int CURRENT_PROTOCOL_VERSION = 3;
    public static final String CHANNEL = "descriptive:sync";
    public static final int MAX_LIST_SIZE = 64;
    public static final float MIN_ANIMATION_SPEED = 0.1f;
    public static final float MAX_ANIMATION_SPEED = 5.0f;
    private static final int MAX_STRING_BYTES = 32767;

    public CustomNameData {
        color = color & 0xFFFFFF;
        animationSpeed = Float.isFinite(animationSpeed)
                ? Math.clamp(animationSpeed, MIN_ANIMATION_SPEED, MAX_ANIMATION_SPEED)
                : 1.0f;
        animationTypes = List.copyOf(animationTypes);
        gradientColors = gradientColors.stream().map(c -> c & 0xFFFFFF).toList();
    }

    public static CustomNameData create(UUID playerUuid, int color, boolean bold,
                                        boolean italic, boolean underlined,
                                        boolean strikethrough, List<String> animationTypes,
                                        float animationSpeed, boolean animationEnabled,
                                        List<Integer> gradientColors) {
        return new CustomNameData(CURRENT_PROTOCOL_VERSION, playerUuid, color, bold, italic,
                underlined, strikethrough, animationTypes, animationSpeed,
                animationEnabled, gradientColors);
    }

    /** Encodes the shared wire format used by Paper plugin messaging. */
    public byte[] encode() {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            writeVarInt(out, protocolVersion);
            out.writeLong(playerUuid.getMostSignificantBits());
            out.writeLong(playerUuid.getLeastSignificantBits());
            out.writeInt(color);
            out.writeBoolean(bold);
            out.writeBoolean(italic);
            out.writeBoolean(underlined);
            out.writeBoolean(strikethrough);
            out.writeBoolean(animationEnabled);
            writeVarInt(out, animationTypes.size());
            for (String type : animationTypes) writeString(out, type);
            out.writeFloat(animationSpeed);
            writeVarInt(out, gradientColors.size());
            for (int gradientColor : gradientColors) out.writeInt(gradientColor);
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to encode Descriptive name data", e);
        }
    }

    public static CustomNameData decode(byte[] bytes) {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
            int version = readVarInt(in);
            if (version < 2 || version > CURRENT_PROTOCOL_VERSION) return null;

            UUID uuid = new UUID(in.readLong(), in.readLong());
            int color = in.readInt();
            boolean bold = in.readBoolean();
            boolean italic = in.readBoolean();
            boolean underlined = in.readBoolean();
            boolean strikethrough = in.readBoolean();
            boolean animationEnabled = in.readBoolean();
            int animationCount = readCount(in);
            List<String> animationTypes = new ArrayList<>(animationCount);
            for (int i = 0; i < animationCount; i++) animationTypes.add(readString(in));
            float animationSpeed = in.readFloat();
            if (!Float.isFinite(animationSpeed)) return null;
            List<Integer> gradientColors = new ArrayList<>(List.of(0xFF0000, 0x0000FF));
            if (version == CURRENT_PROTOCOL_VERSION) {
                int gradientCount = readCount(in);
                gradientColors = new ArrayList<>(gradientCount);
                for (int i = 0; i < gradientCount; i++) gradientColors.add(in.readInt());
            }
            if (in.available() != 0) return null;
            return new CustomNameData(version, uuid, color, bold, italic, underlined,
                    strikethrough, animationTypes, animationSpeed, animationEnabled, gradientColors);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    private static String readString(DataInputStream in) throws IOException {
        int length = readVarInt(in);
        if (length < 0 || length > MAX_STRING_BYTES) throw new IOException("Invalid string length");
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static int readCount(DataInputStream in) throws IOException {
        int count = readVarInt(in);
        if (count < 0 || count > MAX_LIST_SIZE) throw new IOException("Invalid list size");
        return count;
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & 0xFFFFFF80) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value & 0x7F);
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int value = 0;
        int position = 0;
        byte currentByte;
        do {
            currentByte = in.readByte();
            value |= (currentByte & 0x7F) << position;
            position += 7;
            if (position >= 32) throw new IOException("VarInt too big");
        } while ((currentByte & 0x80) != 0);
        return value;
    }
}
