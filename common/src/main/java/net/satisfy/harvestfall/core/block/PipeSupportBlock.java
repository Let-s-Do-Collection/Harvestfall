package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class PipeSupportBlock extends Block {
    public static final MapCodec<PipeSupportBlock> CODEC = simpleCodec(PipeSupportBlock::new);
    public static final DirectionProperty FACING = DirectionalBlock.FACING;
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    private static final double[][] BOXES = {{0, 0, 6, 4, 16, 10}, {12, 0, 6, 16, 16, 10}, {4, 0, 7.5, 12, 16, 8.5}};
    private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

    public PipeSupportBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(AXIS, Direction.Axis.Z));
        for (BlockState state : stateDefinition.getPossibleStates()) {
            Direction facing = state.getValue(FACING);
            Direction.Axis axis = state.getValue(AXIS);
            if (facing.getAxis() == axis) {
                continue;
            }
            VoxelShape shape = Shapes.empty();
            for (double[] box : BOXES) {
                shape = Shapes.or(shape, transform(box, facing, axis));
            }
            shapes.put(state, shape);
        }
    }

    private static VoxelShape transform(double[] box, Direction facing, Direction.Axis axis) {
        double[] min = new double[3];
        double[] max = new double[3];
        Direction.Axis normal = facing.getAxis();
        Direction.Axis side = third(normal, axis);
        int n = normal.ordinal();
        if (facing.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            min[n] = box[1];
            max[n] = box[4];
        } else {
            min[n] = 16 - box[4];
            max[n] = 16 - box[1];
        }
        min[axis.ordinal()] = box[2];
        max[axis.ordinal()] = box[5];
        min[side.ordinal()] = box[0];
        max[side.ordinal()] = box[3];
        return Block.box(min[0], min[1], min[2], max[0], max[1], max[2]);
    }

    private static Direction.Axis third(Direction.Axis a, Direction.Axis b) {
        for (Direction.Axis axis : Direction.Axis.values()) {
            if (axis != a && axis != b) {
                return axis;
            }
        }
        return a;
    }

    @Override
    protected @NotNull MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getClickedFace();
        Direction.Axis axis;
        if (facing.getAxis().isVertical()) {
            axis = context.getHorizontalDirection().getAxis();
        } else if (context.getPlayer() != null && Math.abs(context.getPlayer().getXRot()) > 45) {
            axis = Direction.Axis.Y;
        } else {
            axis = facing.getClockWise().getAxis();
        }
        return defaultBlockState().setValue(FACING, facing).setValue(AXIS, axis);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.getOrDefault(state, Shapes.block());
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            Direction.Axis axis = state.getValue(AXIS);
            rotated = rotated.setValue(AXIS, axis == Direction.Axis.X ? Direction.Axis.Z : axis == Direction.Axis.Z ? Direction.Axis.X : axis);
        }
        return rotated;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
