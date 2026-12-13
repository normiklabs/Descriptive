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

package org.normik.descriptive.platform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;
import java.util.Objects;

public interface DescriptivePlatform {

    Path getConfigDir();

    boolean canSendToServer(CustomPacketPayload.Type<?> type);

    void sendToServer(CustomPacketPayload payload);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    final class Holder {
        private static volatile DescriptivePlatform instance;

        private Holder() {}
    }

    static void initialize(DescriptivePlatform platform) {
        Holder.instance = Objects.requireNonNull(platform, "platform must not be null");
    }

    static DescriptivePlatform get() {
        DescriptivePlatform current = Holder.instance;
        if (current == null) {
            throw new IllegalStateException("DescriptivePlatform not initialized");
        }
        return current;
    }
}
