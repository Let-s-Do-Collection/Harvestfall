package net.satisfy.harvestfall.client;

import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.network.StaggeredSyncPayload;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;

public class StaggeredClientState {
    private static final Int2LongOpenHashMap END_TIMES = new Int2LongOpenHashMap();

    public static void clear() {
        END_TIMES.clear();
    }

    public static void handle(StaggeredSyncPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (payload.duration() <= 0) {
            END_TIMES.remove(payload.entityId());
        } else {
            END_TIMES.put(payload.entityId(), minecraft.level.getGameTime() + payload.duration());
        }
    }

    public static int remainingTicks(Player player) {
        if (player == Minecraft.getInstance().player) {
            MobEffectInstance effect = player.getEffect(MobEffectRegistry.holder(MobEffectRegistry.STAGGERED));
            if (effect == null) {
                return 0;
            }
            return effect.isInfiniteDuration() ? Integer.MAX_VALUE : effect.getDuration();
        }
        if (!END_TIMES.containsKey(player.getId())) {
            return 0;
        }
        long remaining = END_TIMES.get(player.getId()) - player.level().getGameTime();
        if (remaining <= 0) {
            END_TIMES.remove(player.getId());
            return 0;
        }
        return (int) Math.min(remaining, Integer.MAX_VALUE);
    }
}
