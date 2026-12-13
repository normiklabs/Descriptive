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

package org.normik.descriptive.neoforge;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.normik.descriptive.client.DescriptiveClient;
import org.normik.descriptive.client.ItemTooltipHandler;
import org.normik.descriptive.client.KeybindingHandler;
import org.normik.descriptive.client.command.DescriptiveCommand;
import org.normik.descriptive.client.network.ClientNetworkHandler;

@SuppressWarnings("unused")
public final class DescriptiveNeoForgeClient {

    private DescriptiveNeoForgeClient() {}

    public static void initialize(IEventBus modEventBus) {
        DescriptiveClient.initialize();

        modEventBus.addListener((RegisterKeyMappingsEvent event) -> {
            KeyMapping.Category category = new KeyMapping.Category(KeybindingHandler.CATEGORY_ID);
            event.registerCategory(category);
            event.register(KeybindingHandler.createKeyMapping(category));
        });

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post _) ->
                KeybindingHandler.onClientTick(Minecraft.getInstance())
        );

        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) ->
                DescriptiveCommand.register(event.getDispatcher())
        );

        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
                ItemTooltipHandler.onItemTooltip(event.getToolTip())
        );

        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> {
            String serverAddress = event.getConnection().getRemoteAddress().toString();
            ClientNetworkHandler.onClientJoin(serverAddress);
        });

        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut _) ->
                ClientNetworkHandler.onClientDisconnect()
        );
    }
}
