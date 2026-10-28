package net.satisfy.harvestfall.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record TerminalResultPayload(boolean granted) implements CustomPacketPayload {
    public static final Type<TerminalResultPayload> TYPE = new Type<>(Harvestfall.identifier("terminal_result"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalResultPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, TerminalResultPayload::granted,
            TerminalResultPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
