package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.satisfy.harvestfall.core.block.HayPileBlock;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

public class FieldHayPileFeature extends Feature<NoneFeatureConfiguration> {
    private static final int TRIES = 2;
    private static final double PILE_CHANCE = 0.35D;
    private static final double INFESTED_CHANCE = 0.15D;

    public FieldHayPileFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int chunkX = context.origin().getX() & ~15;
        int chunkZ = context.origin().getZ() & ~15;
        boolean placed = false;
        for (int i = 0; i < TRIES; i++) {
            if (random.nextDouble() >= PILE_CHANCE) {
                continue;
            }
            int x = chunkX + 2 + random.nextInt(12);
            int z = chunkZ + 2 + random.nextInt(12);
            placed |= placePile(level, random, x, z);
        }
        return placed;
    }

    private static boolean placePile(WorldGenLevel level, RandomSource random, int centerX, int centerZ) {
        if (!isHarvested(level, centerX, centerZ)) {
            return false;
        }
        double radiusA = 1.6D + random.nextDouble() * 1.6D;
        double radiusB = 1.3D + random.nextDouble() * 1.2D;
        double angle = random.nextDouble() * Math.PI;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double peak = 1.5D + random.nextDouble() * 1.5D;
        double peakX = (random.nextDouble() - 0.5D) * radiusA * 0.6D;
        double peakZ = (random.nextDouble() - 0.5D) * radiusB * 0.6D;
        int reach = (int) Math.ceil(radiusA);
        boolean placed = false;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double a = (dx * cos + dz * sin - peakX) / radiusA;
                double b = (-dx * sin + dz * cos - peakZ) / radiusB;
                double falloff = 1.0D - (a * a + b * b);
                if (falloff <= 0.0D) {
                    continue;
                }
                double height = peak * Math.sqrt(falloff) + (random.nextDouble() - 0.5D) * 0.6D;
                int halves = (int) Math.round(height * 2.0D);
                if (halves <= 0 || !isHarvested(level, centerX + dx, centerZ + dz)) {
                    continue;
                }
                placed |= placeColumn(level, random, centerX + dx, centerZ + dz, halves);
            }
        }
        return placed;
    }

    private static boolean placeColumn(WorldGenLevel level, RandomSource random, int x, int z, int halves) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
        BlockState pile = ObjectRegistry.HAY_PILE.get().defaultBlockState();
        boolean placed = false;
        for (int remaining = halves; remaining > 0; remaining -= 2) {
            if (!level.getBlockState(pos).isAir()) {
                return placed;
            }
            if (remaining == 1) {
                level.setBlock(pos, pile.setValue(HayPileBlock.TYPE, SlabType.BOTTOM), Block.UPDATE_CLIENTS);
            } else {
                level.setBlock(pos, pile.setValue(HayPileBlock.TYPE, SlabType.DOUBLE).setValue(HayPileBlock.LURKING, random.nextDouble() < INFESTED_CHANCE), Block.UPDATE_CLIENTS);
            }
            placed = true;
            pos.move(Direction.UP);
        }
        return placed;
    }

    private static boolean isHarvested(WorldGenLevel level, int x, int z) {
        HarvestfallRoadLayer.Ground ground = HarvestfallRoadLayer.sample(x, z).ground();
        if (ground != HarvestfallRoadLayer.Ground.FIELD_SPENT && ground != HarvestfallRoadLayer.Ground.FIELD_PARCHED) {
            return false;
        }
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
        BlockState below = level.getBlockState(new BlockPos(x, y - 1, z));
        return below.is(ObjectRegistry.SPENT_FARMLAND.get()) || below.is(ObjectRegistry.PARCHED_FARMLAND.get());
    }
}
