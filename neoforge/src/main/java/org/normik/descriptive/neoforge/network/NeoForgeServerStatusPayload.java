package org.normik.descriptive.neoforge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.normik.descriptive.Descriptive;

public record NeoForgeServerStatusPayload(boolean enabled) implements CustomPacketPayload {
    public static final Type<NeoForgeServerStatusPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Descriptive.MOD_ID, "server_status"));
    public static final StreamCodec<RegistryFriendlyByteBuf, NeoForgeServerStatusPayload> CODEC =
            StreamCodec.of((buf, payload) -> buf.writeBoolean(payload.enabled()),
                    buf -> new NeoForgeServerStatusPayload(buf.readBoolean()));

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
