package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.harvestfall.core.block.entity.WaterTankBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WaterTankBlock extends BaseEntityBlock {
    public static final MapCodec<WaterTankBlock> CODEC = simpleCodec(WaterTankBlock::new);
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);

    public WaterTankBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TOP, true).setValue(BOTTOM, true).setValue(SHAPE, Shape.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TOP, BOTTOM, SHAPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connect(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return connect(state, level, pos);
    }

    private static BlockState connect(BlockState state, BlockGetter level, BlockPos pos) {
        boolean north = isTank(level.getBlockState(pos.north()));
        boolean east = isTank(level.getBlockState(pos.east()));
        boolean south = isTank(level.getBlockState(pos.south()));
        boolean west = isTank(level.getBlockState(pos.west()));
        return state.setValue(TOP, !isTank(level.getBlockState(pos.above())))
                .setValue(BOTTOM, !isTank(level.getBlockState(pos.below())))
                .setValue(SHAPE, Shape.of(north, east, south, west));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction direction) {
        return neighbor.is(this) || super.skipRendering(state, neighbor, direction);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        WaterTankBlockEntity.Group group = WaterTankBlockEntity.group(level, pos);
        if (stack.is(Items.WATER_BUCKET)) {
            if (group.space() < WaterTankBlockEntity.BUCKET) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.fill(WaterTankBlockEntity.BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.BUCKET)) {
            if (group.amount() < WaterTankBlockEntity.BUCKET) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.drain(WaterTankBlockEntity.BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (group.amount() < 1) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.drain(1);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (stack.is(Items.POTION) && potion != null && potion.is(Potions.WATER)) {
            if (group.space() < 1) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.fill(1);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        WaterTankBlockEntity.Group group = WaterTankBlockEntity.group(level, pos);
        if (group.amount() == 0) {
            return 0;
        }
        return 1 + group.amount() * 14 / group.capacity();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterTankBlockEntity(pos, state);
    }

    public static boolean isTank(BlockState state) {
        return state.getBlock() instanceof WaterTankBlock;
    }

    public enum Shape implements StringRepresentable {
        NONE, CENTER, NORTH, NORTH_EAST, EAST, SOUTH_EAST, SOUTH, SOUTH_WEST, WEST, NORTH_WEST;

        public static Shape of(boolean north, boolean east, boolean south, boolean west) {
            if (north && east && south && west) {
                return CENTER;
            }
            if (!north && east && south && west) {
                return NORTH;
            }
            if (north && !east && south && west) {
                return EAST;
            }
            if (north && east && !south && west) {
                return SOUTH;
            }
            if (north && east && south && !west) {
                return WEST;
            }
            if (!north && !west && east && south) {
                return NORTH_WEST;
            }
            if (!north && !east && south && west) {
                return NORTH_EAST;
            }
            if (!south && !east && north && west) {
                return SOUTH_EAST;
            }
            if (!south && !west && north && east) {
                return SOUTH_WEST;
            }
            return NONE;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase();
        }
    }
}
