package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.WindowsillLedgeBlockEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WindowsillLedgeBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {
    public static final TagKey<Item> PLANTS = TagKey.create(Registries.ITEM, Harvestfall.identifier("windowsill_plants"));
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final EnumProperty<DoubleBlockHalf> PART = EnumProperty.create("part", DoubleBlockHalf.class);
    public static final BooleanProperty LEFT_POT = BooleanProperty.create("left_pot");
    public static final BooleanProperty RIGHT_POT = BooleanProperty.create("right_pot");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final int EVENT_KNOCK_LEFT = 1;
    public static final int EVENT_KNOCK_RIGHT = 2;
    private static final double[] LEDGE_TOP = {0, 14, 7, 16, 16, 16};
    private static final double[] LEDGE_BOTTOM = {0, 0, 7, 16, 2, 16};
    private static final double[] LEFT_POT_BOTTOM = {9, 2, 8, 15, 8, 14};
    private static final double[] RIGHT_POT_BOTTOM = {1, 2, 8, 7, 8, 14};
    private static final double[] LEFT_POT_UPPER = {9, 0, 8, 15, 6, 14};
    private static final double[] RIGHT_POT_UPPER = {1, 0, 8, 7, 6, 14};

    public WindowsillLedgeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, Half.BOTTOM).setValue(PART, DoubleBlockHalf.LOWER).setValue(LEFT_POT, false).setValue(RIGHT_POT, false).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, PART, LEFT_POT, RIGHT_POT, WATERLOGGED);
    }

    private static VoxelShape box(Direction facing, double[] b) {
        return switch (facing) {
            case EAST -> Block.box(16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]);
            case SOUTH -> Block.box(16 - b[3], b[1], 16 - b[5], 16 - b[0], b[4], 16 - b[2]);
            case WEST -> Block.box(b[2], b[1], 16 - b[3], b[5], b[4], 16 - b[0]);
            default -> Block.box(b[0], b[1], b[2], b[3], b[4], b[5]);
        };
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean left = state.getValue(LEFT_POT);
        boolean right = state.getValue(RIGHT_POT);
        if (state.getValue(PART) == DoubleBlockHalf.UPPER) {
            VoxelShape shape = Shapes.empty();
            if (left) {
                shape = Shapes.or(shape, box(facing, LEFT_POT_UPPER));
            }
            if (right) {
                shape = Shapes.or(shape, box(facing, RIGHT_POT_UPPER));
            }
            return shape.isEmpty() ? box(facing, LEFT_POT_UPPER) : shape;
        }
        if (state.getValue(HALF) == Half.TOP) {
            return box(facing, LEDGE_TOP);
        }
        VoxelShape shape = box(facing, LEDGE_BOTTOM);
        if (left) {
            shape = Shapes.or(shape, box(facing, LEFT_POT_BOTTOM));
        }
        if (right) {
            shape = Shapes.or(shape, box(facing, RIGHT_POT_BOTTOM));
        }
        return shape;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        BlockPos pos = context.getClickedPos();
        Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
        Half half;
        if (clicked == Direction.UP) {
            half = Half.BOTTOM;
        } else if (clicked == Direction.DOWN) {
            half = Half.TOP;
        } else {
            half = context.getClickLocation().y - pos.getY() > 0.5 ? Half.TOP : Half.BOTTOM;
        }
        return this.defaultBlockState().setValue(FACING, facing).setValue(HALF, half).setValue(WATERLOGGED, context.getLevel().getFluidState(pos).getType() == Fluids.WATER);
    }

    private static boolean leftSide(BlockState state, BlockPos pos, Vec3 hit) {
        Direction left = state.getValue(FACING).getClockWise();
        Vec3 offset = hit.subtract(Vec3.atCenterOf(pos));
        return offset.x * left.getStepX() + offset.z * left.getStepZ() > 0.0;
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos lowerPos = state.getValue(PART) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockState lower = level.getBlockState(lowerPos);
        if (!lower.is(this)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(PLANTS)) {
            return plant(stack, lower, level, lowerPos, player, hit);
        }
        if (!stack.is(Items.FLOWER_POT)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        BooleanProperty side = leftSide(lower, lowerPos, hit.getLocation()) ? LEFT_POT : RIGHT_POT;
        if (lower.getValue(side)) {
            side = side == LEFT_POT ? RIGHT_POT : LEFT_POT;
        }
        if (lower.getValue(side)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        BlockPos above = lowerPos.above();
        BlockState aboveState = level.getBlockState(above);
        boolean needsUpper = lower.getValue(HALF) == Half.TOP && !aboveState.is(this);
        if (needsUpper && !aboveState.canBeReplaced()) {
            return ItemInteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            setPots(level, lowerPos, lower.setValue(side, true));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private ItemInteractionResult plant(ItemStack stack, BlockState lower, Level level, BlockPos lowerPos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(lowerPos) instanceof WindowsillLedgeBlockEntity ledge)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean left = leftSide(lower, lowerPos, hit.getLocation());
        if (!canPlant(lower, ledge, left)) {
            left = !left;
        }
        if (!canPlant(lower, ledge, left)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ledge.setPlant(left, stack.copyWithCount(1));
            stack.consume(1, player);
            level.playSound(null, lowerPos, SoundEvents.ROOTED_DIRT_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean canPlant(BlockState lower, WindowsillLedgeBlockEntity ledge, boolean left) {
        return lower.getValue(left ? LEFT_POT : RIGHT_POT) && ledge.getPlant(left).isEmpty();
    }

    public static BlockPos lowerPos(BlockState state, BlockPos pos) {
        return state.getValue(PART) == DoubleBlockHalf.UPPER ? pos.below() : pos;
    }

    public static boolean nearestPot(BlockState lower, Direction towards) {
        boolean leftNear = lower.getValue(FACING).getClockWise() == towards;
        boolean near = lower.getValue(leftNear ? LEFT_POT : RIGHT_POT);
        return near == leftNear;
    }

    public void shatterPot(Level level, BlockPos lowerPos, boolean left) {
        BlockState lower = level.getBlockState(lowerPos);
        BooleanProperty side = left ? LEFT_POT : RIGHT_POT;
        if (!lower.is(this) || !lower.getValue(side)) {
            return;
        }
        popPlants(level, lowerPos, left, !left);
        popResource(level, lowerPos, new ItemStack(Items.BRICK, 2));
        level.levelEvent(2001, lowerPos.above(lower.getValue(HALF) == Half.TOP ? 1 : 0), Block.getId(Blocks.FLOWER_POT.defaultBlockState()));
        level.playSound(null, lowerPos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1.0F, 1.0F);
        setPots(level, lowerPos, lower.setValue(side, false));
    }

    private static void popPlants(Level level, BlockPos lowerPos, boolean left, boolean right) {
        if (level.getBlockEntity(lowerPos) instanceof WindowsillLedgeBlockEntity ledge) {
            if (left && !ledge.getPlant(true).isEmpty()) {
                popResource(level, lowerPos, ledge.takePlant(true));
            }
            if (right && !ledge.getPlant(false).isEmpty()) {
                popResource(level, lowerPos, ledge.takePlant(false));
            }
        }
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos lowerPos = state.getValue(PART) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockState lower = level.getBlockState(lowerPos);
        if (!lower.is(this) || !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        BooleanProperty side = leftSide(lower, lowerPos, hit.getLocation()) ? LEFT_POT : RIGHT_POT;
        if (!lower.getValue(side)) {
            side = side == LEFT_POT ? RIGHT_POT : LEFT_POT;
        }
        if (!lower.getValue(side)) {
            return InteractionResult.PASS;
        }
        if (level.getBlockEntity(lowerPos) instanceof WindowsillLedgeBlockEntity ledge && !ledge.getPlant(side == LEFT_POT).isEmpty()) {
            if (!level.isClientSide) {
                player.getInventory().placeItemBackInInventory(ledge.takePlant(side == LEFT_POT));
                level.playSound(null, pos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            setPots(level, lowerPos, lower.setValue(side, false));
            player.getInventory().placeItemBackInInventory(new ItemStack(Items.FLOWER_POT));
            level.playSound(null, pos, SoundEvents.DECORATED_POT_BREAK, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void setPots(Level level, BlockPos lowerPos, BlockState lower) {
        level.setBlock(lowerPos, lower, Block.UPDATE_ALL);
        if (lower.getValue(HALF) != Half.TOP) {
            return;
        }
        BlockPos above = lowerPos.above();
        boolean any = lower.getValue(LEFT_POT) || lower.getValue(RIGHT_POT);
        if (any) {
            BlockState upper = lower.setValue(PART, DoubleBlockHalf.UPPER).setValue(WATERLOGGED, level.getFluidState(above).getType() == Fluids.WATER);
            level.setBlock(above, upper, Block.UPDATE_ALL);
        } else if (level.getBlockState(above).is(this)) {
            level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        }
    }

    private static int pots(BlockState state) {
        return (state.getValue(LEFT_POT) ? 1 : 0) + (state.getValue(RIGHT_POT) ? 1 : 0);
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && state.getValue(PART) == DoubleBlockHalf.UPPER) {
            BlockState lower = level.getBlockState(pos.below());
            if (lower.is(this)) {
                if (!player.isCreative() && pots(lower) > 0) {
                    popResource(level, pos, new ItemStack(Items.FLOWER_POT, pots(lower)));
                }
                popPlants(level, pos.below(), true, true);
                level.setBlock(pos.below(), lower.setValue(LEFT_POT, false).setValue(RIGHT_POT, false), Block.UPDATE_ALL);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && state.getValue(PART) == DoubleBlockHalf.LOWER && pots(state) > 0) {
            popResource(level, pos, new ItemStack(Items.FLOWER_POT, pots(state)));
            popPlants(level, pos, true, true);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (state.getValue(PART) == DoubleBlockHalf.UPPER && direction == Direction.DOWN) {
            boolean intact = neighborState.is(this) && neighborState.getValue(PART) == DoubleBlockHalf.LOWER && pots(neighborState) > 0;
            return intact ? state.setValue(LEFT_POT, neighborState.getValue(LEFT_POT)).setValue(RIGHT_POT, neighborState.getValue(RIGHT_POT)) : Blocks.AIR.defaultBlockState();
        }
        if (state.getValue(PART) == DoubleBlockHalf.LOWER && state.getValue(HALF) == Half.TOP && direction == Direction.UP && pots(state) > 0 && !neighborState.is(this)) {
            if (level instanceof Level world && !world.isClientSide) {
                popResource(world, pos, new ItemStack(Items.FLOWER_POT, pots(state)));
                popPlants(world, pos, true, true);
            }
            return state.setValue(LEFT_POT, false).setValue(RIGHT_POT, false);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == DoubleBlockHalf.LOWER ? new WindowsillLedgeBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide && type == EntityTypeRegistry.WINDOWSILL_LEDGE.get() ? (world, pos, blockState, entity) -> WindowsillLedgeBlockEntity.clientTick(world, pos, blockState, (WindowsillLedgeBlockEntity) entity) : null;
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        BlockEntity entity = level.getBlockEntity(pos);
        return entity != null && entity.triggerEvent(id, param);
    }

    @Override
    protected @NotNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
