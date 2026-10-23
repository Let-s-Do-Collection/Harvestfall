package net.satisfy.harvestfall.core.world;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.DensityFunction;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class HarvestfallRegions {
    public static final int CELL_SIZE = 2048;
    public static final double REGION_CHANCE = 0.7D;
    public static final double MIN_TEMPERATURE = -0.15D;
    public static final double MAX_TEMPERATURE = 0.55D;
    public static final double MAX_HUMIDITY = -0.1D;
    public static final double MIN_CONTINENTALNESS = 0.03D;
    public static final double MIN_EROSION = -0.22D;
    public static final double MIN_RADIUS = 320.0D;
    public static final double MAX_RADIUS = 480.0D;
    public static final double EDGE_WOBBLE = 0.22D;
    public static final double EDGE_FADE = 64.0D;
    public static final double TERRAIN_INNER = 32.0D;
    public static final double TERRAIN_OUTER = 160.0D;

    private static volatile long seed;
    private static volatile Holder<Biome> biome;
    private static volatile Climate climate;
    private static final Map<Long, Boolean> SUITABLE_CELLS = new ConcurrentHashMap<>();

    private HarvestfallRegions() {
    }

    public static void setSeed(long worldSeed) {
        seed = worldSeed;
        climate = null;
        SUITABLE_CELLS.clear();
    }

    public static long seed() {
        return seed;
    }

    public static void setClimate(DensityFunction temperature, DensityFunction humidity, DensityFunction continentalness, DensityFunction erosion) {
        climate = new Climate(temperature, humidity, continentalness, erosion);
        SUITABLE_CELLS.clear();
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
        long cellSeed = mix(seed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xC2B2AE3D27D4EB4FL));
        if (unit(cellSeed) >= REGION_CHANCE) {
            return -Double.MAX_VALUE;
        }
        double radius = Mth.lerp(unit(mix(cellSeed + 1)), MIN_RADIUS, MAX_RADIUS);
        double margin = MAX_RADIUS * (1.0D + EDGE_WOBBLE) + EDGE_FADE;
        double span = CELL_SIZE - (margin * 2.0D);
        double centerX = (double) cellX * CELL_SIZE + margin + unit(mix(cellSeed + 2)) * span;
        double centerZ = (double) cellZ * CELL_SIZE + margin + unit(mix(cellSeed + 3)) * span;

        double dx = blockX - centerX;
        double dz = blockZ - centerZ;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > MAX_RADIUS * (1.0D + EDGE_WOBBLE) + TERRAIN_OUTER) {
            return -Double.MAX_VALUE;
        }

        if (!suitable(cellX, cellZ, (int) centerX, (int) centerZ)) {
            return -Double.MAX_VALUE;
        }

        double angle = Math.atan2(dz, dx);
        double wobble = 0.0D;
        for (int octave = 1; octave <= 3; octave++) {
            double phase = unit(mix(cellSeed + 10 + octave)) * Math.PI * 2.0D;
            wobble += Math.sin(angle * (octave + 1) + phase) / octave;
        }
        return radius * (1.0D + EDGE_WOBBLE * wobble / 1.83D) - distance;
    }

    private static boolean suitable(int cellX, int cellZ, int centerX, int centerZ) {
        Climate current = climate;
        if (current == null) {
            return true;
        }
        return SUITABLE_CELLS.computeIfAbsent(((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL), key -> current.suitable(centerX, centerZ));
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

    private record Climate(DensityFunction temperature, DensityFunction humidity, DensityFunction continentalness, DensityFunction erosion) {
        private static final int SPREAD = 128;

        boolean suitable(int centerX, int centerZ) {
            double temperatureSum = 0.0D;
            double humiditySum = 0.0D;
            double continentalnessSum = 0.0D;
            double erosionSum = 0.0D;
            int samples = 0;
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    DensityFunction.SinglePointContext point = new DensityFunction.SinglePointContext(centerX + offsetX * SPREAD, 0, centerZ + offsetZ * SPREAD);
                    temperatureSum += temperature.compute(point);
                    humiditySum += humidity.compute(point);
                    continentalnessSum += continentalness.compute(point);
                    erosionSum += erosion.compute(point);
                    samples++;
                }
            }
            double temperatureValue = temperatureSum / samples;
            return temperatureValue >= MIN_TEMPERATURE && temperatureValue <= MAX_TEMPERATURE
                    && humiditySum / samples <= MAX_HUMIDITY
                    && continentalnessSum / samples >= MIN_CONTINENTALNESS
                    && erosionSum / samples >= MIN_EROSION;
        }
    }
}
