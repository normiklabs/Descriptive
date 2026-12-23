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

package org.normik.descriptive.common.network;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.NonNull;
import org.normik.descriptive.common.network.packet.CustomNameData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Shared Minecraft buffer codec for {@link CustomNameData}, reused by Fabric and NeoForge payloads. */
public final class CustomNamePayloadCodec {
    private CustomNamePayloadCodec() {}

    public static final StreamCodec<RegistryFriendlyByteBuf, CustomNameData> CODEC = new StreamCodec<>() {
        @Override
        public @NonNull CustomNameData decode(@NonNull RegistryFriendlyByteBuf buf) {
            int version = buf.readVarInt();
            if (version < 1 || version > CustomNameData.CURRENT_PROTOCOL_VERSION) {
                throw new DecoderException("Unsupported Descriptive protocol version: " + version);
            }
            UUID uuid = buf.readUUID();
            int color = buf.readInt();
            boolean bold = buf.readBoolean();
            boolean italic = buf.readBoolean();
            boolean underlined = buf.readBoolean();
            boolean strikethrough = buf.readBoolean();
            boolean animationEnabled = false;
            float animationSpeed = 1.0f;
            List<String> animationTypes = new ArrayList<>();
            List<Integer> gradientColors = new ArrayList<>(List.of(0xFF0000, 0x0000FF));
            if (version >= 2) {
                animationEnabled = buf.readBoolean();
                int count = readBoundedCount(buf, "animationTypes");
                for (int i = 0; i < count; i++) animationTypes.add(buf.readUtf());
                animationSpeed = buf.readFloat();
            }
            if (version == CustomNameData.CURRENT_PROTOCOL_VERSION) {
                int count = readBoundedCount(buf, "gradientColors");
                gradientColors = new ArrayList<>(count);
                for (int i = 0; i < count; i++) gradientColors.add(buf.readInt());
            }
            return new CustomNameData(version, uuid, color, bold, italic, underlined,
                    strikethrough, animationTypes, animationSpeed, animationEnabled, gradientColors);
        }

        @Override
        public void encode(@NonNull RegistryFriendlyByteBuf buf, @NonNull CustomNameData data) {
            buf.writeVarInt(data.protocolVersion());
            buf.writeUUID(data.playerUuid());
            buf.writeInt(data.color());
            buf.writeBoolean(data.bold());
            buf.writeBoolean(data.italic());
            buf.writeBoolean(data.underlined());
            buf.writeBoolean(data.strikethrough());
            buf.writeBoolean(data.animationEnabled());
            buf.writeVarInt(data.animationTypes().size());
            for (String type : data.animationTypes()) buf.writeUtf(type);
            buf.writeFloat(data.animationSpeed());
            buf.writeVarInt(data.gradientColors().size());
            for (int color : data.gradientColors()) buf.writeInt(color);
        }

        private static int readBoundedCount(RegistryFriendlyByteBuf buf, String fieldName) {
            int count = buf.readVarInt();
            if (count < 0 || count > CustomNameData.MAX_LIST_SIZE) {
                throw new DecoderException("Invalid " + fieldName + " count: " + count);
            }
            return count;
        }
    };
}
