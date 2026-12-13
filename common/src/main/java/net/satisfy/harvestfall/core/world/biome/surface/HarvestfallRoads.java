package net.satisfy.harvestfall.core.world.biome.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;

public final class HarvestfallRoads {
    private static final double DRY_START = 0.3D;
    private static final double CHUNK_MARGIN = 48.0D;
    private static final float LOAM_SCALE = 0.02F;
    private static final float LOAM_WARP_SCALE = 0.015F;
    private static final double LOAM_WARP = 6.0D;
    private static final double LOAM_BLUR = 2.5D;
    private static final float LOAM_THRESHOLD = 0.86F;

    private HarvestfallRoads() {
    }

    private static boolean outsideRegions(int minX, int minZ) {
        double threshold = DRY_START * HarvestfallRegions.EDGE_FADE - CHUNK_MARGIN;
        return HarvestfallRegions.edgeDistance(minX, minZ) < threshold
                && HarvestfallRegions.edgeDistance(minX + 15, minZ) < threshold
                && HarvestfallRegions.edgeDistance(minX, minZ + 15) < threshold
                && HarvestfallRegions.edgeDistance(minX + 15, minZ + 15) < threshold
                && HarvestfallRegions.edgeDistance(minX + 8, minZ + 8) < threshold;
    }

