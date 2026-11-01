package net.satisfy.harvestfall.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.harvestfall.Harvestfall;

public record ScreenNoticePayload(Component message, int duration) implements CustomPacketPayload {
    public static final Type<ScreenNoticePayload> TYPE = new Type<>(Harvestfall.identifier("screen_notice"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ScreenNoticePayload> CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, ScreenNoticePayload::message,
            ByteBufCodecs.VAR_INT, ScreenNoticePayload::duration,
            ScreenNoticePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
