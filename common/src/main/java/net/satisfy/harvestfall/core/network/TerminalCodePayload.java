package net.satisfy.harvestfall.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record TerminalCodePayload(BlockPos pos, String code) implements CustomPacketPayload {
    public static final Type<TerminalCodePayload> TYPE = new Type<>(Harvestfall.identifier("terminal_code"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalCodePayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TerminalCodePayload::pos,
            ByteBufCodecs.stringUtf8(16), TerminalCodePayload::code,
            TerminalCodePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
