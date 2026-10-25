package net.satisfy.harvestfall.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record ShockedSyncPayload(int entityId, int duration) implements CustomPacketPayload {
    public static final Type<ShockedSyncPayload> TYPE = new Type<>(Harvestfall.identifier("shocked_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShockedSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ShockedSyncPayload::entityId,
            ByteBufCodecs.VAR_INT, ShockedSyncPayload::duration,
            ShockedSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
