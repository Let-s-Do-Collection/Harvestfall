package net.satisfy.harvestfall.core.world.biome;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// yeah this is all static. works fine for one overworld per server, a second overworld-like dimension would share these regions.
// we place round regions ourselves instead of using climate params, because climate params give you random blobs everywhere.
public final class HarvestfallRegions {
    // world is split into 2048x2048 cells, max one region per cell. lower this if regions feel too rare
    public static final int CELL_SIZE = 2048;
    public static final double REGION_CHANCE = 0.7D;
    public static final double PROBE_REACH = 0.7D;
    public static final int PROBE_MATCHES = 5;
    public static final int PLACEMENT_ATTEMPTS = 64;
    public static final int COAST_RINGS = 3;
    public static final int COAST_POINTS = 16;
    public static final int PROBE_POINTS = 8;
    public static final double MIN_RADIUS = 320.0D;
    public static final double MAX_RADIUS = 480.0D;
    public static final double EDGE_WOBBLE = 0.22D;
    public static final double EDGE_FADE = 64.0D;
    public static final double TERRAIN_INNER = 32.0D;
    public static final double TERRAIN_OUTER = 160.0D;

    private static volatile long seed;
    private static volatile Holder<Biome> biome;
    private static volatile BiomeProbe probe;
    private static final Map<Long, Region> REGIONS = new ConcurrentHashMap<>();

    private HarvestfallRegions() {
    }

    public static void setSeed(long worldSeed) {
        seed = worldSeed;
        REGIONS.clear();
    }

    public static void setProbe(BiomeProbe biomeProbe) {
        probe = biomeProbe;
        REGIONS.clear();
    }

    public static void setBiome(Holder<Biome> holder) {
        biome = holder;
    }

    public static Holder<Biome> biome() {
        return biome;
    }

    public static boolean isInside(int blockX, int blockZ) {
        return influence(blockX, blockZ) >= 0.5D;
    }

    public static double influence(int blockX, int blockZ) {
        return Mth.clamp(edgeDistance(blockX, blockZ) / EDGE_FADE + 0.5D, 0.0D, 1.0D);
    }

    public static double terrainInfluence(int blockX, int blockZ) {
        return Mth.clamp((edgeDistance(blockX, blockZ) + TERRAIN_OUTER) / (TERRAIN_INNER + TERRAIN_OUTER), 0.0D, 1.0D);
    }

