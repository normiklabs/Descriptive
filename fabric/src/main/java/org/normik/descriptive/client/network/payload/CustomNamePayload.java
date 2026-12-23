/*
 * Copyright 2026 The normik Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

package org.normik.descriptive.client.network.payload;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.common.network.CustomNamePayloadCodec;
import org.normik.descriptive.common.network.packet.CustomNameData;

/** Fabric/Minecraft transport adapter for the shared name style model. */
public record CustomNamePayload(CustomNameData data) implements CustomPacketPayload {
    public static final Type<CustomNamePayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Descriptive.MOD_ID, "sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CustomNamePayload> CODEC =
            CustomNamePayloadCodec.CODEC.map(CustomNamePayload::new, CustomNamePayload::data);

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
    }
}
