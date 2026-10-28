package net.satisfy.harvestfall.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.network.StatusSyncPayload;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;

public class StatusClientState {
    private static final float FADE_IN = 5.0F;
    private static final float FADE_OUT = 10.0F;
    @SuppressWarnings("unchecked")
    private static final Int2ObjectOpenHashMap<long[]>[] TIMES = new Int2ObjectOpenHashMap[StatusSyncPayload.COUNT];

    static {
        for (int i = 0; i < TIMES.length; i++) {
            TIMES[i] = new Int2ObjectOpenHashMap<>();
        }
    }

    public static void clear() {
        for (Int2ObjectOpenHashMap<long[]> times : TIMES) {
            times.clear();
        }
    }

    public static void handle(StatusSyncPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || payload.status() < 0 || payload.status() >= StatusSyncPayload.COUNT) {
            return;
        }
        Int2ObjectOpenHashMap<long[]> times = TIMES[payload.status()];
        long now = minecraft.level.getGameTime();
        long[] previous = times.get(payload.entityId());
        boolean emote = payload.status() >= StatusSyncPayload.DANCE;
        if (payload.duration() <= 0) {
            if (emote && previous != null && previous[1] > now) {
                previous[1] = Math.min(previous[1], now + (long) FADE_OUT);
            } else {
                times.remove(payload.entityId());
            }
            return;
        }
        long start = !emote && previous != null && previous[1] > now ? previous[0] : now;
        times.put(payload.entityId(), new long[]{start, now + payload.duration()});
    }

    public static float strength(LivingEntity entity, byte status, float partialTick) {
        if (status < StatusSyncPayload.DANCE && entity instanceof Player player && player == Minecraft.getInstance().player) {
            MobEffectInstance effect = player.getEffect(effect(status));
            if (effect == null) {
                return 0.0F;
            }
            return effect.isInfiniteDuration() ? 1.0F : Mth.clamp((effect.getDuration() - partialTick) / FADE_OUT, 0.0F, 1.0F);
        }
        if (status == StatusSyncPayload.SHOCKED && entity instanceof Player player) {
            return Mth.clamp(ShockedClientState.remainingTicks(player) / FADE_OUT, 0.0F, 1.0F);
        }
        Int2ObjectOpenHashMap<long[]> times = TIMES[status];
        long[] window = times.get(entity.getId());
        if (window == null) {
            return 0.0F;
        }
        long now = entity.level().getGameTime();
        if (now >= window[1]) {
            times.remove(entity.getId());
            return 0.0F;
        }
        float in = (now - window[0] + partialTick) / FADE_IN;
        float out = (window[1] - now - partialTick) / FADE_OUT;
        return Mth.clamp(Math.min(in, out), 0.0F, 1.0F);
    }

    public static float elapsed(LivingEntity entity, byte status, float partialTick) {
        long[] window = TIMES[status].get(entity.getId());
        return window == null ? 0.0F : entity.level().getGameTime() - window[0] + partialTick;
    }

    private static Holder<MobEffect> effect(byte status) {
        return switch (status) {
            case StatusSyncPayload.SHOCKED -> MobEffectRegistry.holder(MobEffectRegistry.SHOCKED);
            case StatusSyncPayload.BLIND -> MobEffects.BLINDNESS;
            default -> MobEffectRegistry.holder(MobEffectRegistry.CONCUSSED);
        };
    }
}
