package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
import net.satisfy.harvestfall.core.block.HayPileCarpetBlock;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import org.jetbrains.annotations.Nullable;

public class FieldHayPileFeature extends Feature<NoneFeatureConfiguration> {
    private static final int TRIES = 2;
    private static final double PILE_CHANCE = 0.35D;
    private static final double ROW_CHANCE = 0.12D;
    private static final double LURKER_CHANCE = 0.25D;
    private static final double FRINGE_WIDTH = 0.45D;
    private static final double FRINGE_CHANCE = 0.7D;
    private static final int LOOSE_CARPETS = 3;

    public FieldHayPileFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int chunkX = context.origin().getX() & ~15;
        int chunkZ = context.origin().getZ() & ~15;
        if (random.nextDouble() < ROW_CHANCE) {
            return placeRow(level, random, chunkX + 8, chunkZ + 8);
        }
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

    private static boolean placeRow(WorldGenLevel level, RandomSource random, int centerX, int centerZ) {
        int count = 2 + random.nextInt(3);
        double spacing = 5.0D + random.nextDouble() * 1.5D;
        double angle = random.nextDouble() * Math.PI;
        double stepX = Math.cos(angle) * spacing;
        double stepZ = Math.sin(angle) * spacing;
        double start = -(count - 1) / 2.0D;
        boolean placed = false;
        for (int i = 0; i < count; i++) {
            double offset = start + i;
            int x = (int) Math.round(centerX + stepX * offset + (random.nextDouble() - 0.5D));
            int z = (int) Math.round(centerZ + stepZ * offset + (random.nextDouble() - 0.5D));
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
        double wobblePhaseA = random.nextDouble() * Math.PI * 2.0D;
        double wobblePhaseB = random.nextDouble() * Math.PI * 2.0D;
        int reach = (int) Math.ceil(radiusA) + 1;
        boolean placed = false;
        BlockPos core = null;
        double coreFalloff = 0.0D;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double a = (dx * cos + dz * sin - peakX) / radiusA;
                double b = (-dx * sin + dz * cos - peakZ) / radiusB;
                double theta = Math.atan2(b, a);
                double wobble = 1.0D + 0.12D * Math.sin(2.0D * theta + wobblePhaseA) + 0.08D * Math.sin(3.0D * theta + wobblePhaseB);
                double falloff = 1.0D - (a * a + b * b) / (wobble * wobble);
                int x = centerX + dx;
                int z = centerZ + dz;
                if (falloff <= 0.0D) {
                    if (falloff > -FRINGE_WIDTH && random.nextDouble() < FRINGE_CHANCE && isHarvested(level, x, z)) {
                        placed |= placeCarpet(level, random, x, z);
                    }
                    continue;
                }
                int halves = (int) Math.round(peak * Math.sqrt(falloff) * 2.0D);
                if (halves <= 0 || !isHarvested(level, x, z)) {
                    continue;
                }
                BlockPos bottom = placeColumn(level, x, z, halves);
                if (bottom != null) {
                    placed = true;
                    if (halves >= 2 && falloff > coreFalloff) {
                        core = bottom;
                        coreFalloff = falloff;
                    }
                }
            }
        }
        if (core != null && random.nextDouble() < LURKER_CHANCE) {
            BlockState state = level.getBlockState(core);
            if (state.is(ObjectRegistry.HAY_PILE.get()) && state.getValue(HayPileBlock.TYPE) == SlabType.DOUBLE) {
                level.setBlock(core, state.setValue(HayPileBlock.LURKING, true), Block.UPDATE_CLIENTS);
            }
        }
        if (placed) {
            for (int i = 0; i < LOOSE_CARPETS; i++) {
                double spread = radiusA + 1.0D + random.nextDouble() * 2.5D;
                double dir = random.nextDouble() * Math.PI * 2.0D;
                int x = centerX + (int) Math.round(Math.cos(dir) * spread);
                int z = centerZ + (int) Math.round(Math.sin(dir) * spread);
                if (isHarvested(level, x, z)) {
                    placeCarpet(level, random, x, z);
                }
            }
        }
        return placed;
    }

    @Nullable
    private static BlockPos placeColumn(WorldGenLevel level, int x, int z, int halves) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
        BlockPos bottom = pos.immutable();
        BlockState pile = ObjectRegistry.HAY_PILE.get().defaultBlockState();
        boolean placed = false;
        for (int remaining = halves; remaining > 0; remaining -= 2) {
            if (!level.getBlockState(pos).isAir()) {
                break;
            }
            SlabType type = remaining == 1 ? SlabType.BOTTOM : SlabType.DOUBLE;
            level.setBlock(pos, pile.setValue(HayPileBlock.TYPE, type), Block.UPDATE_CLIENTS);
            placed = true;
            pos.move(0, 1, 0);
        }
        return placed ? bottom : null;
    }

    private static boolean placeCarpet(WorldGenLevel level, RandomSource random, int x, int z) {
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
        if (!level.getBlockState(pos).isAir()) {
            return false;
        }
        int roll = random.nextInt(10);
        HayPileCarpetBlock.Style style = roll < 5 ? HayPileCarpetBlock.Style.FLAT : roll < 8 ? HayPileCarpetBlock.Style.STRANDS : HayPileCarpetBlock.Style.PLAIN;
        level.setBlock(pos, ObjectRegistry.HAY_PILE_CARPET.get().defaultBlockState().setValue(HayPileCarpetBlock.STYLE, style), Block.UPDATE_CLIENTS);
        return true;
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
