package net.satisfy.harvestfall.core.network;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;

public record StatusSyncPayload(int entityId, byte status, int duration) implements CustomPacketPayload {
    public static final byte NONE = -1;
    public static final byte SHOCKED = 0;
    public static final byte BLIND = 1;
    public static final byte CONFUSED = 2;
    public static final byte DANCE = 3;
    public static final byte WAVE = 4;
    public static final byte CHEER = 5;
    public static final byte SIT = 6;
    public static final byte BOW = 7;
    public static final byte SHIVER = 8;
    public static final byte POINT = 9;
    public static final byte YAWN = 10;
    public static final byte BLOW_KISS = 11;
    public static final int COUNT = 12;
    public static final Type<StatusSyncPayload> TYPE = new Type<>(Harvestfall.identifier("status_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StatusSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StatusSyncPayload::entityId,
            ByteBufCodecs.BYTE, StatusSyncPayload::status,
            ByteBufCodecs.VAR_INT, StatusSyncPayload::duration,
            StatusSyncPayload::new);

    public static byte statusOf(Holder<MobEffect> effect) {
        if (effect.is(MobEffectRegistry.SHOCKED.getId())) {
            return SHOCKED;
        }
        if (effect.is(MobEffects.BLINDNESS)) {
            return BLIND;
        }
        if (effect.is(MobEffectRegistry.CONCUSSED.getId())) {
            return CONFUSED;
        }
        return NONE;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
