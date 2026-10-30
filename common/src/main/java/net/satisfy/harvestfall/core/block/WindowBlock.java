package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.SlidingWindowBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WindowBlock extends IronBarsBlock implements EntityBlock {
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty SLIDING = BooleanProperty.create("sliding");
    private static final int SLIDE_TICKS = 25;

    public WindowBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(WATERLOGGED, false)
                .setValue(PART, 0)
                .setValue(OPEN, false)
                .setValue(SLIDING, false));
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        if (!world.isClientSide()) {
            this.updateWindows(world, pos);
        }
    }

    @Override
    public @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    private void updateWindows(LevelAccessor world, BlockPos pos) {
        BlockPos lowest = this.getLowestWindow(world, pos);
        BlockPos highest = this.getHighestWindow(world, pos);
        int height = 0;
        BlockPos current = lowest;

        while (current.compareTo(highest) <= 0) {
            height++;
            current = current.above();
        }

        if (height == 1) {
            BlockState s0 = world.getBlockState(lowest);
            world.setBlock(lowest, s0.setValue(PART, 0), 11);
        } else if (height == 2) {
            BlockState s0 = world.getBlockState(lowest);
            BlockState s1 = world.getBlockState(highest);
            world.setBlock(lowest, s0.setValue(PART, 1), 11);
            world.setBlock(highest, s1.setValue(PART, 3), 11);
        } else {
            BlockState s0 = world.getBlockState(lowest);
            world.setBlock(lowest, s0.setValue(PART, 1), 11);
            for (current = lowest.above(); current.compareTo(highest) < 0; current = current.above()) {
                BlockState sm = world.getBlockState(current);
                world.setBlock(current, sm.setValue(PART, 2), 11);
            }
            BlockState sN = world.getBlockState(highest);
            world.setBlock(highest, sN.setValue(PART, 3), 11);
        }
    }

    private static BlockPos getLowestWindow(LevelAccessor world, BlockPos pos) {
        while (world.getBlockState(pos.below()).getBlock() instanceof WindowBlock) {
            pos = pos.below();
        }
        return pos;
    }

    private BlockPos getHighestWindow(LevelAccessor world, BlockPos pos) {
        while (world.getBlockState(pos.above()).getBlock() == this) {
            pos = pos.above();
        }
        return pos;
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, world, pos, block, fromPos, isMoving);
        if (!world.isClientSide()) {
            this.updatePartOnNeighborChange(world, pos, state);
        }
    }

    private void updatePartOnNeighborChange(Level world, BlockPos pos, BlockState state) {
        boolean hasBelow = world.getBlockState(pos.below()).getBlock() == this;
        boolean hasAbove = world.getBlockState(pos.above()).getBlock() == this;
        if (!hasBelow && !hasAbove) {
            world.setBlock(pos, state.setValue(PART, 0), 11);
        } else if (!hasBelow) {
            world.setBlock(pos, state.setValue(PART, 1), 11);
        } else if (!hasAbove) {
            world.setBlock(pos, state.setValue(PART, 3), 11);
        }
    }

    public static boolean isMoving(BlockState state) {
        return state.getValue(OPEN) || state.getValue(SLIDING);
    }

    public static float maxSlide(BlockState state) {
        return state.getValue(PART) == 0 ? 0.5F : 0.8F;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos lowest = getLowestWindow(level, pos);
        BlockState sash = level.getBlockState(lowest);
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        boolean open = !sash.getValue(OPEN);
        level.setBlock(lowest, sash.setValue(OPEN, open).setValue(SLIDING, true), Block.UPDATE_ALL);
        if (level.getBlockEntity(lowest) instanceof SlidingWindowBlockEntity window) {
            window.markToggled(level.getGameTime());
        }
        level.scheduleTick(lowest, this, SLIDE_TICKS);
        level.playSound(null, lowest, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.6F, open ? 1.4F : 1.2F);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, lowest);
        return InteractionResult.CONSUME;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (!state.getValue(SLIDING)) {
            return;
        }
        long elapsed = level.getBlockEntity(pos) instanceof SlidingWindowBlockEntity window ? level.getGameTime() - window.getToggledAt() : SLIDE_TICKS;
        if (elapsed < SLIDE_TICKS) {
            level.scheduleTick(pos, this, (int) (SLIDE_TICKS - elapsed));
            return;
        }
        level.setBlock(pos, state.setValue(SLIDING, false), Block.UPDATE_ALL);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return isMoving(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return open(state, super.getShape(state, level, pos, context));
    }

    @Override
    protected @NotNull VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return open(state, super.getCollisionShape(state, level, pos, context));
    }

    private static VoxelShape open(BlockState state, VoxelShape shape) {
        if (!state.getValue(OPEN)) {
            return shape;
        }
        return Shapes.join(shape, Block.box(0.0, maxSlide(state) * 16.0, 0.0, 16.0, 16.0, 16.0), BooleanOp.AND);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isMoving(state) ? new SlidingWindowBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != EntityTypeRegistry.SLIDING_WINDOW.get()) {
            return null;
        }
        if (!isMoving(state)) {
            return (world, blockPos, blockState, entity) -> world.removeBlockEntity(blockPos);
        }
        return level.isClientSide && state.getValue(SLIDING) ? (world, blockPos, blockState, entity) -> SlidingWindowBlockEntity.clientTick(world, blockPos, blockState, (SlidingWindowBlockEntity) entity) : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, NORTH, EAST, WEST, SOUTH, WATERLOGGED, OPEN, SLIDING);
    }
}
