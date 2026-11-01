package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.HayPileBlock;
import net.satisfy.harvestfall.core.block.HayPileCarpetBlock;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import org.jetbrains.annotations.Nullable;

public class TownStackFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<LootTable> BARREL_LOOT = ResourceKey.create(Registries.LOOT_TABLE, Harvestfall.identifier("chests/barn"));
    private static final double TOWN_MARGIN = 14.0D;
    private static final int TRIES = 3;
    private static final double STACK_CHANCE = 0.45D;
    private static final double HAY_CHANCE = 0.4D;
    private static final double LOOT_CHANCE = 0.12D;
    private static final double LYING_CHANCE = 0.3D;
    private static final double CHEST_CHANCE = 0.25D;
    private static final int LOOSE_CARPETS = 4;

    public TownStackFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int chunkX = context.origin().getX() & ~15;
        int chunkZ = context.origin().getZ() & ~15;
        if (!HarvestfallRoadLayer.inTown(chunkX + 8, chunkZ + 8, TOWN_MARGIN)) {
            return false;
        }
        boolean placed = false;
        for (int i = 0; i < TRIES; i++) {
            if (random.nextDouble() >= STACK_CHANCE) {
                continue;
            }
            int x = chunkX + 2 + random.nextInt(12);
            int z = chunkZ + 2 + random.nextInt(12);
            BlockPos ground = surface(level, x, z);
            Direction road = roadSide(ground);
            if (road == null || !standable(level, ground, ground.getY())) {
                continue;
            }
            placed |= random.nextDouble() < HAY_CHANCE ? placeHay(level, random, ground, road) : placeBarrels(level, random, ground, road);
        }
        return placed;
    }

    private static boolean placeBarrels(WorldGenLevel level, RandomSource random, BlockPos ground, Direction road) {
        Direction along = random.nextBoolean() ? road.getClockWise() : road.getCounterClockWise();
        Direction back = road.getOpposite();
        int length = 2 + random.nextInt(2);
        int depth = 1 + random.nextInt(2);
        boolean placed = false;
        for (int row = 0; row < depth; row++) {
            for (int step = 0; step < length; step++) {
                BlockPos column = ground.relative(along, step).relative(back, row);
                if (!standable(level, surface(level, column.getX(), column.getZ()), ground.getY())) {
                    continue;
                }
                int height = 1 + (step < length - 1 && random.nextBoolean() ? 1 : 0) + (row == depth - 1 && step == 0 && random.nextInt(3) == 0 ? 1 : 0);
                for (int layer = 1; layer <= height; layer++) {
                    BlockPos pos = column.above(layer);
                    if (!RoadWallFeature.canReplace(level, pos)) {
                        break;
                    }
                    boolean chest = layer == 1 && row == 0 && random.nextDouble() < CHEST_CHANCE;
                    level.setBlock(pos, chest ? Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, road) : barrel(random, along), Block.UPDATE_CLIENTS);
                    if (random.nextDouble() < LOOT_CHANCE && level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container) {
                        container.setLootTable(BARREL_LOOT, random.nextLong());
                    }
                    placed = true;
                    if (chest) {
                        break;
                    }
                }
            }
        }
        return placed;
    }

    private static BlockState barrel(RandomSource random, Direction along) {
        Direction facing = random.nextDouble() < LYING_CHANCE ? (random.nextBoolean() ? along : along.getOpposite()) : Direction.UP;
        return Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, facing);
    }

    private static boolean placeHay(WorldGenLevel level, RandomSource random, BlockPos ground, Direction road) {
        Direction along = random.nextBoolean() ? road.getClockWise() : road.getCounterClockWise();
        Direction back = road.getOpposite();
        int length = 2 + random.nextInt(3);
        int depth = 2;
        boolean placed = false;
        for (int row = 0; row < depth; row++) {
            for (int step = 0; step < length; step++) {
                BlockPos column = ground.relative(along, step).relative(back, row);
                if (!standable(level, surface(level, column.getX(), column.getZ()), ground.getY())) {
                    continue;
                }
                boolean inner = step > 0 && step < length - 1;
                int halves = 2 + (row == 1 ? 1 : 0) + (inner ? 1 : 0) + (row == 1 && inner ? random.nextInt(2) : 0);
                placed |= placeHayColumn(level, column, halves);
            }
        }
        if (placed) {
            for (int i = 0; i < LOOSE_CARPETS; i++) {
                BlockPos spot = ground.relative(along, random.nextInt(length + 2) - 1).relative(back, random.nextInt(depth + 2) - 1);
                BlockPos floor = surface(level, spot.getX(), spot.getZ());
                if (standable(level, floor, ground.getY())) {
                    HayPileCarpetBlock.Style style = HayPileCarpetBlock.Style.values()[random.nextInt(HayPileCarpetBlock.Style.values().length)];
                    level.setBlock(floor.above(), ObjectRegistry.HAY_PILE_CARPET.get().defaultBlockState().setValue(HayPileCarpetBlock.STYLE, style), Block.UPDATE_CLIENTS);
                }
            }
        }
        return placed;
    }

    private static boolean placeHayColumn(WorldGenLevel level, BlockPos column, int halves) {
        int full = halves / 2;
        boolean placed = false;
        for (int layer = 1; layer <= full; layer++) {
            BlockPos pos = column.above(layer);
            if (!RoadWallFeature.canReplace(level, pos)) {
                return placed;
            }
            level.setBlock(pos, ObjectRegistry.HAY_PILE_BLOCK.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            placed = true;
        }
        BlockPos top = column.above(full + 1);
        if (halves % 2 == 1 && RoadWallFeature.canReplace(level, top)) {
            level.setBlock(top, ObjectRegistry.HAY_PILE.get().defaultBlockState().setValue(HayPileBlock.TYPE, SlabType.BOTTOM), Block.UPDATE_CLIENTS);
            placed = true;
        }
        return placed;
    }

    private static BlockPos surface(WorldGenLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1, z);
    }

    private static boolean standable(WorldGenLevel level, BlockPos ground, int y) {
        return ground.getY() == y && level.getBlockState(ground).is(Blocks.GRASS_BLOCK) && RoadWallFeature.canReplace(level, ground.above())
                && !HarvestfallRoadLayer.sample(ground.getX(), ground.getZ()).ground().isRoad();
    }

    @Nullable
    private static Direction roadSide(BlockPos ground) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos next = ground.relative(direction);
            if (HarvestfallRoadLayer.sample(next.getX(), next.getZ()).ground().isRoad()) {
                return direction;
            }
        }
        return null;
    }
}
