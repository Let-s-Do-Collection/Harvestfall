package net.satisfy.harvestfall.core.block;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class PipeClampBlock extends Block {
    public static final MapCodec<PipeClampBlock> CODEC = simpleCodec(PipeClampBlock::new);
    public static final DirectionProperty FACING = DirectionalBlock.FACING;
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final BooleanProperty PIPE = BooleanProperty.create("pipe");
    public static final BooleanProperty SUPPORTED = BooleanProperty.create("supported");
    private static final double[][] CLAMP = {{2, 2, 7, 4, 12, 9}, {2, 12, 6, 14, 16, 10}, {12, 2, 7, 14, 12, 9}};
    private static final double[][] BASE = {{1, 0, 1, 15, 2, 15}};
    private static final double[][] FEET = {{0, 0, 6, 4, 2, 10}, {12, 0, 6, 16, 2, 10}, {4, 0, 7, 12, 2, 9}};
    private static final double[][] FEET_X = {{0, 0, 6, 4, 2, 10}, {12, 0, 6, 16, 2, 10}, {4, 2, 7, 12, 4, 9}};
    private static final double[] PIPE_BOX = {4, 4, 0, 12, 12, 16};
    private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

    public PipeClampBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(AXIS, Direction.Axis.Z).setValue(PIPE, false).setValue(SUPPORTED, false));
        for (BlockState state : stateDefinition.getPossibleStates()) {
            Direction facing = state.getValue(FACING);
            Direction.Axis axis = state.getValue(AXIS);
            if (facing.getAxis() == axis) {
                continue;
            }
            VoxelShape shape = Shapes.empty();
            for (double[] box : CLAMP) {
                shape = Shapes.or(shape, transform(box, facing, axis));
            }
            for (double[] box : state.getValue(SUPPORTED) ? (usesXModel(facing, axis) ? FEET_X : FEET) : BASE) {
                shape = Shapes.or(shape, transform(box, facing, axis));
            }
            if (state.getValue(PIPE)) {
                shape = Shapes.or(shape, transform(PIPE_BOX, facing, axis));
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

    private static boolean usesXModel(Direction facing, Direction.Axis axis) {
        return facing.getAxis().isVertical() ? axis == Direction.Axis.X : axis != Direction.Axis.Y;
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
        builder.add(FACING, AXIS, PIPE, SUPPORTED);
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
        return defaultBlockState().setValue(FACING, facing).setValue(AXIS, axis).setValue(SUPPORTED, isSupport(context.getLevel(), context.getClickedPos().relative(facing.getOpposite())));
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(PIPE) || !stack.is(ObjectRegistry.PIPE.get().asItem())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(PIPE, true), Block.UPDATE_ALL);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == state.getValue(FACING).getOpposite()) {
            return state.setValue(SUPPORTED, neighborState.getBlock() instanceof PipeSupportBlock);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    private static boolean isSupport(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof PipeSupportBlock;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.getOrDefault(state, Shapes.block());
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    public Direction.Axis pipeAxis(BlockState state) {
        return state.getValue(PIPE) ? state.getValue(AXIS) : null;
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
