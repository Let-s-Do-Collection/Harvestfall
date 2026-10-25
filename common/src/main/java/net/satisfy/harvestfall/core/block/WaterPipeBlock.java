package net.satisfy.harvestfall.core.block;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

public class WaterPipeBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final MapCodec<WaterPipeBlock> CODEC = simpleCodec(WaterPipeBlock::new);
    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> FLANGES = new EnumMap<>(Direction.class);
    public static final Map<Direction, EnumProperty<End>> PROPERTY_BY_DIRECTION = new EnumMap<>(Direction.class);
    public static final EnumProperty<End> NORTH = EnumProperty.create("north", End.class);
    public static final EnumProperty<End> EAST = EnumProperty.create("east", End.class);
    public static final EnumProperty<End> SOUTH = EnumProperty.create("south", End.class);
    public static final EnumProperty<End> WEST = EnumProperty.create("west", End.class);
    public static final EnumProperty<End> UP = EnumProperty.create("up", End.class);
    public static final EnumProperty<End> DOWN = EnumProperty.create("down", End.class);
    private final Map<BlockState, VoxelShape> shapes;

    static {
        ARMS.put(Direction.UP, Block.box(4, 12, 4, 12, 16, 12));
        ARMS.put(Direction.DOWN, Block.box(4, 0, 4, 12, 4, 12));
        ARMS.put(Direction.NORTH, Block.box(4, 4, 0, 12, 12, 4));
        ARMS.put(Direction.SOUTH, Block.box(4, 4, 12, 12, 12, 16));
        ARMS.put(Direction.WEST, Block.box(0, 4, 4, 4, 12, 12));
        ARMS.put(Direction.EAST, Block.box(12, 4, 4, 16, 12, 12));
        FLANGES.put(Direction.UP, Block.box(3, 14, 3, 13, 16, 13));
        FLANGES.put(Direction.DOWN, Block.box(3, 0, 3, 13, 2, 13));
        FLANGES.put(Direction.NORTH, Block.box(3, 3, 0, 13, 13, 2));
        FLANGES.put(Direction.SOUTH, Block.box(3, 3, 14, 13, 13, 16));
        FLANGES.put(Direction.WEST, Block.box(0, 3, 3, 2, 13, 13));
        FLANGES.put(Direction.EAST, Block.box(14, 3, 3, 16, 13, 13));
        PROPERTY_BY_DIRECTION.put(Direction.NORTH, NORTH);
        PROPERTY_BY_DIRECTION.put(Direction.EAST, EAST);
        PROPERTY_BY_DIRECTION.put(Direction.SOUTH, SOUTH);
        PROPERTY_BY_DIRECTION.put(Direction.WEST, WEST);
        PROPERTY_BY_DIRECTION.put(Direction.UP, UP);
        PROPERTY_BY_DIRECTION.put(Direction.DOWN, DOWN);
    }

    public WaterPipeBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(WATERLOGGED, false);
        for (Direction direction : Direction.values()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), End.NONE);
        }
        this.registerDefaultState(state);
        this.shapes = this.getShapeForEachState(WaterPipeBlock::buildShape);
    }

    @Override
    protected @NotNull MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState().setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
        for (Direction direction : Direction.values()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), End.of(connectsTo(context.getLevel(), context.getClickedPos(), direction)));
        }
        return withFlanges(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return withFlanges(state.setValue(PROPERTY_BY_DIRECTION.get(direction), End.of(connectsTo(level, pos, direction))), level, pos);
    }

    @Override
    protected @NotNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    private static BlockState withFlanges(BlockState state, BlockGetter level, BlockPos pos) {
        boolean joint = straightAxis(state) == null;
        for (Direction direction : Direction.values()) {
            if (!connected(state, direction)) {
                continue;
            }
            boolean flange = false;
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (neighbor.getBlock() instanceof PipeClampBlock clamp && clamp.pipeAxis(neighbor) != null) {
                flange = joint;
            } else if (!(neighbor.getBlock() instanceof WaterPipeBlock)) {
                flange = true;
            } else if (joint) {
                flange = straightAxis(neighbor) != null || direction.getAxisDirection() == Direction.AxisDirection.POSITIVE;
            }
            state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), flange ? End.FLANGE : End.PIPE);
        }
        return state;
    }

    public static boolean connectsTo(BlockGetter level, BlockPos pos, Direction direction) {
        BlockState neighbor = level.getBlockState(pos.relative(direction));
        if (neighbor.getBlock() instanceof WaterPipeBlock) {
            return true;
        }
        if (neighbor.getBlock() instanceof WaterTankBlock) {
            return true;
        }
        if (neighbor.getBlock() instanceof PipeClampBlock clamp) {
            return clamp.pipeAxis(neighbor) == direction.getAxis();
        }
        return neighbor.getBlock() instanceof FacingShapeBlock fixture && fixture.pipeAxis(neighbor) == direction.getAxis();
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state);
    }

    private static VoxelShape buildShape(BlockState state) {
        Direction.Axis axis = straightAxis(state);
        VoxelShape shape = CORE;
        if (axis != null) {
            shape = switch (axis) {
                case X -> Block.box(0, 4, 4, 16, 12, 12);
                case Y -> Block.box(4, 0, 4, 12, 16, 12);
                case Z -> Block.box(4, 4, 0, 12, 12, 16);
            };
        }
        for (Direction direction : Direction.values()) {
            if (connected(state, direction)) {
                shape = Shapes.or(shape, ARMS.get(direction));
            }
            if (state.getValue(PROPERTY_BY_DIRECTION.get(direction)) == End.FLANGE) {
                shape = Shapes.or(shape, FLANGES.get(direction));
            }
        }
        return shape;
    }

    private static Direction.Axis straightAxis(BlockState state) {
        Direction first = null;
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (connected(state, direction)) {
                if (first == null) {
                    first = direction;
                } else if (direction != first.getOpposite()) {
                    return null;
                }
                count++;
            }
        }
        if (count == 0) {
            return Direction.Axis.Y;
        }
        return first.getAxis();
    }

    public static boolean connected(BlockState state, Direction direction) {
        return state.getValue(PROPERTY_BY_DIRECTION.get(direction)) != End.NONE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    public enum End implements StringRepresentable {
        NONE("none"),
        PIPE("pipe"),
        FLANGE("flange");

        private final String name;

        End(String name) {
            this.name = name;
        }

        public static End of(boolean connected) {
            return connected ? PIPE : NONE;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            rotated = rotated.setValue(PROPERTY_BY_DIRECTION.get(rotation.rotate(direction)), state.getValue(PROPERTY_BY_DIRECTION.get(direction)));
        }
        return rotated;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            mirrored = mirrored.setValue(PROPERTY_BY_DIRECTION.get(mirror.mirror(direction)), state.getValue(PROPERTY_BY_DIRECTION.get(direction)));
        }
        return mirrored;
    }
}