    public static void apply(ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        if (outsideRegions(minX, minZ)) {
            return;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int[] heights = new int[256];
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                heights[(localX << 4) | localZ] = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
            }
        }
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int x = minX + localX;
                int z = minZ + localZ;
                double influence = HarvestfallRegions.influence(x, z);
                if (influence <= DRY_START) {
                    continue;
                }
                int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
                pos.set(x, y, z);
                double river = HarvestfallRegions.riverFactor(x, z);
                if (river >= 1.0D && chunk.getBlockState(pos).getFluidState().isSource() && !isOcean(chunk, x, y, z)) {
                    y = fillWater(chunk, pos, x, y, z);
                }
                if (chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)).is(HarvestfallBiomeKeys.HARVESTFALL_RIVER)) {
                    paintRiverbed(chunk, pos, heights, localX, localZ, x, y, z);
                    continue;
                }
                pos.set(x, y, z);
                BlockState top = chunk.getBlockState(pos);
                boolean bareStone = top.is(Blocks.STONE);
                if (!top.is(Blocks.GRASS_BLOCK) && !top.is(Blocks.DIRT) && !top.is(Blocks.COARSE_DIRT) && !bareStone) {
                    continue;
                }
                if (!chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)).is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
                    continue;
                }
                int rise = HarvestfallSlopes.rise(heights, localX, localZ, x, z);
                if (HarvestfallSlopes.paint(chunk, heights, pos, localX, localZ, x, y, z, bareStone ? Math.max(rise, HarvestfallSlopes.STEEP) : rise) || bareStone) {
                    continue;
                }
                pos.set(x, y, z);
                double presence = HarvestfallRegions.roadPresence(x, z);
                if (presence <= 0.0D || rise >= HarvestfallSlopes.GENTLE) {
                    paintLoam(chunk, pos, top, x, y, z, rise);
                    continue;
                }
                boolean buildable = HarvestfallRegions.isBuildable(x, z);
                HarvestfallRoadLayer.GroundSample sample = HarvestfallRoadLayer.sample(x, z);
                HarvestfallRoadLayer.Ground ground = sample.ground();
                if (ground.isField()) {
                    if (buildable && isFlat(heights, localX, localZ, y) && y < chunk.getMaxBuildHeight() - 1 && chunk.getBlockState(pos.above()).isAir()) {
                        chunk.setBlockState(pos, fieldStateFor(ground), false);
                        if (ground == HarvestfallRoadLayer.Ground.FIELD_WHEAT) {
                            int age = ((HarvestfallRoadLayer.hash2D(x, z) >>> 7) & 7) < 6 ? CropBlock.MAX_AGE : 5 + (int) ((HarvestfallRoadLayer.hash2D(x, z) >>> 13) & 1);
                            chunk.setBlockState(pos.move(0, 1, 0), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, age), false);
                        }
                    }
                    continue;
                }
                if (!ground.isRoad()) {
                    paintLoam(chunk, pos, top, x, y, z, rise);
                    continue;
                }
                if (presence < 1.0D && ((HarvestfallRoadLayer.hash2D(x, z) >>> 11) * 0x1.0p-53) > presence) {
                    continue;
                }
                BlockState marker = markerFor(sample.marker());
                if (marker != null && buildable) {
                    chunk.setBlockState(pos, ObjectRegistry.PARCHED_DIRT.get().defaultBlockState(), false);
                    for (int markerY = y + 1; markerY <= Math.min(y + 3, chunk.getMaxBuildHeight() - 1); markerY++) {
                        chunk.setBlockState(pos.set(x, markerY, z), marker, false);
                    }
                    continue;
                }
                BlockState slab = slabFor(ground);
                if (slab != null && y < chunk.getMaxBuildHeight() - 1 && chunk.getBlockState(pos.above()).isAir() && hasStepUp(heights, localX, localZ, y)) {
                    chunk.setBlockState(pos, ObjectRegistry.PARCHED_DIRT.get().defaultBlockState(), false);
                    chunk.setBlockState(pos.move(0, 1, 0), slab, false);
                    continue;
                }
                chunk.setBlockState(pos, stateFor(ground), false);
            }
        }
    }

    private static void paintLoam(ChunkAccess chunk, BlockPos.MutableBlockPos pos, BlockState top, int x, int y, int z, int rise) {
        if (!top.is(Blocks.GRASS_BLOCK) || rise >= HarvestfallSlopes.GENTLE || !isLoamPatch(x, z)) {
            return;
        }
        BlockState state = HarvestfallSurfaceNoise.patchIndex(x, y, z) < 85 ? ObjectRegistry.PARCHED_LOAM.get().defaultBlockState() : ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState();
        chunk.setBlockState(pos.set(x, y, z), state, false);
    }

    private static void paintRiverbed(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int[] heights, int localX, int localZ, int x, int y, int z) {
        if (isWet(chunk, pos, x, y, z)) {
            int floor = y;
            while (floor > chunk.getMinBuildHeight() && !chunk.getBlockState(pos.set(x, floor, z)).getFluidState().isEmpty()) {
                floor--;
            }
            if (isRiverbedSoil(chunk.getBlockState(pos.set(x, floor, z)))) {
                chunk.setBlockState(pos, Blocks.COARSE_DIRT.defaultBlockState(), false);
            }
            return;
        }
        if (!isRiverbedSoil(chunk.getBlockState(pos.set(x, y, z)))) {
            return;
        }
        boolean shore = false;
        for (int[] offset : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int nx = localX + offset[0];
            int nz = localZ + offset[1];
            if (nx >= 0 && nx < 16 && nz >= 0 && nz < 16 && isWet(chunk, pos, x + offset[0], heights[(nx << 4) | nz], z + offset[1])) {
                shore = true;
                break;
            }
        }
        chunk.setBlockState(pos.set(x, y, z), shore ? ObjectRegistry.PARCHED_DIRT.get().defaultBlockState() : ObjectRegistry.PARCHED_LOAM.get().defaultBlockState(), false);
    }

    private static boolean isWet(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int x, int y, int z) {
        return !chunk.getBlockState(pos.set(x, y, z)).getFluidState().isEmpty();
    }

    private static boolean isRiverbedSoil(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY) || state.is(Blocks.MUD);
    }

    private static boolean isLoamPatch(int x, int z) {
        double warpX = HarvestfallSurfaceNoise.smooth(x - 113, z + 271, LOAM_WARP_SCALE) * LOAM_WARP * 2.0D - LOAM_WARP;
        double warpZ = HarvestfallSurfaceNoise.smooth(x + 47, z - 31, LOAM_WARP_SCALE) * LOAM_WARP * 2.0D - LOAM_WARP;
        double sampleX = x + warpX;
        double sampleZ = z + warpZ;
        float sum = 0.0F;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                sum += HarvestfallSurfaceNoise.smooth(sampleX + dx * LOAM_BLUR, sampleZ + dz * LOAM_BLUR, LOAM_SCALE);
            }
        }
        return sum / 9.0F > LOAM_THRESHOLD;
    }

    private static boolean isOcean(ChunkAccess chunk, int x, int y, int z) {
        return chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)).is(BiomeTags.IS_OCEAN);
    }

    private static int fillWater(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int x, int top, int z) {
        int y = top;
        while (y > chunk.getMinBuildHeight() && !chunk.getBlockState(pos.set(x, y, z)).getFluidState().isEmpty()) {
            chunk.setBlockState(pos, Blocks.DIRT.defaultBlockState(), false);
            y--;
        }
        chunk.setBlockState(pos.set(x, top, z), Blocks.GRASS_BLOCK.defaultBlockState(), false);
        return top;
    }

    private static boolean hasStepUp(int[] heights, int localX, int localZ, int y) {
        return localZ > 0 && heights[(localX << 4) | (localZ - 1)] == y + 1
                || localZ < 15 && heights[(localX << 4) | (localZ + 1)] == y + 1
                || localX > 0 && heights[((localX - 1) << 4) | localZ] == y + 1
                || localX < 15 && heights[((localX + 1) << 4) | localZ] == y + 1;
    }

    private static boolean isFlat(int[] heights, int localX, int localZ, int y) {
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                int nx = localX + offsetX;
                int nz = localZ + offsetZ;
                if (nx < 0 || nx > 15 || nz < 0 || nz > 15) {
                    continue;
                }
                if (Math.abs(heights[(nx << 4) | nz] - y) > 1) {
                    return false;
                }
            }
        }
        return true;
    }

    private static BlockState fieldStateFor(HarvestfallRoadLayer.Ground ground) {
        return switch (ground) {
            case FIELD_EDGE_COARSE -> ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState();
            case FIELD_EDGE_PARCHED -> ObjectRegistry.PARCHED_DIRT.get().defaultBlockState();
            case FIELD_WHEAT -> Blocks.FARMLAND.defaultBlockState();
            case FIELD_PARCHED -> ObjectRegistry.PARCHED_FARMLAND.get().defaultBlockState();
            default -> ObjectRegistry.SPENT_FARMLAND.get().defaultBlockState();
        };
    }

    private static BlockState markerFor(HarvestfallRoadLayer.BranchType branchType) {
        return switch (branchType) {
            case WINDMILL -> Blocks.GREEN_WOOL.defaultBlockState();
            case HOUSE -> Blocks.PURPLE_WOOL.defaultBlockState();
            case MINE -> Blocks.BLACK_WOOL.defaultBlockState();
            case TOWNHOUSE -> Blocks.WHITE_WOOL.defaultBlockState();
            case ARMORER -> Blocks.ORANGE_WOOL.defaultBlockState();
            case MASON -> Blocks.LIGHT_BLUE_WOOL.defaultBlockState();
            case BLACKSMITH, BUTCHER, HOUSE_1, HOUSE_2, HOUSE_3 -> Blocks.RED_WOOL.defaultBlockState();
            case NONE -> null;
        };
    }

    private static BlockState slabFor(HarvestfallRoadLayer.Ground ground) {
        return switch (ground) {
            case PATH -> ObjectRegistry.PARCHED_DIRT_PATH_SLAB.get().defaultBlockState();
            case PATH_DIRT, PATH_COARSE -> ObjectRegistry.PARCHED_DIRT_SLAB.get().defaultBlockState();
            default -> null;
        };
    }

    private static BlockState stateFor(HarvestfallRoadLayer.Ground ground) {
        return switch (ground) {
            case PATH -> ObjectRegistry.PARCHED_DIRT_PATH.get().defaultBlockState();
            case PATH_DIRT -> ObjectRegistry.PARCHED_DIRT.get().defaultBlockState();
            default -> ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState();
        };
    }
}
