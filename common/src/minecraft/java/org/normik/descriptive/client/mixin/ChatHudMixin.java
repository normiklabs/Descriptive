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

package org.normik.descriptive.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.client.animation.PlayerAnimationContext;
import org.normik.descriptive.common.util.PlayerNameReplacer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatComponent.class)
public class ChatHudMixin {

    @Shadow @Final private Minecraft minecraft;

    @ModifyVariable(
            method = {
                "addPlayerMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
                "addClientSystemMessage(Lnet/minecraft/network/chat/Component;)V",
                "addServerSystemMessage(Lnet/minecraft/network/chat/Component;)V"
            },
            at = @At("HEAD"),
            argsOnly = true,
            name = "message"
    )
    private Component modifyMessage(Component message) {
        if (minecraft.level == null || message == null) return message;
        try {
            return descriptive$processMessage(message);
        } catch (Exception e) {
            Descriptive.LOGGER.error("[ChatHud] Error processing message", e);
            PlayerAnimationContext.clear();
            return message;
        }
    }

    @Unique
    private Component descriptive$processMessage(Component text) {
        if (text == null) return null;
        ComponentContents content = text.getContents();
        if (content instanceof TranslatableContents translatableContent) {
            return descriptive$processTranslatableText(text, translatableContent);
        }
        return descriptive$processRegularText(text);
    }

    @Unique
    private Component descriptive$processTranslatableText(Component original, TranslatableContents translatable) {
        Object[] args = translatable.getArgs();
        Object[] newArgs = new Object[args.length];
        boolean modified = false;

        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof Component argText) {
                Component processedArg = descriptive$processMessage(argText);
                if (processedArg != argText) modified = true;
                newArgs[i] = processedArg;
            } else {
                newArgs[i] = arg;
            }
        }

        if (modified) {
            MutableComponent result = MutableComponent.create(
                    new TranslatableContents(translatable.getKey(), translatable.getFallback(), newArgs)
            );
            result.setStyle(original.getStyle());
            for (Component sibling : original.getSiblings()) result.append(descriptive$processMessage(sibling));
            return result;
        }

        if (!original.getSiblings().isEmpty()) {
            boolean anySiblingChanged = false;
            MutableComponent result = MutableComponent.create(translatable).setStyle(original.getStyle());
            for (Component sibling : original.getSiblings()) {
                Component processed = descriptive$processMessage(sibling);
                if (processed != sibling) anySiblingChanged = true;
                result.append(processed);
            }
            return anySiblingChanged ? result : original;
        }

        return original;
    }

    @Unique
    private Component descriptive$processRegularText(Component text) {
        MutableComponent headOnly = MutableComponent.create(text.getContents()).setStyle(text.getStyle());
        Component processedHead = PlayerNameReplacer.replaceInComponent(headOnly);

        if (text.getSiblings().isEmpty()) {
            return processedHead != headOnly ? processedHead : text;
        }

        boolean changed = processedHead != headOnly;
        MutableComponent result = processedHead.copy();
        for (Component sibling : text.getSiblings()) {
            Component processedSibling = descriptive$processMessage(sibling);
            if (processedSibling != sibling) changed = true;
            result.append(processedSibling);
        }
        return changed ? result : text;
    }
}
