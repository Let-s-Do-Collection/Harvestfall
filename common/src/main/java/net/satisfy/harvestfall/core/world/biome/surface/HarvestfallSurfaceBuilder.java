package net.satisfy.harvestfall.core.world.biome.surface;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;

public class HarvestfallSurfaceBuilder {
    private static final double ROAD_EDGE_FADE = 20.0D;
    private static final double FIELD_EDGE_FADE = 12.0D;
    private static final int EDGE_REACH = 16;
    private static final float GROUND_SLAB_CHANCE = 0.55F;
    private static final int EDGE_STEP = 8;
    private static final ThreadLocal<EdgeGrid> EDGE_GRID = new ThreadLocal<>();

    public void generate(BiomeManager biomeManager, BlockColumn column, RandomSource randomSource, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        int localX = x & 15;
        int localZ = z & 15;
        int topY = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ);

        if (topY <= 0) {
            return;
        }

        boolean underwater = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ) > topY;

        int localSlope = sampleLocalSlope(chunk, localX, localZ, topY);
        int extendedSlope = sampleExtendedSlope(chunk, localX, localZ, topY);
        int terrainRoughness = Math.max(localSlope, extendedSlope);

        boolean cliff = terrainRoughness >= 5;

        HarvestfallRoadLayer.GroundSample groundSample = underwater ? HarvestfallRoadLayer.GroundSample.NONE : HarvestfallRoadLayer.sample(x, z);
        BlockState markerState = markerState(groundSample.marker());
        HarvestfallRoadLayer.Ground ground = groundSample.ground();
        if (ground.isRoad()) {
            if (cliff) {
                ground = HarvestfallRoadLayer.Ground.PATH_COARSE;
            }
        } else if (ground.isField()) {
            if (cliff) {
                ground = HarvestfallRoadLayer.Ground.NONE;
            } else if (terrainRoughness >= 4) {
                ground = RoadNetwork.border(ground);
            }
        } else if (terrainRoughness >= 3) {
            ground = HarvestfallRoadLayer.Ground.NONE;
        }
        if (ground != HarvestfallRoadLayer.Ground.NONE) {
            ground = fadeTowardsBiomeEdge(ground, biomeEdgeDistance(biomeManager, chunk, localX, localZ, topY), x, z);
        }

        RandomSource localRandom = RandomSource.create(HarvestfallRoadLayer.hash2D(x, z) ^ 0x6A09E667F3BCC909L);
        int soilDepth = 2 + localRandom.nextInt(2);
        int soilStartY = Math.max(1, topY - soilDepth + 1);

        for (int y = 0; y <= topY; y++) {
            BlockState current = column.getBlock(y);
            if (current.isAir() || !current.getFluidState().isEmpty() || current.is(Blocks.DEEPSLATE)) {
                continue;
            }


            if (y == topY) {
                BlockState groundState = groundState(ground);
                if (underwater) {
                    column.setBlock(y, ObjectRegistry.PARCHED_DIRT.get().defaultBlockState());
                } else if (groundState != null) {
                    BlockState slabState = (ground.isRoad() || ground == HarvestfallRoadLayer.Ground.FIELD_EDGE_COARSE || ground == HarvestfallRoadLayer.Ground.FIELD_EDGE_PARCHED) && y < chunk.getMaxBuildHeight() - 1 && column.getBlock(y + 1).isAir() && hasStepUp(chunk, localX, localZ, topY) ? roadSlabState(ground) : null;
                    if (slabState != null) {
                        column.setBlock(y, ObjectRegistry.PARCHED_DIRT.get().defaultBlockState());
                        column.setBlock(y + 1, slabState);
                    } else {
                        column.setBlock(y, groundState);
                    }
                } else if (cliff) {
                    column.setBlock(y, localRandom.nextInt(100) < 35 ? ObjectRegistry.COBBLED_CALICHE.get().defaultBlockState() : ObjectRegistry.CALICHE.get().defaultBlockState());
                } else if (y < chunk.getMaxBuildHeight() - 1 && column.getBlock(y + 1).isAir() && localRandom.nextFloat() < GROUND_SLAB_CHANCE && hasStepUp(chunk, localX, localZ, topY)) {
                    column.setBlock(y, ObjectRegistry.PARCHED_DIRT.get().defaultBlockState());
                    column.setBlock(y + 1, ObjectRegistry.PARCHED_DIRT_SLAB.get().defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                }

                if (ground ==HarvestfallRoadLayer.Ground.FIELD_WHEAT && y < chunk.getMaxBuildHeight() - 1 && column.getBlock(y + 1).isAir()) {
                    column.setBlock(y + 1, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, localRandom.nextInt(100) < 80 ? CropBlock.MAX_AGE : 5 + localRandom.nextInt(2)));
                }

                if (markerState != null) {
                    for (int markerY = y + 1; markerY <= Math.min(y + 3, chunk.getMaxBuildHeight() - 1); markerY++) {
                        column.setBlock(markerY, markerState);
                    }
                }
                continue;
            }

            if (y >= soilStartY) {
                if (ground.isRoad()) {
                    column.setBlock(y, ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState());
                    continue;
                }

                if (cliff) {
                    if (localRandom.nextInt(100) < 30) {
                        column.setBlock(y, ObjectRegistry.COBBLED_CALICHE.get().defaultBlockState());
                    } else {
                        column.setBlock(y, ObjectRegistry.CALICHE.get().defaultBlockState());
                    }
                } else {
                    column.setBlock(y, ObjectRegistry.PARCHED_DIRT.get().defaultBlockState());
                }
                continue;
            }

            int stoneRoll = localRandom.nextInt(100);
            if (stoneRoll < 60) {
                column.setBlock(y, ObjectRegistry.CALICHE.get().defaultBlockState());
            } else if (stoneRoll < 85) {
                column.setBlock(y, ObjectRegistry.COBBLED_CALICHE.get().defaultBlockState());
            } else {
                column.setBlock(y, Blocks.STONE.defaultBlockState());
            }
        }
    }

    private static HarvestfallRoadLayer.Ground fadeTowardsBiomeEdge(HarvestfallRoadLayer.Ground ground, double edgeDistance, int x, int z) {
        if (edgeDistance >= ROAD_EDGE_FADE && edgeDistance >= FIELD_EDGE_FADE + 1.0D) {
            return ground;
        }

        if (ground.isField()) {
            if (edgeDistance < FIELD_EDGE_FADE) {
                return HarvestfallRoadLayer.Ground.NONE;
            }
            return edgeDistance < FIELD_EDGE_FADE + 1.0D ? HarvestfallRoadLayer.Ground.FIELD_EDGE_PARCHED : ground;
        }

        double presence = edgeDistance / ROAD_EDGE_FADE;
        double roll = (HarvestfallRoadLayer.hash2D(x, z) >>> 11) / (double) (1L << 53);
        if (roll > presence) {
            return HarvestfallRoadLayer.Ground.NONE;
        }
        if (ground == HarvestfallRoadLayer.Ground.PATH && roll > presence * 0.6D) {
            return HarvestfallRoadLayer.Ground.PATH_DIRT;
        }
        return ground;
    }

    private static double biomeEdgeDistance(BiomeManager biomeManager, ChunkAccess chunk, int localX, int localZ, int topY) {
        ChunkPos chunkPos = chunk.getPos();
        EdgeGrid grid = EDGE_GRID.get();
        if (grid == null || grid.chunkX != chunkPos.x || grid.chunkZ != chunkPos.z || grid.biomeManager != biomeManager) {
            grid = new EdgeGrid(biomeManager, chunkPos, QuartPos.fromBlock(topY));
            EDGE_GRID.set(grid);
        }
        return grid.distance(localX, localZ);
    }

    private static BlockState groundState(HarvestfallRoadLayer.Ground ground) {
        return switch (ground) {
            case PATH -> ObjectRegistry.PARCHED_DIRT_PATH.get().defaultBlockState();
            case PATH_DIRT -> ObjectRegistry.PARCHED_DIRT.get().defaultBlockState();
            case PATH_COARSE, FIELD_EDGE_COARSE -> ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState();
            case FIELD_EDGE_PARCHED -> ObjectRegistry.PARCHED_DIRT.get().defaultBlockState();
            case FIELD_WHEAT -> Blocks.FARMLAND.defaultBlockState();
            case FIELD_PARCHED -> ObjectRegistry.PARCHED_FARMLAND.get().defaultBlockState();
            case FIELD_SPENT -> ObjectRegistry.SPENT_FARMLAND.get().defaultBlockState();
            case NONE -> null;
        };
    }

    private static BlockState roadSlabState(HarvestfallRoadLayer.Ground ground) {
        return switch (ground) {
            case PATH -> ObjectRegistry.PARCHED_DIRT_PATH_SLAB.get().defaultBlockState();
            case PATH_DIRT, PATH_COARSE, FIELD_EDGE_COARSE, FIELD_EDGE_PARCHED -> ObjectRegistry.PARCHED_DIRT_SLAB.get().defaultBlockState();
            default -> null;
        };
    }

    private static boolean hasStepUp(ChunkAccess chunk, int localX, int localZ, int topY) {
        return localZ > 0 && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ - 1) == topY + 1
                || localZ < 15 && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ + 1) == topY + 1
                || localX > 0 && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX - 1, localZ) == topY + 1
                || localX < 15 && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX + 1, localZ) == topY + 1;
    }

    private static BlockState markerState(HarvestfallRoadLayer.BranchType branchType) {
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

    private static int sampleLocalSlope(ChunkAccess chunk, int localX, int localZ, int topY) {
        int maximumSlope = 0;

        if (localZ > 0) {
            int northHeight = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ - 1);
            maximumSlope = Math.max(maximumSlope, Math.abs(topY - northHeight));
        }

        if (localZ < 15) {
            int southHeight = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ + 1);
            maximumSlope = Math.max(maximumSlope, Math.abs(topY - southHeight));
        }

        if (localX > 0) {
            int westHeight = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX - 1, localZ);
            maximumSlope = Math.max(maximumSlope, Math.abs(topY - westHeight));
        }

        if (localX < 15) {
            int eastHeight = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX + 1, localZ);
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

                int sampleHeight = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, sampleX, sampleZ);
                maximumSlope = Math.max(maximumSlope, Math.abs(topY - sampleHeight));
            }
        }

        return maximumSlope;
    }

    private static final class EdgeGrid {
        private final int chunkX;
        private final int chunkZ;
        private final BiomeManager biomeManager;
        private final int[] foreignX;
        private final int[] foreignZ;
        private final int foreignCount;

        private EdgeGrid(BiomeManager biomeManager, ChunkPos chunkPos, int quartY) {
            this.chunkX = chunkPos.x;
            this.chunkZ = chunkPos.z;
            this.biomeManager = biomeManager;
            int span = (16 + (EDGE_REACH * 2)) / EDGE_STEP;
            int[] xs = new int[span * span];
            int[] zs = new int[span * span];
            int count = 0;
            for (int stepX = 0; stepX < span; stepX++) {
                for (int stepZ = 0; stepZ < span; stepZ++) {
                    int blockX = chunkPos.getMinBlockX() - EDGE_REACH + (stepX * EDGE_STEP);
                    int blockZ = chunkPos.getMinBlockZ() - EDGE_REACH + (stepZ * EDGE_STEP);
                    Holder<Biome> sampled = biomeManager.getNoiseBiomeAtQuart(QuartPos.fromBlock(blockX), quartY, QuartPos.fromBlock(blockZ));
                    if (!sampled.is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
                        xs[count] = blockX;
                        zs[count] = blockZ;
                        count++;
                    }
                }
            }
            this.foreignX = xs;
            this.foreignZ = zs;
            this.foreignCount = count;
        }

        private double distance(int localX, int localZ) {
            int blockX = (chunkX << 4) + localX;
            int blockZ = (chunkZ << 4) + localZ;
            double nearest = Double.MAX_VALUE;
            for (int index = 0; index < foreignCount; index++) {
                double dx = foreignX[index] + 2.0D - blockX;
                double dz = foreignZ[index] + 2.0D - blockZ;
                nearest = Math.min(nearest, (dx * dx) + (dz * dz));
            }
            return Math.sqrt(nearest);
        }
    }
}
