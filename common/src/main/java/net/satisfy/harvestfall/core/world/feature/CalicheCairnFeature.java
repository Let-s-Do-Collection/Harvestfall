package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

public class CalicheCairnFeature extends Feature<NoneFeatureConfiguration> {
    private static final double LOAM_CHANCE = 0.8D;
    private static final double SLAB_CAP_CHANCE = 0.5D;
    private static final int MAX_STEP = 1;

    public CalicheCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int centerX = context.origin().getX();
        int centerZ = context.origin().getZ();
        int groundY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, centerX, centerZ) - 1;
        double radius = 1.2D + random.nextDouble() * 1.0D;
        int reach = (int) Math.ceil(radius);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (dx * dx + dz * dz > radius * radius) {
                    continue;
                }
                int x = centerX + dx;
                int z = centerZ + dz;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                if (Math.abs(y - groundY) > MAX_STEP || !isGround(level, x, y, z)) {
                    return false;
                }
            }
        }
        double peak = 2.0D + random.nextDouble() * 2.0D;
        int top = groundY;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz) / radius;
                if (distance > 1.0D) {
                    continue;
                }
                double jitter = random.nextDouble() * 0.6D - 0.3D;
                int height = (int) Math.round(peak * (1.0D - distance * distance) + jitter);
                if (height <= 0) {
                    continue;
                }
                int x = centerX + dx;
                int z = centerZ + dz;
                int base = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                for (int i = 0; i < height; i++) {
                    BlockPos pos = new BlockPos(x, base + i, z);
                    if (!level.getBlockState(pos).canBeReplaced()) {
                        break;
                    }
                    level.setBlock(pos, stone(random), Block.UPDATE_CLIENTS);
                    top = Math.max(top, base + i);
                }
            }
        }
        if (random.nextDouble() < SLAB_CAP_CHANCE) {
            BlockPos cap = new BlockPos(centerX, top + 1, centerZ);
            if (level.getBlockState(cap).canBeReplaced()) {
                level.setBlock(cap, slab(random), Block.UPDATE_CLIENTS);
            }
        }
        if (random.nextDouble() < LOAM_CHANCE) {
            placeLoam(level, random, centerX, groundY, centerZ);
        }
        return true;
    }

    private static void placeLoam(WorldGenLevel level, RandomSource random, int centerX, int topY, int centerZ) {
        int depth = 4 + random.nextInt(4);
        double topRadius = 0.8D + random.nextDouble() * 0.6D;
        double bottomRadius = 2.5D + random.nextDouble() * 1.5D;
        double driftX = random.nextDouble() * 2.0D - 1.0D;
        double driftZ = random.nextDouble() * 2.0D - 1.0D;
        BlockState loam = ObjectRegistry.PARCHED_LOAM.get().defaultBlockState();
        for (int layer = 0; layer < depth; layer++) {
            double progress = (double) layer / (depth - 1);
            double radius = topRadius + (bottomRadius - topRadius) * Math.sqrt(progress);
            double offsetX = driftX * progress;
            double offsetZ = driftZ * progress;
            int reach = (int) Math.ceil(radius + 1.0D);
            int y = topY - layer;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double ax = dx - offsetX;
                    double az = dz - offsetZ;
                    double edge = radius + random.nextDouble() * 0.8D - 0.4D;
                    if (ax * ax + az * az > edge * edge) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(centerX + dx, y, centerZ + dz);
                    if (isReplaceable(level.getBlockState(pos)) && !level.getBlockState(pos.above()).isAir()) {
                        level.setBlock(pos, loam, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    private static boolean isGround(WorldGenLevel level, int x, int y, int z) {
        if (HarvestfallRoadLayer.sample(x, z).ground() != HarvestfallRoadLayer.Ground.NONE) {
            return false;
        }
        return level.getBlockState(new BlockPos(x, y, z)).is(BlockTags.DIRT);
    }

    private static boolean isReplaceable(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(ObjectRegistry.CALICHE.get());
    }

    private static BlockState stone(RandomSource random) {
        int roll = random.nextInt(4);
        Block block = roll < 2 ? ObjectRegistry.COBBLED_CALICHE.get() : roll == 2 ? ObjectRegistry.MOSSY_COBBLED_CALICHE.get() : ObjectRegistry.CALICHE.get();
        return block.defaultBlockState();
    }

    private static BlockState slab(RandomSource random) {
        Block block = random.nextBoolean() ? ObjectRegistry.COBBLED_CALICHE_SLAB.get() : ObjectRegistry.MOSSY_COBBLED_CALICHE_SLAB.get();
        return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
    }
}
