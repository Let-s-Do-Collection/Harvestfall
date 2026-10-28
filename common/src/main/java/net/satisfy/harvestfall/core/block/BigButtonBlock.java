package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.BigButtonBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.util.HarvestfallUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public abstract class BigButtonBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty CABLE_UP = BooleanProperty.create("cable_up");
    public static final BooleanProperty CABLE_DOWN = BooleanProperty.create("cable_down");
    public static final BooleanProperty CABLE_LEFT = BooleanProperty.create("cable_left");
    public static final BooleanProperty CABLE_RIGHT = BooleanProperty.create("cable_right");

    private static final Map<Direction, VoxelShape> SHAPES = makeShapes(13.0D);
    private static final Map<Direction, VoxelShape> PRESSED_SHAPES = makeShapes(13.5D);

    protected BigButtonBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(CABLE_UP, false).setValue(CABLE_DOWN, false).setValue(CABLE_LEFT, false).setValue(CABLE_RIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, CABLE_UP, CABLE_DOWN, CABLE_LEFT, CABLE_RIGHT);
    }

    private static Map<Direction, VoxelShape> makeShapes(double knobFront) {
        VoxelShape shape = Shapes.or(Block.box(5.5D, 5.5D, 14.0D, 10.5D, 10.5D, 16.0D), Block.box(6.5D, 6.5D, knobFront, 9.5D, 9.5D, knobFront + 2.0D));
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            map.put(direction, HarvestfallUtil.rotateShape(Direction.NORTH, direction, shape));
        }
        return map;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(POWERED) ? PRESSED_SHAPES : SHAPES).get(state.getValue(FACING));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                BlockState state = this.defaultBlockState().setValue(FACING, direction.getOpposite());
                if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                    return withCables(state, context.getLevel(), context.getClickedPos());
                }
            }
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos wall = pos.relative(facing.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return withCables(super.updateShape(state, direction, neighborState, level, pos, neighborPos), level, pos);
    }

    private static BlockState withCables(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        Direction wall = facing.getOpposite();
        return state.setValue(CABLE_UP, hasCable(level, pos.above(), wall))
                .setValue(CABLE_DOWN, hasCable(level, pos.below(), wall))
                .setValue(CABLE_LEFT, hasCable(level, pos.relative(facing.getClockWise()), wall))
                .setValue(CABLE_RIGHT, hasCable(level, pos.relative(facing.getCounterClockWise()), wall));
    }

    private static boolean hasCable(LevelReader level, BlockPos pos, Direction wall) {
        return MountedRedstoneCableBlock.hasFace(level.getBlockState(pos), wall);
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    protected static void updateNeighbours(Level level, BlockPos pos, BlockState state) {
        level.updateNeighborsAt(pos, state.getBlock());
        level.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), state.getBlock());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!movedByPiston && !state.is(newState.getBlock()) && state.getValue(POWERED)) {
            updateNeighbours(level, pos, state);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BigButtonBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide && type == EntityTypeRegistry.BIG_BUTTON.get() ? (tickLevel, tickPos, tickState, blockEntity) -> ((BigButtonBlockEntity) blockEntity).clientTick(tickState) : null;
    }
}
