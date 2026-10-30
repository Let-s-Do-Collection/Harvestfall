package net.satisfy.harvestfall.core.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class TransformerField {
    public static final int FALLOFF = 15;
    public static final int ALARM_RANGE = 3;
    private static final Map<Level, Map<BlockPos, Integer>> ACTIVE = new WeakHashMap<>();
    private static final Map<Level, Set<BlockPos>> ALARMS = new WeakHashMap<>();
    private static boolean suppressed;

    private TransformerField() {
    }

    public static void set(Level level, BlockPos pos, int range) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        if (range > 0) {
            ACTIVE.computeIfAbsent(level, key -> new HashMap<>()).put(pos.immutable(), range);
            return;
        }
        Map<BlockPos, Integer> sources = ACTIVE.get(level);
        if (sources != null) {
            sources.remove(pos);
            if (sources.isEmpty()) {
                ACTIVE.remove(level);
            }
        }
    }

    public static int strengthAt(Object level, BlockPos pos) {
        if (suppressed || ACTIVE.isEmpty()) {
            return 0;
        }
        Map<BlockPos, Integer> sources = ACTIVE.get(level);
        if (sources == null) {
            return 0;
        }
        int best = 0;
        for (Map.Entry<BlockPos, Integer> source : sources.entrySet()) {
            int reach = source.getValue() + FALLOFF;
            double distSqr = source.getKey().distSqr(pos);
            if (distSqr >= (double) reach * reach) {
                continue;
            }
            int strength = strength(Math.sqrt(distSqr), source.getValue());
            if (strength > best) {
                best = strength;
                if (best == 15) {
                    break;
                }
            }
        }
        return best;
    }

    public static int strength(double distance, int range) {
        if (distance <= range) {
            return 15;
        }
        return Math.max(0, 15 - (int) Math.ceil(distance - range));
    }

    public static void setAlarm(Level level, BlockPos pos, boolean alarm) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        if (alarm) {
            ALARMS.computeIfAbsent(level, key -> new HashSet<>()).add(pos.immutable());
            return;
        }
        Set<BlockPos> alarms = ALARMS.get(level);
        if (alarms != null) {
            alarms.remove(pos);
            if (alarms.isEmpty()) {
                ALARMS.remove(level);
            }
        }
    }

    public static boolean isAlarmNear(Level level, BlockPos pos) {
        Set<BlockPos> alarms = ALARMS.get(level);
        if (alarms == null) {
            return false;
        }
        for (BlockPos alarm : alarms) {
            if (alarm.closerThan(pos, ALARM_RANGE + 0.5D)) {
                return true;
            }
        }
        return false;
    }

    public static void suppress(boolean suppress) {
        suppressed = suppress;
    }

    public static boolean hasInput(Level level, BlockPos pos) {
        suppressed = true;
        try {
            return level.hasNeighborSignal(pos);
        } finally {
            suppressed = false;
        }
    }

    public static void notifyArea(Level level, BlockPos center, Block source, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int radiusSqr = radius * radius;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z > radiusSqr) {
                        continue;
                    }
                    cursor.set(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(cursor);
                    if (!state.isAir()) {
                        level.neighborChanged(cursor.immutable(), source, center);
                    }
                }
            }
        }
    }
}
