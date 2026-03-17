package net.satisfy.harvestfall.core.world.surface;

import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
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

        RandomSource localRandom = RandomSource.create(HarvestfallRoadLayer.hash2D(x, z) ^ 0x6A09E667F3BCC909L);
        int soilDepth = 2 + localRandom.nextInt(2);
        int soilStartY = Math.max(1, topY - soilDepth + 1);
        boolean placeRoadsideMarker = roadSample.edge() && shouldPlaceRoadsideMarker(x, z);

        for (int y = 0; y <= topY; y++) {
            if (column.getBlock(y).is(Blocks.DEEPSLATE)) {
                continue;
            }

            boolean exposed = y == topY || column.getBlock(y + 1).isAir();

            if (y == topY) {
                if (roadSample.core()) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT_PATH.get().defaultBlockState());
                } else if (roadSample.edge()) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                    if (placeRoadsideMarker && y < chunk.getMaxBuildHeight() - 1 && column.getBlock(y + 1).isAir()) {
                        column.setBlock(y + 1, Blocks.RED_WOOL.defaultBlockState());
                    }
                } else if (cliff) {
                    column.setBlock(y, localRandom.nextInt(100) < 35 ? ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState() : ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                }
                continue;
            }

            if (y >= soilStartY) {
                if (roadSample.influence() > 0.08F) {
                    column.setBlock(y, localRandom.nextInt(100) < (roadSample.core() ? 8 : 14) ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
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

    private static boolean shouldPlaceRoadsideMarker(int x, int z) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        int regionSize = 2 + (int) Math.floor(unitDouble(HarvestfallRoadLayer.hash2D(chunkX >> 2, chunkZ >> 2) ^ 0x94D049BB133111EBL) * 3.0D);
        int regionX = floorDiv(chunkX, regionSize);
        int regionZ = floorDiv(chunkZ, regionSize);
        long regionSeed = HarvestfallRoadLayer.hash2D(regionX, regionZ);

        int selectedChunkX = (regionX * regionSize) + (int) Math.floor(unitDouble(regionSeed ^ 0xBF58476D1CE4E5B9L) * regionSize);
        int selectedChunkZ = (regionZ * regionSize) + (int) Math.floor(unitDouble(regionSeed ^ 0xD6E8FEB86659FD93L) * regionSize);
        if (chunkX != selectedChunkX || chunkZ != selectedChunkZ) {
            return false;
        }

        int targetLocalX = 1 + (int) Math.floor(unitDouble(regionSeed ^ 0x9E3779B97F4A7C15L) * 14.0D);
        int targetLocalZ = 1 + (int) Math.floor(unitDouble(regionSeed ^ 0xA24BAED4963EE407L) * 14.0D);
        return (x & 15) == targetLocalX && (z & 15) == targetLocalZ;
    }

    private static double unitDouble(long seed) {
        return (double) ((seed >>> 11) & ((1L << 53) - 1)) / (double) (1L << 53);
    }

    private static int floorDiv(int value, int divisor) {
        int quotient = value / divisor;
        int remainder = value % divisor;
        if (remainder != 0 && ((remainder < 0) != (divisor < 0))) {
            quotient--;
        }
        return quotient;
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