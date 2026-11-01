package net.satisfy.harvestfall.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record SpotlightAimPayload() implements CustomPacketPayload {
    public static final SpotlightAimPayload INSTANCE = new SpotlightAimPayload();
    public static final Type<SpotlightAimPayload> TYPE = new Type<>(Harvestfall.identifier("spotlight_aim"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpotlightAimPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
