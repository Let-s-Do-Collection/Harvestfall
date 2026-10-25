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
    private static final double EDGE_START = 0.55D;
    private static final double EDGE_FULL = 0.85D;
    private static final double DRY_START = 0.3D;

    private HarvestfallRoads() {
    }

    // called from NoiseBasedChunkGeneratorMixin after the surface is built. also fills up leftover inland water inside regions
    public static void apply(ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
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
                if (chunk.getBlockState(pos).getFluidState().isSource() && !isOcean(chunk, x, y, z)) {
                    y = fillWater(chunk, pos, x, y, z);
                }
                if (influence <= EDGE_START) {
                    continue;
                }
                pos.set(x, y, z);
                BlockState top = chunk.getBlockState(pos);
                if (!top.is(Blocks.GRASS_BLOCK) && !top.is(Blocks.DIRT) && !top.is(Blocks.COARSE_DIRT)) {
                    continue;
                }
                if (!chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)).is(HarvestfallBiomeKeys.HARVESTFALL)) {
                    continue;
                }
                HarvestfallRoadLayer.GroundSample sample = HarvestfallRoadLayer.sample(x, z);
                HarvestfallRoadLayer.Ground ground = sample.ground();
                if (ground.isField()) {
                    if (isFlat(heights, localX, localZ, y) && y < chunk.getMaxBuildHeight() - 1 && chunk.getBlockState(pos.above()).isAir()) {
                        chunk.setBlockState(pos, fieldStateFor(ground), false);
                        if (ground == HarvestfallRoadLayer.Ground.FIELD_WHEAT) {
                            int age = ((HarvestfallRoadLayer.hash2D(x, z) >>> 7) & 7) < 6 ? CropBlock.MAX_AGE : 5 + (int) ((HarvestfallRoadLayer.hash2D(x, z) >>> 13) & 1);
                            chunk.setBlockState(pos.move(0, 1, 0), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, age), false);
                        }
                    }
                    continue;
                }
                if (!ground.isRoad()) {
                    continue;
                }
                BlockState marker = markerFor(sample.marker());
                if (marker != null) {
                    chunk.setBlockState(pos, ObjectRegistry.PARCHED_DIRT.get().defaultBlockState(), false);
                    for (int markerY = y + 1; markerY <= Math.min(y + 3, chunk.getMaxBuildHeight() - 1); markerY++) {
                        chunk.setBlockState(pos.set(x, markerY, z), marker, false);
                    }
                    continue;
                }
                double presence = Mth.clamp((influence - EDGE_START) / (EDGE_FULL - EDGE_START), 0.0D, 1.0D);
                if (presence < 1.0D && ((HarvestfallRoadLayer.hash2D(x, z) >>> 11) * 0x1.0p-53) > presence) {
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
            case CHURCH -> Blocks.WHITE_WOOL.defaultBlockState();
            case INN -> Blocks.ORANGE_WOOL.defaultBlockState();
            case RESIDENCE -> Blocks.LIGHT_BLUE_WOOL.defaultBlockState();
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
