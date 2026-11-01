package net.satisfy.harvestfall.core.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class AmbushAlarm {
    private static final Map<Level, Map<BoundingBox, Long>> ACTIVE = new WeakHashMap<>();

    private AmbushAlarm() {
    }

    public static void start(Level level, BoundingBox room, long until) {
        ACTIVE.computeIfAbsent(level, key -> new HashMap<>()).put(room, until);
    }

    public static boolean isActive(Level level, BlockPos pos) {
        Map<BoundingBox, Long> alarms = ACTIVE.get(level);
        if (alarms == null) {
            return false;
        }
        long now = level.getGameTime();
        alarms.values().removeIf(until -> until < now);
        for (BoundingBox room : alarms.keySet()) {
            if (room.isInside(pos)) {
                return true;
            }
        }
        return false;
    }
}
