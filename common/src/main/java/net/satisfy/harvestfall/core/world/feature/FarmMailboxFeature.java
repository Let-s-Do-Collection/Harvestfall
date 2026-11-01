package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.satisfy.harvestfall.core.block.MailBoxBlock;
import net.satisfy.harvestfall.core.block.entity.MailBoxBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

import java.util.ArrayList;
import java.util.List;

public class FarmMailboxFeature extends Feature<NoneFeatureConfiguration> {
    private static final double POST_CHANCE = 0.5D;
    private static final int ROAD_SEARCH = 12;
    private static final String[] PATTERN = {
            "XXBAA",
            "XXXXA",
            "XCXXB"
    };

    public FarmMailboxFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        boolean placed = false;
        for (HarvestfallRoadLayer.FarmGate gate : HarvestfallRoadLayer.farmGates(origin.getX() & ~15, origin.getZ() & ~15)) {
            placed |= placeGate(level, gate);
        }
        return placed;
    }

    private static boolean placeGate(WorldGenLevel level, HarvestfallRoadLayer.FarmGate gate) {
        RandomSource random = RandomSource.create(gate.seed() ^ 0x1F83D9ABFB41BD6BL);
        Direction facing = Direction.fromDelta(gate.roadX(), 0, gate.roadZ());
        List<BlockPos> posts = new ArrayList<>();
        boolean placed = false;
        for (int row = 0; row < PATTERN.length; row++) {
            for (int column = 0; column < PATTERN[row].length(); column++) {
                char cell = PATTERN[row].charAt(column);
                if (cell == 'X' || (cell == 'B' && random.nextDouble() >= POST_CHANCE)) {
                    continue;
                }
                int lateral = column + 2;
                int back = PATTERN.length - 1 - row;
                int x = gate.x() + (gate.sideX() * lateral) - (gate.roadX() * back);
                int z = gate.z() + (gate.sideZ() * lateral) - (gate.roadZ() * back);
                BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z), z);
                if (!canStand(level, pos)) {
                    continue;
                }
                if (cell == 'C') {
                    if (!canReplace(level, pos.above())) {
                        continue;
                    }
                    BlockState mailbox = ObjectRegistry.MAILBOX.get().defaultBlockState().setValue(MailBoxBlock.FACING, roadFacing(pos, facing, Direction.fromDelta(gate.sideX(), 0, gate.sideZ())));
                    level.setBlock(pos, mailbox.setValue(MailBoxBlock.HALF, Half.BOTTOM), Block.UPDATE_CLIENTS);
                    level.setBlock(pos.above(), mailbox.setValue(MailBoxBlock.HALF, Half.TOP), Block.UPDATE_CLIENTS);
                    if (level.getBlockEntity(pos) instanceof MailBoxBlockEntity mailboxEntity) {
                        mailboxEntity.setLootTable(MailBoxBlockEntity.FARM_LOOT, random.nextLong());
                    }
                } else {
                    level.setBlock(pos, ObjectRegistry.MESQUITE_FENCE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    posts.add(pos);
                }
                placed = true;
            }
        }
        for (BlockPos post : posts) {
            level.setBlock(post, Block.updateFromNeighbourShapes(level.getBlockState(post), level, post), Block.UPDATE_CLIENTS);
        }
        return placed;
    }

    private static Direction roadFacing(BlockPos pos, Direction road, Direction side) {
        Direction best = road;
        int bestDistance = Integer.MAX_VALUE;
        for (Direction direction : new Direction[]{road, side}) {
            for (int step = 1; step <= ROAD_SEARCH && step < bestDistance; step++) {
                if (HarvestfallRoadLayer.sample(pos.getX() + direction.getStepX() * step, pos.getZ() + direction.getStepZ() * step).ground().isRoad()) {
                    best = direction;
                    bestDistance = step;
                    break;
                }
            }
        }
        return best;
    }

    private static boolean canStand(WorldGenLevel level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return canReplace(level, pos) && below.isFaceSturdy(level, pos.below(), Direction.UP) && below.getFluidState().isEmpty();
    }

    private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || (state.canBeReplaced() && state.getFluidState().isEmpty());
    }
}
