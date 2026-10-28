package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WindbreakFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_GAP = 2;
    private static final int MAX_GAP = 4;
    private static final int BORDER = MAX_GAP;
    private static final int SIZE = 16 + BORDER * 2;
    private static final int CELL = 8;
    private static final int SPACING = 10;
    private static final int ROW_REGION = 48;
    private static final double ROW_CHANCE = 0.21D;
    private static final double GAP_CHANCE = 0.4D;
    private static final long ROW_SALT = 0x3C6EF372FE94F82BL;
    private static final long PICK_SALT = 0xA54FF53A5F1D36F1L;

    public WindbreakFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int chunkX = context.origin().getX() & ~15;
        int chunkZ = context.origin().getZ() & ~15;
        if (!hasFieldNearby(chunkX, chunkZ)) {
            return false;
        }
        boolean[] field = new boolean[SIZE * SIZE];
        boolean[] open = new boolean[SIZE * SIZE];
        for (int dx = 0; dx < SIZE; dx++) {
            for (int dz = 0; dz < SIZE; dz++) {
                HarvestfallRoadLayer.Ground ground = HarvestfallRoadLayer.sample(chunkX - BORDER + dx, chunkZ - BORDER + dz).ground();
                field[dx * SIZE + dz] = ground.isField();
                open[dx * SIZE + dz] = ground == HarvestfallRoadLayer.Ground.NONE;
            }
        }
        Optional<Holder.Reference<ConfiguredFeature<?, ?>>> tree = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(ObjectRegistry.configuredFeatureKey("mesquite_tree"));
        if (tree.isEmpty()) {
            return false;
        }
        List<BlockPos> placed = new ArrayList<>();
        for (int cellX = 0; cellX < 16; cellX += CELL) {
            for (int cellZ = 0; cellZ < 16; cellZ += CELL) {
                BlockPos pick = pick(field, open, chunkX, chunkZ, cellX, cellZ);
                if (pick == null || random.nextDouble() < GAP_CHANCE || tooClose(placed, pick)) {
                    continue;
                }
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, pick.getX(), pick.getZ());
                BlockPos pos = new BlockPos(pick.getX(), y, pick.getZ());
                if (!level.getBlockState(pos.below()).is(BlockTags.DIRT) || !level.getBiome(pos).is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
                    continue;
                }
                if (tree.get().value().place(level, context.chunkGenerator(), random, pos)) {
                    placed.add(pos);
                }
            }
        }
        return !placed.isEmpty();
    }

    private static boolean hasFieldNearby(int chunkX, int chunkZ) {
        for (int dx = -BORDER; dx < 16 + BORDER; dx += 4) {
            for (int dz = -BORDER; dz < 16 + BORDER; dz += 4) {
                if (HarvestfallRoadLayer.sample(chunkX + dx, chunkZ + dz).ground().isField()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static BlockPos pick(boolean[] field, boolean[] open, int chunkX, int chunkZ, int cellX, int cellZ) {
        BlockPos best = null;
        long bestHash = Long.MAX_VALUE;
        for (int lx = cellX; lx < cellX + CELL; lx++) {
            for (int lz = cellZ; lz < cellZ + CELL; lz++) {
                int gx = lx + BORDER;
                int gz = lz + BORDER;
                if (!open[gx * SIZE + gz] || !isRowSpot(field, gx, gz)) {
                    continue;
                }
                int x = chunkX + lx;
                int z = chunkZ + lz;
                if (!hasRow(x, z)) {
                    continue;
                }
                long hash = HarvestfallRoadLayer.hash2D(x, z) ^ PICK_SALT;
                if (hash < bestHash) {
                    bestHash = hash;
                    best = new BlockPos(x, 0, z);
                }
            }
        }
        return best;
    }

    private static boolean isRowSpot(boolean[] field, int gx, int gz) {
        boolean near = false;
        for (int dx = -MAX_GAP; dx <= MAX_GAP; dx++) {
            for (int dz = -MAX_GAP; dz <= MAX_GAP; dz++) {
                if (!field[(gx + dx) * SIZE + gz + dz]) {
                    continue;
                }
                int distance = Math.max(Math.abs(dx), Math.abs(dz));
                if (distance < MIN_GAP) {
                    return false;
                }
                near = true;
            }
        }
        return near;
    }

    private static boolean hasRow(int x, int z) {
        long hash = HarvestfallRoadLayer.hash2D(Math.floorDiv(x, ROW_REGION), Math.floorDiv(z, ROW_REGION)) ^ ROW_SALT;
        return (hash >>> 11) * 0x1.0p-53 < ROW_CHANCE;
    }

    private static boolean tooClose(List<BlockPos> placed, BlockPos pos) {
        for (BlockPos other : placed) {
            if (Math.max(Math.abs(other.getX() - pos.getX()), Math.abs(other.getZ() - pos.getZ())) < SPACING) {
                return true;
            }
        }
        return false;
    }
}
