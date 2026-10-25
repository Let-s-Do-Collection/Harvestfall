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
    public static final double MIN_RADIUS = 260.0D;
    public static final double MAX_RADIUS = 315.0D;
    public static final double EDGE_WOBBLE = 0.22D;
    // tongues and bulges that only grow outwards from the round shape, plus a small outward fray so the edge isnt a clean curve
    public static final double TONGUE_REACH = 72.0D;
    public static final double EDGE_FRAY = 14.0D;
    public static final double EDGE_REACH = TONGUE_REACH + EDGE_FRAY;
    public static final double EDGE_FADE = 64.0D;
    // the terrain ramp sits fully inside the biome now: 0 at the biome edge, flat after TERRAIN_RAMP blocks inwards.
    // outside the biome vanilla terrain stays untouched
    public static final double TERRAIN_RAMP = 96.0D;
    public static final double OCEAN_MARGIN = 32.0D;
    public static final double COAST_MARGIN = 160.0D;
    // rivers run out at the biome entrance: riverFactor is 0 in the river and 1 on the bank after RIVER_BANK blocks,
    // and it fades to 1 over the first RIVER_FADE blocks inside the biome. so the river bed slowly fills up and the river
    // ends like a shallow inlet, deeper inside the region stays one continuous flat piece.
    // terrain, drying, water filling and roads all multiply with it
    public static final double RIVER_FADE = 48.0D;
    public static final int RIVER_BANK = 12;
    public static final int RIVER_GRID = 4;
    public static final int RIVER_SEARCH = 28;
    // one place that decides "can we build here": roads, fields, farms, yards, markers and gates all ask this.
    // only the flat part of the region (end of the ramp) and far enough from rivers, because the bank keeps vanilla terrain
    public static final double BUILD_FLAT = 0.95D;
    public static final double ROAD_FADE_START = 0.75D;
    public static final double BUILD_RIVER_MARGIN = 24.0D;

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
        return edgeDistance(blockX, blockZ) >= 0.0D;
    }

    public static double influence(int blockX, int blockZ) {
        return Mth.clamp(edgeDistance(blockX, blockZ) / EDGE_FADE, 0.0D, 1.0D);
    }

    public static double terrainInfluence(int blockX, int blockZ) {
        return Mth.clamp(edgeDistance(blockX, blockZ) / TERRAIN_RAMP, 0.0D, 1.0D);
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
        if (distance > MAX_RADIUS * (1.0D + EDGE_WOBBLE) + EDGE_REACH + EDGE_FADE) {
            return -Double.MAX_VALUE;
        }
        double angle = Math.atan2(dz, dx);
        double wobble = 0.0D;
        for (int octave = 1; octave <= 3; octave++) {
            double phase = unit(mix(region.seed() + 10 + octave)) * Math.PI * 2.0D;
            wobble += Math.sin(angle * (octave + 1) + phase) / octave;
        }
        double shape = 0.0D;
        double weight = 0.0D;
        int[] lobes = {5, 7, 11};
        for (int index = 0; index < lobes.length; index++) {
            double phase = unit(mix(region.seed() + 20 + index)) * Math.PI * 2.0D;
            double strength = 1.0D / (index + 1);
            shape += Math.sin(angle * lobes[index] + phase) * strength;
            weight += strength;
        }
        double tongue = Math.pow(Mth.clamp((shape / weight - 0.35D) / 0.65D, 0.0D, 1.0D), 2.0D) * TONGUE_REACH * (0.5D + unit(mix(region.seed() + 30)) * 0.5D);
        double fray = (fray(blockX, blockZ, region.seed()) + 1.0D) * 0.5D * EDGE_FRAY;
        return region.radius() * (1.0D + EDGE_WOBBLE * wobble / 1.83D) + tongue + fray - distance;
    }

    private static double fray(int blockX, int blockZ, long regionSeed) {
        double x = blockX / 40.0D;
        double z = blockZ / 40.0D;
        int x0 = Mth.floor(x);
        int z0 = Mth.floor(z);
        double sx = Mth.smoothstep(x - x0);
        double sz = Mth.smoothstep(z - z0);
        return Mth.lerp(sz, Mth.lerp(sx, frayCorner(x0, z0, regionSeed), frayCorner(x0 + 1, z0, regionSeed)), Mth.lerp(sx, frayCorner(x0, z0 + 1, regionSeed), frayCorner(x0 + 1, z0 + 1, regionSeed)));
    }

    private static double frayCorner(int x, int z, long regionSeed) {
        return unit(mix(regionSeed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL))) * 2.0D - 1.0D;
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
        double margin = MAX_RADIUS * (1.0D + EDGE_WOBBLE) + EDGE_REACH + EDGE_FADE;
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
        double coastReach = radius * (1.0D + EDGE_WOBBLE) + EDGE_REACH + COAST_MARGIN;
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

    public static boolean isBuildable(int blockX, int blockZ) {
        return terrainInfluence(blockX, blockZ) >= BUILD_FLAT && !nearRiver(blockX, blockZ);
    }

    // 0..1 for roads so they thin out towards the ramp instead of stopping in a hard line. still 0 near rivers
    public static double roadPresence(int blockX, int blockZ) {
        if (nearRiver(blockX, blockZ)) {
            return 0.0D;
        }
        return Mth.clamp((terrainInfluence(blockX, blockZ) - ROAD_FADE_START) / (BUILD_FLAT - ROAD_FADE_START), 0.0D, 1.0D);
    }

    private static boolean nearRiver(int blockX, int blockZ) {
        return edgeDistance(blockX, blockZ) < RIVER_FADE + BUILD_RIVER_MARGIN && riverDistance(blockX, blockZ) < BUILD_RIVER_MARGIN;
    }

    public static boolean keepsRiver(int blockX, int blockZ) {
        return edgeDistance(blockX, blockZ) < RIVER_FADE;
    }

    public static double riverFactor(int blockX, int blockZ) {
        double fade = Mth.clamp(edgeDistance(blockX, blockZ) / RIVER_FADE, 0.0D, 1.0D);
        if (fade >= 1.0D) {
            return 1.0D;
        }
        return Math.max(fade, Mth.clamp((riverDistance(blockX, blockZ) - RIVER_GRID) / RIVER_BANK, 0.0D, 1.0D));
    }

    // distance to the nearest river in blocks (capped at RIVER_SEARCH), bilinear on a 4 block grid.
    // the grid corners are cached per thread because terrain, drying and roads ask for every block
    public static double riverDistance(int blockX, int blockZ) {
        int x0 = Math.floorDiv(blockX, RIVER_GRID) * RIVER_GRID;
        int z0 = Math.floorDiv(blockZ, RIVER_GRID) * RIVER_GRID;
        double fx = (blockX - x0) / (double) RIVER_GRID;
        double fz = (blockZ - z0) / (double) RIVER_GRID;
        return Mth.lerp(fz, Mth.lerp(fx, riverCorner(x0, z0), riverCorner(x0 + RIVER_GRID, z0)), Mth.lerp(fx, riverCorner(x0, z0 + RIVER_GRID), riverCorner(x0 + RIVER_GRID, z0 + RIVER_GRID)));
    }

    private static final ThreadLocal<long[]> RIVER_KEYS = ThreadLocal.withInitial(() -> new long[4096]);
    private static final ThreadLocal<double[]> RIVER_VALUES = ThreadLocal.withInitial(() -> new double[4096]);

    private static double riverCorner(int blockX, int blockZ) {
        long key = (((long) blockX << 32) ^ (blockZ & 0xFFFFFFFFL)) * 31L + seed;
        int index = (int) (mix(key) & 4095);
        long[] keys = RIVER_KEYS.get();
        double[] values = RIVER_VALUES.get();
        if (keys[index] == key + 1) {
            return values[index];
        }
        double value = computeRiverCorner(blockX, blockZ);
        keys[index] = key + 1;
        values[index] = value;
        return value;
    }

    private static double computeRiverCorner(int blockX, int blockZ) {
        BiomeProbe current = probe;
        if (current == null) {
            return RIVER_SEARCH;
        }
        if (current.isRiver(blockX, blockZ)) {
            return 0.0D;
        }
        for (int distance = RIVER_GRID; distance <= RIVER_SEARCH; distance += RIVER_GRID) {
            for (int direction = 0; direction < 8; direction++) {
                double angle = direction * Math.PI / 4.0D;
                if (current.isRiver(blockX + (int) Math.round(Math.cos(angle) * distance), blockZ + (int) Math.round(Math.sin(angle) * distance))) {
                    return distance;
                }
            }
        }
        return RIVER_SEARCH;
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

        boolean isRiver(int blockX, int blockZ);
    }
}
