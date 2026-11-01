package net.satisfy.harvestfall.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record MineSyncPayload(boolean inside) implements CustomPacketPayload {
    public static final Type<MineSyncPayload> TYPE = new Type<>(Harvestfall.identifier("mine_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MineSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, MineSyncPayload::inside,
            MineSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
