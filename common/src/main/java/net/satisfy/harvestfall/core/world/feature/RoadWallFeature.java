package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.satisfy.harvestfall.core.block.CandlelitLanternBlock;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

import java.util.List;
import java.util.function.Supplier;

public class RoadWallFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SEGMENT_SIZE = 7;
    private static final double SEGMENT_CHANCE = 0.2D;
    private static final double GAP_CHANCE = 0.12D;
    private static final double CAP_CHANCE = 0.45D;
    private static final double BUSH_CHANCE = 0.22D;
    private static final double LAMP_CHANCE = 0.025D;
    private static final int LAMP_SPACING = 20;
    private static final List<Supplier<? extends Block>> FULL_BLOCKS = List.of(ObjectRegistry.CALICHE, ObjectRegistry.COBBLED_CALICHE, ObjectRegistry.CHISELED_CALICHE, ObjectRegistry.CALICHE_BRICKS, ObjectRegistry.CRACKED_CALICHE_BRICKS, ObjectRegistry.POLISHED_CALICHE, ObjectRegistry.MOSSY_CALICHE_BRICKS, ObjectRegistry.MOSSY_COBBLED_CALICHE);
    private static final List<Supplier<? extends Block>> SLABS = List.of(ObjectRegistry.CALICHE_SLAB, ObjectRegistry.COBBLED_CALICHE_SLAB, ObjectRegistry.CALICHE_BRICK_SLAB, ObjectRegistry.MOSSY_CALICHE_BRICK_SLAB, ObjectRegistry.MOSSY_COBBLED_CALICHE_SLAB);
    private static final List<Supplier<? extends Block>> STAIRS = List.of(ObjectRegistry.CALICHE_STAIRS, ObjectRegistry.COBBLED_CALICHE_STAIRS, ObjectRegistry.CALICHE_BRICK_STAIRS, ObjectRegistry.MOSSY_CALICHE_BRICK_STAIRS, ObjectRegistry.MOSSY_COBBLED_CALICHE_STAIRS);
    private static final List<Supplier<? extends Block>> POSTS = List.of(ObjectRegistry.CALICHE_WALL, ObjectRegistry.COBBLED_CALICHE_WALL, ObjectRegistry.CALICHE_BRICK_WALL, ObjectRegistry.MOSSY_CALICHE_BRICK_WALL, ObjectRegistry.MOSSY_COBBLED_CALICHE_WALL, ObjectRegistry.MESQUITE_FENCE);

    public RoadWallFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int minX = origin.getX() & ~15;
        int minZ = origin.getZ() & ~15;
        boolean placed = false;
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                placed |= placeColumn(level, minX + localX, minZ + localZ);
            }
        }
        return placed;
    }

    private static boolean placeColumn(WorldGenLevel level, int x, int z) {
        int groundY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
        BlockPos ground = new BlockPos(x, groundY, z);
        if (!level.getBlockState(ground).is(Blocks.GRASS_BLOCK) || !besideRoadEdge(level, ground)) {
            return false;
        }
        if (unit(x, z, 0x1F83D9ABFB41BD6BL) < LAMP_CHANCE && placeLamp(level, ground)) {
            return true;
        }
        if (unit(Math.floorDiv(x, SEGMENT_SIZE), Math.floorDiv(z, SEGMENT_SIZE), 0x3C6EF372FE94F82BL) > SEGMENT_CHANCE || unit(x, z, 0xA54FF53A5F1D36F1L) < GAP_CHANCE) {
            return false;
        }

        RandomSource random = RandomSource.create(HarvestfallRoadLayer.hash2D(x, z) ^ 0x510E527FADE682D1L);
        BlockPos.MutableBlockPos pos = ground.mutable().move(Direction.UP);
        if (!canReplace(level, pos)) {
            return false;
        }
        level.setBlock(pos, wallBlock(random), Block.UPDATE_CLIENTS);

        pos.move(Direction.UP);
        if (canReplace(level, pos)) {
            if (random.nextDouble() < CAP_CHANCE) {
                level.setBlock(pos, capBlock(random), Block.UPDATE_CLIENTS);
            } else if (random.nextDouble() < BUSH_CHANCE) {
                level.setBlock(pos, leaves(), Block.UPDATE_CLIENTS);
            }
        }

        if (random.nextDouble() < BUSH_CHANCE) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos bush = ground.relative(side).above();
            if (level.getBlockState(bush.below()).is(Blocks.GRASS_BLOCK) && !besideRoad(level, bush.below())) {
                for (int step = 0; step < 1 + random.nextInt(2) && canReplace(level, bush.above(step)); step++) {
                    level.setBlock(bush.above(step), leaves(), Block.UPDATE_CLIENTS);
                }
            }
        }
        return true;
    }

    private static boolean placeLamp(WorldGenLevel level, BlockPos ground) {
        for (int step = 1; step <= 4; step++) {
            if (!canReplace(level, ground.above(step))) {
                return false;
            }
        }
        int chunkX = ground.getX() & ~15;
        int chunkZ = ground.getZ() & ~15;
        BlockPos from = new BlockPos(Math.max(ground.getX() - LAMP_SPACING, chunkX - 16), ground.getY() - 4, Math.max(ground.getZ() - LAMP_SPACING, chunkZ - 16));
        BlockPos to = new BlockPos(Math.min(ground.getX() + LAMP_SPACING, chunkX + 31), ground.getY() + 8, Math.min(ground.getZ() + LAMP_SPACING, chunkZ + 31));
        for (BlockPos near : BlockPos.betweenClosed(from, to)) {
            if (level.getBlockState(near).is(ObjectRegistry.CANDLELIT_LANTERN.get())) {
                return false;
            }
        }
        level.setBlock(ground.above(1), ObjectRegistry.CALICHE_BRICK_WALL.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(2), ObjectRegistry.MESQUITE_FENCE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(3), ObjectRegistry.MESQUITE_FENCE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(4), ObjectRegistry.CANDLELIT_LANTERN.get().defaultBlockState().setValue(CandlelitLanternBlock.LIT, true), Block.UPDATE_CLIENTS);
        return true;
    }

    private static boolean besideRoadEdge(WorldGenLevel level, BlockPos ground) {
        boolean coarse = false;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                if (offsetX == 0 && offsetZ == 0) {
                    continue;
                }
                for (int offsetY = -1; offsetY <= 1; offsetY++) {
                    BlockState state = level.getBlockState(ground.offset(offsetX, offsetY, offsetZ));
                    if (isTrack(state)) {
                        return false;
                    }
                    if (state.is(ObjectRegistry.COARSE_PARCHED_DIRT.get()) && (offsetX == 0 || offsetZ == 0)) {
                        coarse = true;
                    }
                }
            }
        }
        return coarse;
    }

    private static boolean besideRoad(WorldGenLevel level, BlockPos ground) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState state = level.getBlockState(ground.relative(direction));
            if (isTrack(state) || state.is(ObjectRegistry.COARSE_PARCHED_DIRT.get())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTrack(BlockState state) {
        return state.is(ObjectRegistry.PARCHED_DIRT_PATH.get()) || state.is(ObjectRegistry.PARCHED_DIRT_PATH_SLAB.get())
                || state.is(ObjectRegistry.PARCHED_DIRT_SLAB.get())
                || state.is(Blocks.FARMLAND) || state.is(ObjectRegistry.PARCHED_FARMLAND.get()) || state.is(ObjectRegistry.SPENT_FARMLAND.get())
                || state.is(Blocks.GREEN_WOOL) || state.is(Blocks.PURPLE_WOOL);
    }

    private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || (state.canBeReplaced() && state.getFluidState().isEmpty());
    }

    private static BlockState wallBlock(RandomSource random) {
        if (random.nextInt(100) < 4) {
            return ObjectRegistry.MESQUITE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Z);
        }
        return pick(FULL_BLOCKS, random).defaultBlockState();
    }

    private static BlockState capBlock(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 45) {
            return pick(SLABS, random).defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        }
        if (roll < 65) {
            return pick(STAIRS, random).defaultBlockState().setValue(StairBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)).setValue(StairBlock.HALF, Half.BOTTOM);
        }
        if (roll < 82) {
            return ObjectRegistry.MESQUITE_FENCE.get().defaultBlockState();
        }
        return pick(POSTS, random).defaultBlockState();
    }

    private static Block pick(List<Supplier<? extends Block>> blocks, RandomSource random) {
        return blocks.get(random.nextInt(blocks.size())).get();
    }

    private static BlockState leaves() {
        return ObjectRegistry.MESQUITE_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    private static double unit(int x, int z, long salt) {
        return (HarvestfallRoadLayer.hash2D(x ^ (int) salt, z ^ (int) (salt >>> 32)) >>> 11) * 0x1.0p-53;
    }
}
