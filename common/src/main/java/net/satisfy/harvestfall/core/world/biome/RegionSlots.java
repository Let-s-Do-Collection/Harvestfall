package net.satisfy.harvestfall.core.world.biome;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RegionSlots {
    private static final Map<Long, List<BlockPos>> CACHE = new ConcurrentHashMap<>();
    private static final int CACHE_SIZE = 1024;
    private static final int ATTEMPTS = 128;
    private static final double SPREAD = 0.8D;

    private RegionSlots() {
    }

    public static List<BlockPos> slots(int x, int z, long salt, int minCount, int maxCount, int spacing, Site site) {
        double[] region = HarvestfallRegions.regionCenter(x, z);
        if (region == null) {
            return List.of();
        }
        BlockPos center = BlockPos.containing(region[0], 0.0D, region[1]);
        if (CACHE.size() >= CACHE_SIZE) {
            CACHE.clear();
        }
        return CACHE.computeIfAbsent(center.asLong() ^ salt, key -> find(center, salt, minCount, maxCount, spacing, site));
    }

    public static boolean inChunk(BlockPos slot, int chunkX, int chunkZ) {
        return (slot.getX() & ~15) == chunkX && (slot.getZ() & ~15) == chunkZ;
    }

    private static List<BlockPos> find(BlockPos center, long salt, int minCount, int maxCount, int spacing, Site site) {
        RandomSource random = RandomSource.create(HarvestfallRoadLayer.hash2D(center.getX(), center.getZ()) ^ salt);
        int count = minCount + random.nextInt(maxCount - minCount + 1);
        List<BlockPos> slots = new ArrayList<>();
        for (int attempt = 0; attempt < ATTEMPTS && slots.size() < count; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(random.nextDouble()) * HarvestfallRegions.MIN_RADIUS * SPREAD;
            BlockPos slot = new BlockPos(center.getX() + (int) Math.round(Math.cos(angle) * distance), 0, center.getZ() + (int) Math.round(Math.sin(angle) * distance));
            if (site.test(slot.getX(), slot.getZ()) && slots.stream().allMatch(other -> other.distSqr(slot) >= (double) spacing * spacing)) {
                slots.add(slot);
            }
        }
        return List.copyOf(slots);
    }

    @FunctionalInterface
    public interface Site {
        boolean test(int x, int z);
    }
}
