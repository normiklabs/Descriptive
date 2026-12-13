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

package org.normik.descriptive.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.normik.descriptive.client.DescriptiveClient;
import org.normik.descriptive.client.ItemTooltipHandler;
import org.normik.descriptive.client.KeybindingHandler;
import org.normik.descriptive.client.command.DescriptiveCommand;
import org.normik.descriptive.client.network.ClientNetworkHandler;
import org.normik.descriptive.common.network.packet.CustomNameData;
import org.normik.descriptive.common.network.packet.ServerStatusPayload;
import org.normik.descriptive.platform.DescriptivePlatform;

@SuppressWarnings("unused")
public final class DescriptiveFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        DescriptivePlatform.initialize(new FabricDescriptivePlatform());
        DescriptiveFabric.registerPayloads();
        DescriptiveFabric.registerServerNetworking();
        DescriptiveClient.initialize();

        ClientPlayNetworking.registerGlobalReceiver(
                CustomNameData.TYPE,
                (payload, _) -> ClientNetworkHandler.onReceiveCustomNameData(payload)
        );

        ClientPlayNetworking.registerGlobalReceiver(
                ServerStatusPayload.TYPE,
                (payload, _) -> ClientNetworkHandler.onReceiveServerStatus(payload)
        );

        ClientPlayConnectionEvents.JOIN.register((handler, _, _) -> {
            String serverAddress = handler.getConnection().getRemoteAddress().toString();
            ClientNetworkHandler.onClientJoin(serverAddress);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> ClientNetworkHandler.onClientDisconnect());

        KeyMapping.Category category = KeyMapping.Category.register(KeybindingHandler.CATEGORY_ID);
        KeyMappingHelper.registerKeyMapping(KeybindingHandler.createKeyMapping(category));
        ClientTickEvents.END_CLIENT_TICK.register(KeybindingHandler::onClientTick);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> DescriptiveCommand.register(dispatcher));

        ItemTooltipCallback.EVENT.register((_, _, _, lines) -> ItemTooltipHandler.onItemTooltip(lines));
    }
}
