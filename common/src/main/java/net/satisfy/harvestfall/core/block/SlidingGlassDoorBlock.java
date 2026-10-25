package net.satisfy.harvestfall.core.block;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.satisfy.foundation.overlay.BlockNotice;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.SlidingGlassDoorBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SlidingGlassDoorBlock extends BaseEntityBlock {
    public static final MapCodec<SlidingGlassDoorBlock> CODEC = simpleCodec(SlidingGlassDoorBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 8);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty LOCKED = BooleanProperty.create("locked");
    public static final int MASTER = 1;
    private static final VoxelShape SHAPE_Z = Block.box(0, 0, 7, 16, 16, 9);
    private static final VoxelShape SHAPE_X = Block.box(7, 0, 0, 9, 16, 16);
    private static final VoxelShape OPEN_WEST = Block.box(0, 0, 7, 8, 16, 9);
    private static final VoxelShape OPEN_EAST = Block.box(8, 0, 7, 16, 16, 9);
    private static final VoxelShape OPEN_NORTH = Block.box(7, 0, 0, 9, 16, 8);
    private static final VoxelShape OPEN_SOUTH = Block.box(7, 0, 8, 9, 16, 16);

    public SlidingGlassDoorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, MASTER).setValue(OPEN, false).setValue(LOCKED, true));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OPEN, LOCKED);
    }

    public static Direction right(Direction facing) {
        return facing.getCounterClockWise();
    }

    public static BlockPos partPos(BlockPos master, Direction facing, int part) {
        return master.relative(right(facing), part % 3 - 1).above(part / 3);
    }

    public static BlockPos masterPos(BlockPos pos, BlockState state) {
        int part = state.getValue(PART);
        return pos.relative(right(state.getValue(FACING)), 1 - part % 3).below(part / 3);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return state.getValue(PART) == MASTER ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (!state.getValue(OPEN)) {
            return facing.getAxis() == Direction.Axis.Z ? SHAPE_Z : SHAPE_X;
        }
        int column = state.getValue(PART) % 3;
        if (column == 1) {
            return Shapes.empty();
        }
        Direction side = column == 0 ? right(facing).getOpposite() : right(facing);
        return switch (side) {
            case WEST -> OPEN_WEST;
            case EAST -> OPEN_EAST;
            case NORTH -> OPEN_NORTH;
            default -> OPEN_SOUTH;
        };
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos master = context.getClickedPos();
        Level level = context.getLevel();
        for (int part = 0; part < 9; part++) {
            BlockPos pos = partPos(master, facing, part);
            if (pos.getY() >= level.getMaxBuildHeight() || !level.getBlockState(pos).canBeReplaced(context)) {
                return null;
            }
        }
        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        for (int part = 0; part < 9; part++) {
            if (part != MASTER) {
                level.setBlock(partPos(pos, state.getValue(FACING), part), state.setValue(PART, part), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockPos master = masterPos(pos, state);
        for (int part = 0; part < 9; part++) {
            BlockPos other = partPos(master, state.getValue(FACING), part);
            if (other.equals(neighborPos)) {
                boolean intact = neighborState.is(this) && neighborState.getValue(PART) == part && neighborState.getValue(FACING) == state.getValue(FACING);
                return intact ? state : Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            BlockPos master = masterPos(pos, state);
            for (int part = 0; part < 9; part++) {
                BlockPos other = partPos(master, state.getValue(FACING), part);
                if (!other.equals(pos) && level.getBlockState(other).is(this)) {
                    level.setBlock(other, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(LOCKED) || !stack.is(ObjectRegistry.MYSTERIOUS_TICKET.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        setAll(level, pos, state, state.getValue(OPEN), false);
        level.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.0F, 1.2F);
        if (player instanceof ServerPlayer serverPlayer) {
            BlockNotice.send(serverPlayer, pos, Component.translatable("notice.harvestfall.sliding_glass_door.welcome"));
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (state.getValue(LOCKED)) {
            level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                BlockNotice.send(serverPlayer, pos, Component.translatable("notice.harvestfall.sliding_glass_door.locked_" + level.getRandom().nextInt(4)));
            }
            return InteractionResult.CONSUME;
        }
        boolean open = !state.getValue(OPEN);
        setAll(level, pos, state, open, false);
        level.playSound(null, pos, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.3F);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.CONSUME;
    }

    private void setAll(Level level, BlockPos pos, BlockState state, boolean open, boolean locked) {
        BlockPos master = masterPos(pos, state);
        for (int part = 0; part < 9; part++) {
            BlockPos other = partPos(master, state.getValue(FACING), part);
            BlockState otherState = level.getBlockState(other);
            if (otherState.is(this)) {
                level.setBlock(other, otherState.setValue(OPEN, open).setValue(LOCKED, locked), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == MASTER ? new SlidingGlassDoorBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? createTickerHelper(type, EntityTypeRegistry.SLIDING_GLASS_DOOR.get(), SlidingGlassDoorBlockEntity::clientTick) : null;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
