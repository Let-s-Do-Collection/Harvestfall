package net.satisfy.harvestfall.core.world.biome.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;

// slope painting like bloomingnature's SurfaceSlope + CliffFace: measure how steep the heightmap is around a column,
// gentle slopes get coarse dirt patches, steep ones a caliche/cobbled/mossy cobbled caliche + coarse dirt mix,
// and exposed cliff sides get painted too. bare vanilla stone on the surface gets replaced the same way.
// patches come from smooth noise so it looks like bands of rock and not salt and pepper
public final class HarvestfallSlopes {
    public static final int GENTLE = 3;
    public static final int STEEP = 6;
    private static final int ROCK = 8;
    private static final int ROCK_DEPTH = 4;
    private static final int MIN_DROP = 4;
    private static final int REACH = 3;
    private static final double COVERAGE = 0.45D;
    private static final double GRASS_PATCHES = 0.3D;

    private HarvestfallSlopes() {
    }

    public static int rise(int[] heights, int localX, int localZ, int x, int z) {
        int sum = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                sum += rawRise(heights, Mth.clamp(localX + dx, 0, 15), Mth.clamp(localZ + dz, 0, 15));
            }
        }
        double dither = (noise(x - 101, z + 59, 20.0D, 0x2F1AL) - 0.5D) * 2.0D;
        return (int) Math.round(sum / 9.0D + dither);
    }

    public static boolean paint(ChunkAccess chunk, int[] heights, BlockPos.MutableBlockPos pos, int localX, int localZ, int x, int y, int z, int rise) {
        if (rise < GENTLE) {
            return false;
        }
        boolean steep = rise >= STEEP;
        // leave grass patches on slopes so trees and bushes can grow there, the features only place on grass.
        // the steeper it is, the fewer patches survive
        double grassKeep = GRASS_PATCHES - Math.max(0, rise - STEEP) * 0.06D;
        if (steep && noise(x - 61, z + 37, 10.0D, 0x4D2FL) < grassKeep) {
            return false;
        }
        if (!steep && noise(x + 29, z - 71, 16.0D, 0x5C3BL) <= COVERAGE) {
            return false;
        }
        BlockState top = steep ? steepBlock(x, y, z) : Blocks.COARSE_DIRT.defaultBlockState();
        chunk.setBlockState(pos.set(x, y, z), top, false);
        if (rise >= ROCK) {
            for (int depth = 1; depth < ROCK_DEPTH; depth++) {
                paintTerrain(chunk, pos.set(x, y - depth, z), steepBlock(x, y - depth, z));
            }
        }
        int lowest = y;
        if (localX > 0) lowest = Math.min(lowest, heights[((localX - 1) << 4) | localZ]);
        if (localX < 15) lowest = Math.min(lowest, heights[((localX + 1) << 4) | localZ]);
        if (localZ > 0) lowest = Math.min(lowest, heights[(localX << 4) | (localZ - 1)]);
        if (localZ < 15) lowest = Math.min(lowest, heights[(localX << 4) | (localZ + 1)]);
        if (y - lowest >= MIN_DROP) {
            for (int faceY = y - 1; faceY > lowest; faceY--) {
                paintTerrain(chunk, pos.set(x, faceY, z), steepBlock(x, faceY, z));
            }
        }
        return true;
    }

    private static void paintTerrain(ChunkAccess chunk, BlockPos.MutableBlockPos pos, BlockState state) {
        BlockState current = chunk.getBlockState(pos);
        if (current.is(Blocks.DIRT) || current.is(Blocks.GRASS_BLOCK) || current.is(Blocks.COARSE_DIRT) || current.is(Blocks.STONE)) {
            chunk.setBlockState(pos, state, false);
        }
    }

    private static BlockState steepBlock(int x, int y, int z) {
        // patches instead of y bands, the old y offset drew long diagonal stripes over every slope
        double band = noise(x + 7, z - 13, 14.0D, 0x7E21L) * 0.7D + noise(x - y * 2, z + y * 2, 5.0D, 0x1B5DL) * 0.3D;
        if (band < 0.45D) {
            return ObjectRegistry.CALICHE.get().defaultBlockState();
        }
        if (band < 0.7D) {
            return ObjectRegistry.COBBLED_CALICHE.get().defaultBlockState();
        }
        if (band < 0.8D) {
            return ObjectRegistry.MOSSY_COBBLED_CALICHE.get().defaultBlockState();
        }
        return Blocks.COARSE_DIRT.defaultBlockState();
    }

    private static int rawRise(int[] heights, int localX, int localZ) {
        int west = Math.max(0, localX - REACH);
        int east = Math.min(15, localX + REACH);
        int north = Math.max(0, localZ - REACH);
        int south = Math.min(15, localZ + REACH);
        int alongX = scaled(heights[(east << 4) | localZ] - heights[(west << 4) | localZ], east - west);
        int alongZ = scaled(heights[(localX << 4) | south] - heights[(localX << 4) | north], south - north);
        return Math.max(alongX, alongZ);
    }

    private static int scaled(int difference, int span) {
        return span == 0 ? 0 : Math.round(Math.abs(difference) * 4.0F / span);
    }

    private static double noise(int x, int z, double scale, long salt) {
        double fx = x / scale;
        double fz = z / scale;
        int x0 = Mth.floor(fx);
        int z0 = Mth.floor(fz);
        double sx = Mth.smoothstep(fx - x0);
        double sz = Mth.smoothstep(fz - z0);
        return Mth.lerp(sz, Mth.lerp(sx, corner(x0, z0, salt), corner(x0 + 1, z0, salt)), Mth.lerp(sx, corner(x0, z0 + 1, salt), corner(x0 + 1, z0 + 1, salt)));
    }

    private static double corner(int x, int z, long salt) {
        return (HarvestfallRegions.hash(x, z, salt) >>> 11) * 0x1.0p-53;
    }
}
