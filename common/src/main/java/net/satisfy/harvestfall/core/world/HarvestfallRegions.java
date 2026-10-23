package net.satisfy.harvestfall.core.world;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;

public final class HarvestfallRegions {
    public static final int CELL_SIZE = 2048;
    public static final double REGION_CHANCE = 0.45D;
    public static final double MIN_RADIUS = 320.0D;
    public static final double MAX_RADIUS = 480.0D;
    public static final double EDGE_WOBBLE = 0.22D;
    public static final double EDGE_FADE = 64.0D;

    private static volatile long seed;
    private static volatile Holder<Biome> biome;

    private HarvestfallRegions() {
    }

    public static void setSeed(long worldSeed) {
        seed = worldSeed;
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
        int cellX = Math.floorDiv(blockX, CELL_SIZE);
        int cellZ = Math.floorDiv(blockZ, CELL_SIZE);
        double best = 0.0D;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                best = Math.max(best, cellInfluence(cellX + offsetX, cellZ + offsetZ, blockX, blockZ));
                if (best >= 1.0D) {
                    return 1.0D;
                }
            }
        }
        return best;
    }

    private static double cellInfluence(int cellX, int cellZ, int blockX, int blockZ) {
        long cellSeed = mix(seed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xC2B2AE3D27D4EB4FL));
        if (unit(cellSeed) >= REGION_CHANCE) {
            return 0.0D;
        }
        double radius = Mth.lerp(unit(mix(cellSeed + 1)), MIN_RADIUS, MAX_RADIUS);
        double margin = MAX_RADIUS * (1.0D + EDGE_WOBBLE) + EDGE_FADE;
        double span = CELL_SIZE - (margin * 2.0D);
        double centerX = (double) cellX * CELL_SIZE + margin + unit(mix(cellSeed + 2)) * span;
        double centerZ = (double) cellZ * CELL_SIZE + margin + unit(mix(cellSeed + 3)) * span;

        double dx = blockX - centerX;
        double dz = blockZ - centerZ;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > margin) {
            return 0.0D;
        }

        double angle = Math.atan2(dz, dx);
        double wobble = 0.0D;
        for (int octave = 1; octave <= 3; octave++) {
            double phase = unit(mix(cellSeed + 10 + octave)) * Math.PI * 2.0D;
            wobble += Math.sin(angle * (octave + 1) + phase) / octave;
        }
        double edge = radius * (1.0D + EDGE_WOBBLE * wobble / 1.83D);

        return Mth.clamp((edge - distance) / EDGE_FADE + 0.5D, 0.0D, 1.0D);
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
}
