package net.satisfy.harvestfall.core.world.surface;

import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public class HarvestfallSurfaceBuilder extends BiolithSurfaceBuilder {

    @Override
    public void generate(BiomeManager biomeManager, BlockColumn column, RandomSource randomSource, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        int localX = x & 15;
        int localZ = z & 15;
        int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);

        if (topY <= 0) {
            return;
        }

        int localSlope = sampleLocalSlope(chunk, localX, localZ, topY);
        int extendedSlope = sampleExtendedSlope(chunk, localX, localZ, topY);
        int terrainRoughness = Math.max(localSlope, extendedSlope);

        boolean cliff = terrainRoughness >= 5;

        HarvestfallRoadLayer.RoadSample roadSample = cliff ? HarvestfallRoadLayer.RoadSample.NONE : HarvestfallRoadLayer.sample(x, z);
        if (terrainRoughness >= 3 && !roadSample.core()) {
            roadSample = HarvestfallRoadLayer.RoadSample.NONE;
        }

        HarvestfallRoadLayer.BranchSample branchSample = cliff ? HarvestfallRoadLayer.BranchSample.NONE : HarvestfallRoadLayer.sampleBranch(x, z);
        if (terrainRoughness >= 4 && branchSample.type() != HarvestfallRoadLayer.BranchType.NONE) {
            branchSample = HarvestfallRoadLayer.BranchSample.NONE;
        }

        RandomSource localRandom = RandomSource.create(HarvestfallRoadLayer.hash2D(x, z) ^ 0x6A09E667F3BCC909L);
        int soilDepth = 2 + localRandom.nextInt(2);
        int soilStartY = Math.max(1, topY - soilDepth + 1);
        BlockState markerState = markerState(branchSample.type());

        for (int y = 0; y <= topY; y++) {
            if (column.getBlock(y).is(Blocks.DEEPSLATE)) {
                continue;
            }

            boolean exposed = y == topY || column.getBlock(y + 1).isAir();

            if (y == topY) {
                if (branchSample.core()) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT_PATH.get().defaultBlockState());
                } else if (branchSample.dirt()) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                } else if (roadSample.core()) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT_PATH.get().defaultBlockState());
                } else if (roadSample.edge()) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                } else if (cliff) {
                    column.setBlock(y, localRandom.nextInt(100) < 35 ? ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState() : ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                }

                if (branchSample.marker() && markerState != null && y < chunk.getMaxBuildHeight() - 1 && column.getBlock(y + 1).isAir()) {
                    column.setBlock(y + 1, markerState);
                }
                continue;
            }

            if (y >= soilStartY) {
                if (branchSample.type() != HarvestfallRoadLayer.BranchType.NONE || roadSample.influence() > 0.08F) {
                    column.setBlock(y, localRandom.nextInt(100) < ((branchSample.core() || roadSample.core()) ? 8 : 14) ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
                    continue;
                }

                if (cliff) {
                    if (localRandom.nextInt(100) < 30) {
                        column.setBlock(y, ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState());
                    } else if (exposed && localRandom.nextInt(100) < 35) {
                        column.setBlock(y, ObjectRegistry.MOSSY_SUNBAKED_STONE.get().defaultBlockState());
                    } else {
                        column.setBlock(y, ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());
                    }
                } else {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                }
                continue;
            }

            int stoneRoll = localRandom.nextInt(100);
            if (stoneRoll < 60) {
                column.setBlock(y, ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());
            } else if (stoneRoll < 85) {
                column.setBlock(y, ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState());
            } else {
                column.setBlock(y, Blocks.STONE.defaultBlockState());
            }
        }
    }

    private static BlockState markerState(HarvestfallRoadLayer.BranchType branchType) {
        if (branchType == HarvestfallRoadLayer.BranchType.FARM) {
            return Blocks.BLUE_WOOL.defaultBlockState();
        }
        if (branchType == HarvestfallRoadLayer.BranchType.WINDMILL) {
            return Blocks.GREEN_WOOL.defaultBlockState();
        }
        if (branchType == HarvestfallRoadLayer.BranchType.HOUSE) {
            return Blocks.PURPLE_WOOL.defaultBlockState();
        }
        return null;
    }

    private static int sampleLocalSlope(ChunkAccess chunk, int localX, int localZ, int topY) {
        int maximumSlope = 0;

        if (localZ > 0) {
            int northHeight = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ - 1);
            maximumSlope = Math.max(maximumSlope, Math.abs(topY - northHeight));
        }

        if (localZ < 15) {
            int southHeight = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ + 1);
            maximumSlope = Math.max(maximumSlope, Math.abs(topY - southHeight));
        }

        if (localX > 0) {
            int westHeight = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX - 1, localZ);
            maximumSlope = Math.max(maximumSlope, Math.abs(topY - westHeight));
        }

        if (localX < 15) {
            int eastHeight = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX + 1, localZ);
            maximumSlope = Math.max(maximumSlope, Math.abs(topY - eastHeight));
        }

        return maximumSlope;
    }

    private static int sampleExtendedSlope(ChunkAccess chunk, int localX, int localZ, int topY) {
        int maximumSlope = 0;

        for (int offsetX = -2; offsetX <= 2; offsetX++) {
            for (int offsetZ = -2; offsetZ <= 2; offsetZ++) {
                if (offsetX == 0 && offsetZ == 0) {
                    continue;
                }

                int sampleX = localX + offsetX;
                int sampleZ = localZ + offsetZ;
                if (sampleX < 0 || sampleX > 15 || sampleZ < 0 || sampleZ > 15) {
                    continue;
                }

                int sampleHeight = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, sampleX, sampleZ);
                maximumSlope = Math.max(maximumSlope, Math.abs(topY - sampleHeight));
            }
        }

        return maximumSlope;
    }
}