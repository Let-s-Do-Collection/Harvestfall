package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.block.VerticalConnectingType;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.harvestfall.core.block.entity.ShutterBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ShutterBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<ShutterBlock> CODEC = simpleCodec(ShutterBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
    public static final EnumProperty<VerticalConnectingType> TYPE = EnumProperty.create("type", VerticalConnectingType.class);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty LATCHED = BooleanProperty.create("latched");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final int EVENT_SLAM = 1;
    public static final int EVENT_RATTLE = 2;
    private static final double THICKNESS = 3.0 / 16.0;
    private static final double HINGE_WIDTH = 4.0 / 16.0;

    public ShutterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HINGE, DoorHingeSide.LEFT).setValue(TYPE, VerticalConnectingType.NONE).setValue(OPEN, false).setValue(LATCHED, false).setValue(POWERED, false).setValue(WATERLOGGED, false));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HINGE, TYPE, OPEN, LATCHED, POWERED, WATERLOGGED);
    }

    public static Direction hingeSide(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(HINGE) == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
    }

    public static boolean isBarred(BlockState state) {
        return state.getValue(LATCHED) && !state.getValue(OPEN);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction wall = state.getValue(FACING).getOpposite();
        double minWall = wall.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 - THICKNESS : 0.0;
        double maxWall = minWall + THICKNESS;
        double minSide = 0.0;
        double maxSide = 1.0;
        if (state.getValue(OPEN)) {
            Direction hinge = hingeSide(state);
            minSide = hinge.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 - HINGE_WIDTH : 0.0;
            maxSide = minSide + HINGE_WIDTH;
        }
        return wall.getAxis() == Direction.Axis.Z ? Shapes.box(minSide, 0.0, minWall, maxSide, 1.0, maxWall) : Shapes.box(minWall, 0.0, minSide, maxWall, 1.0, maxSide);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        DoorHingeSide hinge = pairedHinge(level, pos, facing);
        if (hinge == null) {
            Direction left = facing.getClockWise();
            Vec3 offset = context.getClickLocation().subtract(Vec3.atCenterOf(pos));
            hinge = offset.x * left.getStepX() + offset.z * left.getStepZ() > 0.0 ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT;
        }
        BlockState state = this.defaultBlockState().setValue(FACING, facing).setValue(HINGE, hinge).setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        if (level.hasNeighborSignal(pos)) {
            state = state.setValue(OPEN, true).setValue(POWERED, true);
        }
        return state.setValue(TYPE, connection(state, level.getBlockState(pos.above()), level.getBlockState(pos.below())));
    }

    @Nullable
    private DoorHingeSide pairedHinge(Level level, BlockPos pos, Direction facing) {
        Direction left = facing.getClockWise();
        for (int distance = 1; distance <= 3; distance++) {
            if (isShutterFacing(level.getBlockState(pos.relative(left, distance)), facing)) {
                return DoorHingeSide.RIGHT;
            }
            if (isShutterFacing(level.getBlockState(pos.relative(left.getOpposite(), distance)), facing)) {
                return DoorHingeSide.LEFT;
            }
        }
        return null;
    }

    private boolean isShutterFacing(BlockState state, Direction facing) {
        return state.is(this) && state.getValue(FACING) == facing;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) {
            boolean latched = !state.getValue(LATCHED);
            setColumn(level, pos, state, state.getValue(OPEN), latched);
            level.playSound(null, pos, latched ? SoundEvents.CHAIN_PLACE : SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.8F, 1.1F + level.getRandom().nextFloat() * 0.2F);
            notice(player, pos, "notice.harvestfall.shutter." + (state.getValue(OPEN) ? (latched ? "latched" : "unlatched") : (latched ? "barred" : "unbarred")));
            return InteractionResult.CONSUME;
        }
        if (state.getValue(LATCHED)) {
            level.blockEvent(pos, this, EVENT_RATTLE, 4);
            level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 1.4F);
            notice(player, pos, state.getValue(OPEN) ? "notice.harvestfall.shutter.is_latched" : "notice.harvestfall.shutter.is_barred");
            return InteractionResult.CONSUME;
        }
        boolean open = !state.getValue(OPEN);
        setColumn(level, pos, state, open, false);
        playToggle(level, pos, open);
        ShutterBlockEntity.onPlayerToggle(level, pos, state, open);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.CONSUME;
    }

    private static void notice(Player player, BlockPos pos, String key) {
        if (player instanceof ServerPlayer serverPlayer) {
            BlockNotice.send(serverPlayer, pos, Component.translatable(key));
        }
    }

    public static void playToggle(Level level, BlockPos pos, boolean open) {
        level.playSound(null, pos, open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.9F, 0.8F + level.getRandom().nextFloat() * 0.2F);
    }

    public void setColumn(Level level, BlockPos pos, BlockState state, boolean open, boolean latched) {
        level.setBlock(pos, state.setValue(OPEN, open).setValue(LATCHED, latched), Block.UPDATE_ALL);
        for (Direction direction : new Direction[]{Direction.UP, Direction.DOWN}) {
            BlockPos current = pos.relative(direction);
            while (!level.isOutsideBuildHeight(current)) {
                BlockState other = level.getBlockState(current);
                if (!other.is(this) || other.getValue(FACING) != state.getValue(FACING) || other.getValue(HINGE) != state.getValue(HINGE)) {
                    break;
                }
                level.setBlock(current, other.setValue(OPEN, open).setValue(LATCHED, latched), Block.UPDATE_ALL);
                current = current.relative(direction);
            }
        }
    }

    public void burstOpen(Level level, BlockPos pos, BlockState state) {
        setColumn(level, pos, state, true, false);
        level.blockEvent(pos, this, EVENT_SLAM, 30);
        level.levelEvent(2001, pos, Block.getId(state));
        level.playSound(null, pos, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.BLOCKS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
        level.gameEvent(null, GameEvent.BLOCK_OPEN, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        if (level.isClientSide) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED)) {
            return;
        }
        BlockState updated = state.setValue(POWERED, powered);
        if (!state.getValue(LATCHED) && state.getValue(OPEN) != powered) {
            updated = updated.setValue(OPEN, powered);
            playToggle(level, pos, powered);
            level.gameEvent(null, powered ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        }
        level.setBlock(pos, updated, Block.UPDATE_ALL);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        return level.getBlockEntity(pos) instanceof ShutterBlockEntity shutter && shutter.triggerEvent(id, param);
    }

    public VerticalConnectingType connection(BlockState state, BlockState above, BlockState below) {
        boolean up = isSameColumn(state, above);
        boolean down = isSameColumn(state, below);
        if (up && down) {
            return VerticalConnectingType.MIDDLE;
        }
        if (up) {
            return VerticalConnectingType.BOTTOM;
        }
        return down ? VerticalConnectingType.TOP : VerticalConnectingType.NONE;
    }

    private boolean isSameColumn(BlockState state, BlockState other) {
        return other.is(this) && sameColumn(state, other);
    }

    public static boolean sameColumn(BlockState state, BlockState other) {
        return other.getBlock() instanceof ShutterBlock && other.getValue(FACING) == state.getValue(FACING) && other.getValue(HINGE) == state.getValue(HINGE);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction.getAxis() == Direction.Axis.Y) {
            BlockState above = direction == Direction.UP ? neighborState : level.getBlockState(pos.above());
            BlockState below = direction == Direction.DOWN ? neighborState : level.getBlockState(pos.below());
            return state.setValue(TYPE, connection(state, above, below));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.WATER ? state.getValue(WATERLOGGED) : state.getValue(OPEN) && type == PathComputationType.LAND;
    }

    @Override
    protected @NotNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : state.rotate(mirror.getRotation(state.getValue(FACING))).cycle(HINGE);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShutterBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, EntityTypeRegistry.SHUTTER.get(), level.isClientSide ? ShutterBlockEntity::clientTick : ShutterBlockEntity::serverTick);
    }
}
