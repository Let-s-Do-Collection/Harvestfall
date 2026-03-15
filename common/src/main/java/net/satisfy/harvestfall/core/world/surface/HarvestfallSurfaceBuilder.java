package net.satisfy.harvestfall.core.world.surface;

import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public class HarvestfallSurfaceBuilder extends BiolithSurfaceBuilder {

    @Override
    public void generate(BiomeManager biomeManager, BlockColumn column, RandomSource rand, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        int localX = x & 15;
        int localZ = z & 15;
        int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);

        int heightNorth = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, Math.max(0, localZ - 1));
        int heightSouth = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, Math.min(15, localZ + 1));
        int heightWest = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, Math.max(0, localX - 1), localZ);
        int heightEast = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, Math.min(15, localX + 1), localZ);

        int localSlope = Math.max(
                Math.max(Math.abs(topY - heightNorth), Math.abs(topY - heightSouth)),
                Math.max(Math.abs(topY - heightWest), Math.abs(topY - heightEast))
        );

        int noiseRoughness = flatnessEstimate(x, z);
        boolean cliff = localSlope >= 3;
        boolean pathBlocked = localSlope >= 2 || noiseRoughness >= 6;

        PathSample rawPathSample = (cliff || pathBlocked) ? PathSample.NONE : stitchPathSample(x, z);
        FieldSample rawFieldSample = cliff ? FieldSample.NONE : computeFieldSample(x, z, rawPathSample);

        PathSample pathSample = rawPathSample;
        FieldSample fieldSample = rawFieldSample;

        if (localX == 0 || localX == 15 || localZ == 0 || localZ == 15) {
            PathSample northPath = (cliff || pathBlocked) ? PathSample.NONE : stitchPathSample(x, z - 1);
            PathSample southPath = (cliff || pathBlocked) ? PathSample.NONE : stitchPathSample(x, z + 1);
            PathSample westPath = (cliff || pathBlocked) ? PathSample.NONE : stitchPathSample(x - 1, z);
            PathSample eastPath = (cliff || pathBlocked) ? PathSample.NONE : stitchPathSample(x + 1, z);

            pathSample = pickByInfluence(
                    pickByInfluence(pathSample, northPath),
                    pickByInfluence(southPath, pickByInfluence(westPath, eastPath))
            );

            if (!cliff) {
                FieldSample northField = computeFieldSample(x, z - 1, northPath);
                FieldSample southField = computeFieldSample(x, z + 1, southPath);
                FieldSample westField = computeFieldSample(x - 1, z, westPath);
                FieldSample eastField = computeFieldSample(x + 1, z, eastPath);

                if (fieldSample.kind == FieldKind.NONE) {
                    if (northField.kind != FieldKind.NONE) fieldSample = northField;
                    if (southField.kind != FieldKind.NONE) fieldSample = southField;
                    if (westField.kind != FieldKind.NONE) fieldSample = westField;
                    if (eastField.kind != FieldKind.NONE) fieldSample = eastField;
                }
            }
        }

        RandomSource localRandom = RandomSource.create(hash2D(x, z) ^ 0x6A09E667F3BCC909L);

        int coarseLayers = 2 + rand.nextInt(2);
        int midStart = Math.max(0, topY - coarseLayers + 1);

        for (int y = 0; y <= topY; y++) {
            if (column.getBlock(y).is(Blocks.DEEPSLATE)) continue;
            boolean exposed = y == topY || column.getBlock(y + 1).isAir();

            if (y == topY) {
                if (pathSample.core) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT_PATH.get().defaultBlockState());
                } else if (pathSample.edge) {
                    column.setBlock(y, localRandom.nextInt(100) < 14 ? Blocks.ROOTED_DIRT.defaultBlockState() : ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                } else if (fieldSample.kind == FieldKind.HARVESTED_CORE) {
                    column.setBlock(y, ObjectRegistry.SPENT_FARMLAND.get().defaultBlockState());
                } else if (fieldSample.kind == FieldKind.HARVESTED_EDGE) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                } else if (fieldSample.kind == FieldKind.NORMAL_CORE) {
                    if (fieldSample.allowWater && fieldSample.waterCell) {
                        column.setBlock(y, Blocks.WATER.defaultBlockState());
                    } else {
                        column.setBlock(y, ObjectRegistry.DRIED_FARMLAND.get().defaultBlockState());
                    }
                } else if (fieldSample.kind == FieldKind.NORMAL_EDGE) {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                } else if (cliff) {
                    column.setBlock(y, rand.nextInt(100) < 35 ? ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState() : ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                }
                continue;
            }

            if (y >= midStart) {
                if (!cliff && (pathSample.influence > 0.08F || fieldSample.kind != FieldKind.NONE)) {
                    if (fieldSample.kind == FieldKind.NORMAL_EDGE || fieldSample.kind == FieldKind.HARVESTED_EDGE) {
                        column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                        continue;
                    }

                    if (fieldSample.kind == FieldKind.NORMAL_CORE || fieldSample.kind == FieldKind.HARVESTED_CORE) {
                        column.setBlock(y, Blocks.DIRT.defaultBlockState());
                        continue;
                    }

                    if (pathSample.influence > 0.08F) {
                        column.setBlock(y, localRandom.nextInt(100) < (pathSample.core ? 10 : 12) ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
                        continue;
                    }
                }

                if (cliff) {
                    if (rand.nextInt(100) < 30) {
                        column.setBlock(y, ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState());
                    } else {
                        if (exposed && rand.nextInt(100) < 40) {
                            column.setBlock(y, ObjectRegistry.MOSSY_SUNBAKED_STONE.get().defaultBlockState());
                        } else {
                            column.setBlock(y, ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());
                        }
                    }
                } else {
                    column.setBlock(y, ObjectRegistry.DRIED_DIRT.get().defaultBlockState());
                }
                continue;
            }

            int randomValue = rand.nextInt(100);
            if (randomValue < 60) {
                if (exposed && rand.nextInt(100) < 44) {
                    column.setBlock(y, rand.nextBoolean() ? ObjectRegistry.MOSSY_COBBLED_SUNBAKED_STONE.get().defaultBlockState() : ObjectRegistry.MOSSY_SUNBAKED_STONE.get().defaultBlockState());
                } else {
                    column.setBlock(y, ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());
                }
            } else if (randomValue < 85) {
                column.setBlock(y, ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState());
            } else {
                column.setBlock(y, Blocks.STONE.defaultBlockState());
            }
        }
    }

    private static PathSample stitchPathSample(int x, int z) {
        PathSample center = computePathSample(x, z);
        if (center.core || center.edge) return center;

        PathSample north = computePathSample(x, z - 1);
        PathSample south = computePathSample(x, z + 1);
        PathSample west = computePathSample(x - 1, z);
        PathSample east = computePathSample(x + 1, z);

        float neighborInfluence = Math.max(Math.max(north.influence, south.influence), Math.max(west.influence, east.influence));
        if (neighborInfluence < 0.26F) return center;

        boolean neighborCore = north.core || south.core || west.core || east.core;
        boolean neighborEdge = north.edge || south.edge || west.edge || east.edge;
        if (!neighborCore && !neighborEdge) return center;

        return new PathSample(false, true, center.signedDistance, center.along, center.coreWidth, center.edgeWidth, neighborInfluence * 0.92F);
    }

    private static PathSample computePathSample(int x, int z) {
        int regionSize = 512;
        int regionX = floorDiv(x, regionSize);
        int regionZ = floorDiv(z, regionSize);

        long regionSeed = hash2D(regionX, regionZ) ^ 0xBB67AE8584CAA73BL;

        PathParams aParams = pathParams(regionSeed, regionX, regionZ, regionSize, 0);
        PathSample a = lineSample(aParams, x, z, 0);

        PathParams bParams = pathParams(regionSeed, regionX, regionZ, regionSize, 1);
        PathSample b = lineSample(bParams, x, z, 1);

        boolean third = ((hash2D(regionX * 29 + 11, regionZ * 23 - 7) ^ regionSeed) & 255L) < 140L;
        PathSample c = PathSample.NONE;
        PathParams cParams = null;
        if (third) {
            cParams = pathParams(regionSeed, regionX, regionZ, regionSize, 2);
            c = lineSample(cParams, x, z, 2);
        }

        PathSample main = pickByInfluence(pickByInfluence(a, b), c);

        PathSample branchA = branchSample(aParams, a, x, z, 0);
        PathSample branchB = branchSample(bParams, b, x, z, 1);
        PathSample merged = pickByInfluence(pickByInfluence(main, branchA), branchB);

        if (third && cParams != null) {
            PathSample branchC = branchSample(cParams, c, x, z, 2);
            merged = pickByInfluence(merged, branchC);
        }

        return merged;
    }

    private static PathSample pickByInfluence(PathSample a, PathSample b) {
        return b.influence > a.influence ? b : a;
    }

    private static PathSample lineSample(PathParams params, int x, int z, int index) {
        float dx = x - params.centerX;
        float dz = z - params.centerZ;

        float along = dx * params.dirX + dz * params.dirZ;

        float signedDistance = dx * params.perpX + dz * params.perpZ - params.offset;

        float meander = valueNoise(x + 1907 + index * 7919, z - 3329 - index * 3571, 34) * 2.85F;
        signedDistance += meander;

        float presenceNoise = valueNoise((int) along + 8111 + index * 1783, (params.regionX * 31 + params.regionZ * 17) + 5221 - index * 2909, 256);
        float gate = smoothstep(0.04F, 0.78F, (presenceNoise + 1.0F) * 0.5F);

        float thicknessNoise = valueNoise(x - 7711 + index * 1543, z + 5519 - index * 2459, 64) * 0.55F;
        float ragged = valueNoise(x + 4139 - index * 9281, z - 1123 + index * 1879, 26) * 0.55F;

        float coreWidth = Math.max(0.80F, (params.baseCore + thicknessNoise) + Math.max(0.0F, ragged * 0.28F));
        float edgeWidth = Math.max(coreWidth + 0.95F, (params.baseEdge + thicknessNoise) + Math.max(0.0F, ragged));

        float gapNoise = valueNoise(x + 4123 - index * 9001, z - 28411 + index * 3001, 160);
        float gapFade = 1.0F - smoothstep(0.18F, 0.62F, (gapNoise + 1.0F) * 0.5F);

        float fade = Mth.clamp(gate * (0.90F + 0.10F * gapFade), 0.0F, 1.0F);
        float widthFade = fade * fade;

        float absDist = Math.abs(signedDistance);

        boolean core = absDist <= coreWidth * widthFade;
        boolean edge = !core && absDist <= edgeWidth * widthFade;

        float influence = smoothstep(edgeWidth + 18.0F, edgeWidth + 2.0F, absDist) * fade;

        return new PathSample(core, edge, signedDistance, along, coreWidth, edgeWidth, influence);
    }

    private static PathSample branchSample(PathParams mainParams, PathSample mainSample, int x, int z, int index) {
        if (mainSample.influence < 0.18F) return PathSample.NONE;

        float absMain = Math.abs(mainSample.signedDistance);
        if (absMain > mainSample.edgeWidth + 2.0F) return PathSample.NONE;

        int armInterval = 64;
        int segment = floorDiv((int) mainSample.along, armInterval);

        long segmentSeed = hash2D(mainParams.regionX * 127 + segment * 13 + index * 101, mainParams.regionZ * 131 - segment * 17 - index * 73) ^ (hash2D(mainParams.regionX, mainParams.regionZ) * 3L);
        if ((segmentSeed & 255L) > 105L) return PathSample.NONE;

        boolean toPositive = ((segmentSeed >>> 8) & 1L) == 0L;
        boolean mainPositive = mainSample.signedDistance >= 0.0F;
        if (toPositive != mainPositive) return PathSample.NONE;

        float anchorAlong = segment * armInterval + armInterval * 0.5F;

        float anchorX = mainParams.centerX + mainParams.dirX * anchorAlong + mainParams.perpX * mainParams.offset;
        float anchorZ = mainParams.centerZ + mainParams.dirZ * anchorAlong + mainParams.perpZ * mainParams.offset;

        float baseAngleNoise = hashToUnit(segmentSeed ^ 0xC6BC279692B5C323L) * 0.65F;
        float branchAngle = (Mth.PI * 0.5F) + baseAngleNoise;
        float sin = Mth.sin(branchAngle);
        float cos = Mth.cos(branchAngle);

        float branchDirX = mainParams.dirX * cos + mainParams.perpX * sin;
        float branchDirZ = mainParams.dirZ * cos + mainParams.perpZ * sin;

        float branchPerpX = -branchDirZ;
        float branchPerpZ = branchDirX;

        float dx = x - anchorX;
        float dz = z - anchorZ;

        float along = dx * branchDirX + dz * branchDirZ;
        if (along < 0.0F) return PathSample.NONE;

        float length = 34.0F + ((segmentSeed >>> 16) & 31L);
        if (along > length) return PathSample.NONE;

        float signedDistance = dx * branchPerpX + dz * branchPerpZ;

        float lateralMeander = valueNoise(x + 6113 + index * 1999, z - 7331 - index * 3001, 20) * 1.55F;
        signedDistance += lateralMeander;

        float coreWidth = 0.65F + ((segmentSeed >>> 24) & 15L) * 0.03F;
        float edgeWidth = coreWidth + 1.05F + ((segmentSeed >>> 32) & 15L) * 0.04F;

        float startFade = smoothstep(0.0F, 8.0F, along);
        float endFade = 1.0F - smoothstep(length - 10.0F, length, along);
        float fade = Mth.clamp(startFade * endFade, 0.0F, 1.0F);
        float widthFade = fade * fade;

        float absDist = Math.abs(signedDistance);

        boolean core = absDist <= coreWidth * widthFade;
        boolean edge = !core && absDist <= edgeWidth * widthFade;

        float influence = smoothstep(edgeWidth + 12.0F, edgeWidth + 1.0F, absDist) * fade;

        return new PathSample(core, edge, signedDistance, along, coreWidth, edgeWidth, influence);
    }

    private static FieldSample computeFieldSample(int x, int z, PathSample pathSample) {
        if (pathSample.core || pathSample.edge) return FieldSample.NONE;

        float absDistToPath = Math.abs(pathSample.signedDistance);
        if (pathSample.influence > 0.18F && absDistToPath <= pathSample.edgeWidth + 1.2F) return FieldSample.NONE;

        float maxFromPath = (pathSample.edgeWidth + 28.0F) + valueNoise(x + 771, z - 991, 48) * 12.0F;
        if (absDistToPath > maxFromPath) return FieldSample.NONE;

        FieldDefinition field = nearestFieldDefinition(x, z);
        if (!field.present) return FieldSample.NONE;

        float warpX = valueNoise(x + 14117, z - 19031, 20) * 6.5F;
        float warpZ = valueNoise(x - 22001, z + 9011, 20) * 6.5F;

        float localX = (x + warpX) - field.centerX;
        float localZ = (z + warpZ) - field.centerZ;

        float cos = Mth.cos(field.angle);
        float sin = Mth.sin(field.angle);

        float rx = localX * cos - localZ * sin;
        float rz = localX * sin + localZ * cos;

        float normX = rx / field.radiusA;
        float normZ = rz / field.radiusB;

        float base = Mth.sqrt(normX * normX + normZ * normZ);

        float edgeNoise = valueNoise(x + 7319, z - 9911, 14) * 0.22F
                + valueNoise(x - 311, z + 551, 7) * 0.16F
                + valueNoise(x + 4109, z - 7103, 4) * 0.10F;

        float limit = 1.0F + edgeNoise;
        float fringe = 0.12F + (valueNoise(x + 9001, z - 3001, 6) + 1.0F) * 0.5F * 0.06F;

        if (base > limit + fringe) return FieldSample.NONE;

        float edgeNorm = field.edge / Math.max(6.0F, Math.min(field.radiusA, field.radiusB));
        float coreLimit = 1.0F - edgeNorm;

        float coreNoise = valueNoise(x + 551, z - 771, 11) * 0.08F + valueNoise(x - 1551, z + 1771, 6) * 0.06F;
        boolean core = base <= (coreLimit + edgeNoise * 0.32F + coreNoise);

        if (field.harvested) {
            return new FieldSample(core ? FieldKind.HARVESTED_CORE : FieldKind.HARVESTED_EDGE, false, false);
        }

        boolean waterCell = false;
        boolean allowWater = false;

        if (core) {
            boolean deepInside = base <= (coreLimit - 0.12F);
            if (deepInside && field.flatness <= 1) {
                long h = hash2D(floorDiv(x, 3), floorDiv(z, 3)) ^ 0x3C6EF372FE94F82AL;
                int m = (int) (h & 31);
                waterCell = m == 0 || m == 1;
                allowWater = true;
            }
        }

        return new FieldSample(core ? FieldKind.NORMAL_CORE : FieldKind.NORMAL_EDGE, waterCell, allowWater);
    }

    private static FieldDefinition nearestFieldDefinition(int x, int z) {
        int cellSize = 96;
        int cellX = floorDiv(x, cellSize);
        int cellZ = floorDiv(z, cellSize);

        FieldDefinition best = FieldDefinition.NONE;
        float bestScore = Float.MAX_VALUE;

        for (int offsetX = -2; offsetX <= 2; offsetX++) {
            for (int offsetZ = -2; offsetZ <= 2; offsetZ++) {
                int gridX = cellX + offsetX;
                int gridZ = cellZ + offsetZ;

                long baseSeed = hash2D(gridX, gridZ) ^ 0x8F5A1C2D3E4B6A79L;

                for (int variant = 0; variant < 2; variant++) {
                    long seed = baseSeed ^ (0x9E3779B97F4A7C15L + (long) variant * 0xD6E8FEB86659FD93L);

                    float presence = hash01(seed ^ 0xA0761D6478BD642FL);
                    if (presence < 0.20F) continue;

                    float jitterX = (hash01(seed ^ 0xE7037ED1A0B428DBL) - 0.5F) * (cellSize * 0.95F);
                    float jitterZ = (hash01(seed ^ 0x8EBC6AF09C88C6E3L) - 0.5F) * (cellSize * 0.95F);

                    float centerX = gridX * cellSize + cellSize * 0.5F + jitterX;
                    float centerZ = gridZ * cellSize + cellSize * 0.5F + jitterZ;

                    float sizePick = hash01(seed ^ 0xD2B74407B1CE6E93L);
                    float radiusA = (10.0F + sizePick * 22.0F) * 1.25F;
                    float radiusB = (9.0F + hash01(seed ^ 0xCA5A826395121157L) * 20.0F) * 1.25F;

                    radiusA = Mth.clamp(radiusA, 11.0F, 36.0F);
                    radiusB = Mth.clamp(radiusB, 10.0F, 32.0F);

                    float edge = 2.6F + hash01(seed ^ 0x9E3779B97F4A7C15L) * 5.6F;

                    boolean harvested = hash01(seed ^ 0xC2B2AE3D27D4EB4FL) > 0.58F;

                    float angle = hash01(seed ^ 0x165667B19E3779F9L) * (Mth.PI * 2.0F);

                    float dx = x - centerX;
                    float dz = z - centerZ;

                    float approx = Mth.sqrt(dx * dx + dz * dz) - Math.max(radiusA, radiusB);
                    if (approx < bestScore) {
                        int flatness = flatnessEstimate(x, z);
                        bestScore = approx;
                        best = new FieldDefinition(true, harvested, centerX, centerZ, angle, radiusA, radiusB, edge, flatness);
                    }
                }
            }
        }

        return best;
    }

    private static int flatnessEstimate(int x, int z) {
        int a = (int) (valueNoise(x + 41011, z - 21011, 12) * 4.0F);
        int b = (int) (valueNoise(x - 12011, z + 33011, 12) * 4.0F);
        return Math.abs(a) + Math.abs(b);
    }

    private record PathParams(int regionX, int regionZ, float centerX, float centerZ, float dirX, float dirZ, float perpX, float perpZ, float offset, float baseCore, float baseEdge) {
    }

    private static PathParams pathParams(long regionSeed, int regionX, int regionZ, int regionSize, int index) {
        long seed = regionSeed ^ (0x9E3779B97F4A7C15L + (long) index * 0xD6E8FEB86659FD93L);
        RandomSource random = RandomSource.create(seed);

        float angle = (random.nextInt(3600) / 3600.0F) * (Mth.PI * 2.0F);
        float dirX = Mth.cos(angle);
        float dirZ = Mth.sin(angle);
        float perpX = -dirZ;
        float perpZ = dirX;

        float centerX = regionX * regionSize + regionSize * 0.5F;
        float centerZ = regionZ * regionSize + regionSize * 0.5F;

        float offset = (random.nextFloat() - 0.5F) * (regionSize * 0.85F);

        float baseCore = 0.98F + random.nextFloat() * 0.62F;
        float baseEdge = baseCore + 1.12F + random.nextFloat() * 1.05F;

        return new PathParams(regionX, regionZ, centerX, centerZ, dirX, dirZ, perpX, perpZ, offset, baseCore, baseEdge);
    }

    private record PathSample(boolean core, boolean edge, float signedDistance, float along, float coreWidth, float edgeWidth, float influence) {
        private static final PathSample NONE = new PathSample(false, false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
    }

    private record FieldSample(FieldKind kind, boolean waterCell, boolean allowWater) {
        private static final FieldSample NONE = new FieldSample(FieldKind.NONE, false, false);
    }

    private record FieldDefinition(boolean present, boolean harvested, float centerX, float centerZ, float angle, float radiusA, float radiusB, float edge, int flatness) {
        private static final FieldDefinition NONE = new FieldDefinition(false, false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0);
    }

    private enum FieldKind {
        NONE,
        HARVESTED_CORE,
        HARVESTED_EDGE,
        NORMAL_CORE,
        NORMAL_EDGE
    }

    private static float valueNoise(int x, int z, int scale) {
        int gridX = floorDiv(x, scale);
        int gridZ = floorDiv(z, scale);

        float fx = (x - gridX * scale) / (float) scale;
        float fz = (z - gridZ * scale) / (float) scale;

        float v00 = hashToUnit(hash2D(gridX, gridZ));
        float v10 = hashToUnit(hash2D(gridX + 1, gridZ));
        float v01 = hashToUnit(hash2D(gridX, gridZ + 1));
        float v11 = hashToUnit(hash2D(gridX + 1, gridZ + 1));

        float sx = smooth(fx);
        float sz = smooth(fz);

        float ix0 = Mth.lerp(sx, v00, v10);
        float ix1 = Mth.lerp(sx, v01, v11);
        return Mth.lerp(sz, ix0, ix1);
    }

    private static int floorDiv(int value, int divisor) {
        int r = value / divisor;
        int m = value % divisor;
        return (m != 0 && ((m ^ divisor) < 0)) ? r - 1 : r;
    }

    private static float smooth(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = Mth.clamp((x - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static long hash2D(int x, int z) {
        long h = 0x9E3779B97F4A7C15L;
        h ^= (long) x * 0xC2B2AE3D27D4EB4FL;
        h = (h << 27) | (h >>> 37);
        h ^= (long) z * 0x165667B19E3779F9L;
        h *= 0xD6E8FEB86659FD93L;
        h ^= (h >>> 33);
        return h;
    }

    private static float hashToUnit(long h) {
        long v = (h >>> 11) & 0x1FFFFFL;
        return (v / 1048575.0F) * 2.0F - 1.0F;
    }

    private static float hash01(long h) {
        return (hashToUnit(h) + 1.0F) * 0.5F;
    }
}