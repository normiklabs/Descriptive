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

package org.normik.descriptive.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.gui.DescriptiveConfigScreen;

@SuppressWarnings("unused")
public class KeybindingHandler {

    public static final Identifier CATEGORY_ID = Identifier.fromNamespaceAndPath(Descriptive.MOD_ID, "key_category");
    private static KeyMapping configKeyBinding;

    public static KeyMapping createKeyMapping(KeyMapping.Category category) {
        configKeyBinding = new KeyMapping(
                "key.descriptive.config",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_U,
                category
        );
        return configKeyBinding;
    }

    public static void onClientTick(Minecraft client) {
        if (configKeyBinding == null) return;
        while (configKeyBinding.consumeClick()) {
            if (client.gui.screen() == null) {
                client.gui.setScreen(new DescriptiveConfigScreen(null));
            }
        }
    }
}