    public static double edgeDistance(int blockX, int blockZ) {
        int cellX = Math.floorDiv(blockX, CELL_SIZE);
        int cellZ = Math.floorDiv(blockZ, CELL_SIZE);
        double best = -Double.MAX_VALUE;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                best = Math.max(best, cellEdgeDistance(cellX + offsetX, cellZ + offsetZ, blockX, blockZ));
            }
        }
        return best;
    }

    private static double cellEdgeDistance(int cellX, int cellZ, int blockX, int blockZ) {
        Region region = region(cellX, cellZ);
        if (region == null) {
            return -Double.MAX_VALUE;
        }
        double dx = blockX - region.centerX();
        double dz = blockZ - region.centerZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > MAX_RADIUS * (1.0D + EDGE_WOBBLE) + TERRAIN_OUTER) {
            return -Double.MAX_VALUE;
        }
        double angle = Math.atan2(dz, dx);
        double wobble = 0.0D;
        for (int octave = 1; octave <= 3; octave++) {
            double phase = unit(mix(region.seed() + 10 + octave)) * Math.PI * 2.0D;
            wobble += Math.sin(angle * (octave + 1) + phase) / octave;
        }
        return region.radius() * (1.0D + EDGE_WOBBLE * wobble / 1.83D) - distance;
    }

    public static double[] regionCenter(int blockX, int blockZ) {
        int cellX = Math.floorDiv(blockX, CELL_SIZE);
        int cellZ = Math.floorDiv(blockZ, CELL_SIZE);
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                Region region = region(cellX + offsetX, cellZ + offsetZ);
                if (region != null && cellEdgeDistance(cellX + offsetX, cellZ + offsetZ, blockX, blockZ) > 0.0D) {
                    return new double[]{region.centerX(), region.centerZ()};
                }
            }
        }
        return null;
    }

    private static Region region(int cellX, int cellZ) {
        BiomeProbe current = probe;
        if (current == null) {
            return null;
        }
        Region region = REGIONS.computeIfAbsent(((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL), key -> findRegion(current, cellX, cellZ));
        return region == Region.NONE ? null : region;
    }

    private static Region findRegion(BiomeProbe current, int cellX, int cellZ) {
        long cellSeed = mix(seed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xC2B2AE3D27D4EB4FL));
        if (unit(cellSeed) >= REGION_CHANCE) {
            return Region.NONE;
        }
        double margin = MAX_RADIUS * (1.0D + EDGE_WOBBLE) + EDGE_FADE;
        double span = CELL_SIZE - (margin * 2.0D);
        for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS; attempt++) {
            long attemptSeed = mix(cellSeed + attempt * 0x632BE59BD9B4E019L);
            double radius = Mth.lerp(unit(mix(attemptSeed + 1)), MIN_RADIUS, MAX_RADIUS);
            double centerX = (double) cellX * CELL_SIZE + margin + unit(mix(attemptSeed + 2)) * span;
            double centerZ = (double) cellZ * CELL_SIZE + margin + unit(mix(attemptSeed + 3)) * span;
            if (fits(current, centerX, centerZ, radius)) {
                return new Region(centerX, centerZ, radius, attemptSeed);
            }
        }
        return Region.NONE;
    }

    // only accept a spot if the vanilla biome there is plains/savanna and there is no coast nearby, otherwise the flat terrain looks really weird next to oceans
    private static boolean fits(BiomeProbe current, double centerX, double centerZ, double radius) {
        if (!current.isSuitable((int) Math.floor(centerX), (int) Math.floor(centerZ))) {
            return false;
        }
        int matches = 0;
        for (int point = 0; point < PROBE_POINTS; point++) {
            double angle = point * Math.PI * 2.0D / PROBE_POINTS;
            int x = (int) Math.floor(centerX + Math.cos(angle) * radius * PROBE_REACH);
            int z = (int) Math.floor(centerZ + Math.sin(angle) * radius * PROBE_REACH);
            if (current.isSuitable(x, z)) {
                matches++;
            }
        }
        if (matches < PROBE_MATCHES) {
            return false;
        }
        double coastReach = radius * (1.0D + EDGE_WOBBLE) + TERRAIN_OUTER;
        for (int ring = 1; ring <= COAST_RINGS; ring++) {
            double reach = coastReach * ring / COAST_RINGS;
            for (int point = 0; point < COAST_POINTS; point++) {
                double angle = (point + ring * 0.5D) * Math.PI * 2.0D / COAST_POINTS;
                if (current.isCoast((int) Math.floor(centerX + Math.cos(angle) * reach), (int) Math.floor(centerZ + Math.sin(angle) * reach))) {
                    return false;
                }
            }
        }
        return true;
    }

    public static long hash(int x, int z, long salt) {
        return mix(seed ^ salt ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL));
    }

    private static double unit(long value) {
        return (value >>> 11) * 0x1.0p-53;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 33)) * 0xFF51AFD7ED558CCDL;
        value = (value ^ (value >>> 33)) * 0xC4CEB9FE1A85EC53L;
        return value ^ (value >>> 33);
    }

    private record Region(double centerX, double centerZ, double radius, long seed) {
        private static final Region NONE = new Region(0.0D, 0.0D, 0.0D, 0L);
    }

    public interface BiomeProbe {
        boolean isSuitable(int blockX, int blockZ);

        boolean isCoast(int blockX, int blockZ);
    }
}
