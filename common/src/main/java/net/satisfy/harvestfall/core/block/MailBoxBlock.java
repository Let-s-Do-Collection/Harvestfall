package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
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
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.harvestfall.core.block.entity.MailBoxBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.util.HarvestfallUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class MailBoxBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public static final Map<Direction, VoxelShape> BOTTOM_SHAPES = Util.make(new HashMap<>(), map -> {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            map.put(direction, HarvestfallUtil.rotateShape(Direction.NORTH, direction, makeBottomShape()));
        }
    });

    public static final Map<Direction, VoxelShape> TOP_SHAPES = Util.make(new HashMap<>(), map -> {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            map.put(direction, HarvestfallUtil.rotateShape(Direction.NORTH, direction, makeTopShape()));
        }
    });

    public MailBoxBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, Half.BOTTOM));
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        if (pos.getY() >= context.getLevel().getMaxBuildHeight() - 1 || !context.getLevel().getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(HALF, Half.BOTTOM);
    }

    @Override
    public @NotNull RenderShape getRenderShape(BlockState state) {
        return state.getValue(HALF) == Half.BOTTOM ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL;
    }

    @Override
    public @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Half half = state.getValue(HALF);
        if ((half == Half.BOTTOM && direction == Direction.UP) || (half == Half.TOP && direction == Direction.DOWN)) {
            if (!neighborState.is(this) || neighborState.getValue(HALF) == half) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        BlockPos abovePos = pos.above();
        if (level.getBlockState(abovePos).canBeReplaced()) {
            level.setBlock(abovePos, state.setValue(HALF, Half.TOP), 3);
        } else {
            level.destroyBlock(pos, true);
        }
        if (placer != null && level.getBlockEntity(pos) instanceof MailBoxBlockEntity mailbox) {
            mailbox.markPlaced();
        }
        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            if (state.getValue(HALF) == Half.BOTTOM && level.getBlockEntity(pos) instanceof MailBoxBlockEntity mailbox && !mailbox.getItem().isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY() + 0.7D, pos.getZ(), mailbox.getItem());
            }
            if (state.getValue(HALF) == Half.BOTTOM) {
                BlockPos abovePos = pos.above();
                BlockState aboveState = level.getBlockState(abovePos);
                if (aboveState.getBlock() == this && aboveState.getValue(HALF) == Half.TOP) {
                    level.setBlock(abovePos, Blocks.AIR.defaultBlockState(), 35);
                }
            } else {
                BlockPos belowPos = pos.below();
                BlockState belowState = level.getBlockState(belowPos);
                if (belowState.getBlock() == this && belowState.getValue(HALF) == Half.BOTTOM) {
                    level.setBlock(belowPos, Blocks.AIR.defaultBlockState(), 35);
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        Half half = state.getValue(HALF);
        return half == Half.BOTTOM ? BOTTOM_SHAPES.get(facing) : TOP_SHAPES.get(facing);
    }

    private static VoxelShape makeBottomShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.125, 0, 0.125, 0.875, 0.1875, 0.875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.3125, 0.1875, 0.3125, 0.6875, 0.5, 0.6875), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0.5, 0, 1, 0.625, 1), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.0625, 0.625, 0.0625, 0.9375, 1, 0.9375), BooleanOp.OR);
        return shape;
    }

    private static VoxelShape makeTopShape() {
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.4375, 0.1875, 0.4375, 0.5625, 0.8125, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.0625, 0.8125, 0.4375, 0.9375, 0.9375, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0, 0, 0, 1, 0.1875, 1), BooleanOp.OR);
        return shape;
    }

    public static BlockPos bottom(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == Half.TOP ? pos.below() : pos;
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos bottom = bottom(state, pos);
        if (!(level.getBlockEntity(bottom) instanceof MailBoxBlockEntity mailbox)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.isEmpty() || !mailbox.isOpen() || player.isShiftKeyDown() || !mailbox.getItem().isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide()) {
            mailbox.setItem(stack.split(1));
            level.playSound(null, bottom, SoundEventRegistry.MAILBOX_INSERT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos bottom = bottom(state, pos);
        if (!(level.getBlockEntity(bottom) instanceof MailBoxBlockEntity mailbox)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!mailbox.isOpen()) {
            mailbox.setOpen(true, player);
            level.playSound(null, bottom, SoundEventRegistry.MAILBOX_OPEN.get(), SoundSource.BLOCKS, 1.0F, 0.95F + level.getRandom().nextFloat() * 0.1F);
        } else if (!player.isShiftKeyDown() && !mailbox.getItem().isEmpty() && player.getMainHandItem().isEmpty()) {
            ItemStack taken = mailbox.takeItem();
            level.playSound(null, bottom, SoundEventRegistry.MAILBOX_TAKE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                BlockNotice.send(serverPlayer, bottom, Component.translatable("notice.harvestfall.mailbox.taken", taken.getHoverName()));
            }
            if (!player.addItem(taken)) {
                player.drop(taken, false);
            }
        } else {
            mailbox.setOpen(false, player);
            level.playSound(null, bottom, SoundEventRegistry.MAILBOX_CLOSE.get(), SoundSource.BLOCKS, 1.0F, 0.95F + level.getRandom().nextFloat() * 0.1F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide() || state.getValue(HALF) != Half.BOTTOM || type != EntityTypeRegistry.MAILBOX.get()) {
            return null;
        }
        return (tickLevel, tickPos, tickState, blockEntity) -> MailBoxBlockEntity.clientTick(tickLevel, tickPos, tickState, (MailBoxBlockEntity) blockEntity);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        if (blockState.getValue(HALF) == Half.BOTTOM) {
            return new MailBoxBlockEntity(blockPos, blockState);
        }
        return null;
    }
}
