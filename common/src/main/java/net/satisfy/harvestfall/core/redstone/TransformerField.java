package net.satisfy.harvestfall.core.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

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
    private static final ThreadLocal<int[]> SUPPRESSED = ThreadLocal.withInitial(() -> new int[1]);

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
        if (ACTIVE.isEmpty() || SUPPRESSED.get()[0] > 0) {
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
        SUPPRESSED.get()[0] += suppress ? 1 : -1;
    }

    public static boolean hasInput(Level level, BlockPos pos) {
        suppress(true);
        try {
            return level.hasNeighborSignal(pos);
        } finally {
            suppress(false);
        }
    }

    public static void notifyArea(Level level, BlockPos center, Block source, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int radiusSqr = radius * radius;
        int minSectionY = SectionPos.blockToSectionCoord(Math.max(level.getMinBuildHeight(), center.getY() - radius));
        int maxSectionY = SectionPos.blockToSectionCoord(Math.min(level.getMaxBuildHeight() - 1, center.getY() + radius));
        for (int chunkX = SectionPos.blockToSectionCoord(center.getX() - radius); chunkX <= SectionPos.blockToSectionCoord(center.getX() + radius); chunkX++) {
            for (int chunkZ = SectionPos.blockToSectionCoord(center.getZ() - radius); chunkZ <= SectionPos.blockToSectionCoord(center.getZ() + radius); chunkZ++) {
                if (!(level.getChunkSource().getChunkNow(chunkX, chunkZ) instanceof LevelChunk chunk)) {
                    continue;
                }
                for (int sectionY = minSectionY; sectionY <= maxSectionY; sectionY++) {
                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY));
                    if (section.hasOnlyAir()) {
                        continue;
                    }
                    for (int y = 0; y < 16; y++) {
                        int dy = SectionPos.sectionToBlockCoord(sectionY) + y - center.getY();
                        for (int x = 0; x < 16; x++) {
                            int dx = SectionPos.sectionToBlockCoord(chunkX) + x - center.getX();
                            for (int z = 0; z < 16; z++) {
                                int dz = SectionPos.sectionToBlockCoord(chunkZ) + z - center.getZ();
                                if (dx * dx + dy * dy + dz * dz > radiusSqr) {
                                    continue;
                                }
                                BlockState state = section.getBlockState(x, y, z);
                                if (!state.isAir()) {
                                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                                    level.neighborChanged(cursor.immutable(), source, center);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
