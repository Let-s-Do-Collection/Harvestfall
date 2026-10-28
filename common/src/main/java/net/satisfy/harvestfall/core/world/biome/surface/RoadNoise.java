package net.satisfy.harvestfall.core.world.biome.surface;

import static net.satisfy.harvestfall.core.world.biome.surface.RoadNetwork.*;
import static net.satisfy.harvestfall.core.world.biome.surface.FarmLayout.*;
import static net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer.*;

final class RoadNoise {
    private RoadNoise() {
    }

    static double squaredDistance(double ax, double az, double bx, double bz) {
        double dx = ax - bx;
        double dz = az - bz;
        return (dx * dx) + (dz * dz);
    }

    static double sampleSignedNoise2D(double x, double z, double scale, long seed) {
        return (sampleValueNoise2D(x, z, scale, seed) * 2.0D) - 1.0D;
    }

    static double sampleValueNoise2D(double x, double z, double scale, long seed) {
        double scaledX = x / scale;
        double scaledZ = z / scale;
        int cellX = (int) Math.floor(scaledX);
        int cellZ = (int) Math.floor(scaledZ);
        double progressX = scaledX - cellX;
        double progressZ = scaledZ - cellZ;
        progressX = progressX * progressX * (3.0D - (2.0D * progressX));
        progressZ = progressZ * progressZ * (3.0D - (2.0D * progressZ));

        double northWest = unitDouble(hash2D(cellX, cellZ) ^ seed);
        double northEast = unitDouble(hash2D(cellX + 1, cellZ) ^ seed);
        double southWest = unitDouble(hash2D(cellX, cellZ + 1) ^ seed);
        double southEast = unitDouble(hash2D(cellX + 1, cellZ + 1) ^ seed);

        double north = northWest + ((northEast - northWest) * progressX);
        double south = southWest + ((southEast - southWest) * progressX);
        return north + ((south - north) * progressZ);
    }

    static double sampleSignedNoise(double coordinate, long seed, double scale) {
        double scaledCoordinate = coordinate / scale;
        int baseCell = (int) Math.floor(scaledCoordinate);
        double localProgress = scaledCoordinate - Math.floor(scaledCoordinate);
        double previousValue = centeredUnitDouble(hash1D(baseCell, seed));
        double nextValue = centeredUnitDouble(hash1D(baseCell + 1, seed));
        double smoothProgress = localProgress * localProgress * (3.0D - (2.0D * localProgress));
        return previousValue + ((nextValue - previousValue) * smoothProgress);
    }

    static long hash1D(int value, long seed) {
        long mixed = seed ^ ((long) value * 0x9E3779B97F4A7C15L);
        mixed ^= mixed >>> 30;
        mixed *= 0xBF58476D1CE4E5B9L;
        mixed ^= mixed >>> 27;
        mixed *= 0x94D049BB133111EBL;
        mixed ^= mixed >>> 31;
        return mixed;
    }

    static int rangedInt(long seed, int minInclusive, int maxInclusive) {
        int range = (maxInclusive - minInclusive) + 1;
        return minInclusive + (int) Math.floor(unitDouble(seed) * range);
    }

    static double unitDouble(long seed) {
        return (double) ((seed >>> 11) & ((1L << 53) - 1)) / (double) (1L << 53);
    }

    static double centeredUnitDouble(long seed) {
        return (unitDouble(seed) * 2.0D) - 1.0D;
    }

    static double clamp01(double value) {
        if (value < 0.0D) {
            return 0.0D;
        }
        if (value > 1.0D) {
            return 1.0D;
        }
        return value;
    }

    static int floorDiv(int value, int divisor) {
        return Math.floorDiv(value, divisor);
    }
}
