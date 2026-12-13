package net.satisfy.harvestfall.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record PlaceSyncPayload(String place) implements CustomPacketPayload {
    public static final Type<PlaceSyncPayload> TYPE = new Type<>(Harvestfall.identifier("place_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlaceSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, PlaceSyncPayload::place,
            PlaceSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
