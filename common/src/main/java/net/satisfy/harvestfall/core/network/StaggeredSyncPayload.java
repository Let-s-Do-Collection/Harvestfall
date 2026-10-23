package net.satisfy.harvestfall.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record StaggeredSyncPayload(int entityId, int duration) implements CustomPacketPayload {
    public static final Type<StaggeredSyncPayload> TYPE = new Type<>(Harvestfall.identifier("staggered_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaggeredSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StaggeredSyncPayload::entityId,
            ByteBufCodecs.VAR_INT, StaggeredSyncPayload::duration,
            StaggeredSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
