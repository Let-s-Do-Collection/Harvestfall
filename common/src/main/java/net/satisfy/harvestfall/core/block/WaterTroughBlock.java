package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.WaterTroughBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class WaterTroughBlock extends BaseEntityBlock {
    public static final MapCodec<WaterTroughBlock> CODEC = simpleCodec(WaterTroughBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);

    public WaterTroughBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, Part.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    public static Direction side(BlockState state) {
        return state.getValue(FACING).getClockWise();
    }

    public static boolean connects(BlockState state, BlockState neighbor) {
        return neighbor.getBlock() instanceof WaterTroughBlock && neighbor.getValue(FACING).getAxis() == state.getValue(FACING).getAxis();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState neighbor = context.getLevel().getBlockState(context.getClickedPos().relative(direction));
            if (neighbor.getBlock() instanceof WaterTroughBlock && side(neighbor).getAxis() == direction.getAxis()) {
                facing = neighbor.getValue(FACING);
                break;
            }
        }
        return connect(defaultBlockState().setValue(FACING, facing), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction.getAxis() == side(state).getAxis() ? connect(state, level, pos) : state;
    }

    private static BlockState connect(BlockState state, BlockGetter level, BlockPos pos) {
        Direction side = side(state);
        boolean right = connects(state, level.getBlockState(pos.relative(side)));
        boolean left = connects(state, level.getBlockState(pos.relative(side.getOpposite())));
        Part part = left && right ? Part.MIDDLE : right ? Part.LEFT : left ? Part.RIGHT : Part.SINGLE;
        return state.setValue(PART, part);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this) && !level.isClientSide) {
            WaterTroughBlockEntity.Group group = WaterTroughBlockEntity.group(level, pos);
            group.distribute(group.amount());
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this) && !level.isClientSide) {
            Direction side = side(state);
            for (Direction direction : new Direction[]{side, side.getOpposite()}) {
                if (connects(state, level.getBlockState(pos.relative(direction)))) {
                    WaterTroughBlockEntity.Group group = WaterTroughBlockEntity.group(level, pos.relative(direction));
                    group.distribute(group.amount());
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        WaterTroughBlockEntity.Group group = WaterTroughBlockEntity.group(level, pos);
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (stack.is(Items.WATER_BUCKET)) {
            return transfer(group, WaterTroughBlockEntity.BUCKET, stack, new ItemStack(Items.BUCKET), SoundEvents.BUCKET_EMPTY, GameEvent.FLUID_PLACE, level, pos, player, hand);
        }
        if (stack.is(Items.BUCKET)) {
            return transfer(group, -WaterTroughBlockEntity.BUCKET, stack, new ItemStack(Items.WATER_BUCKET), SoundEvents.BUCKET_FILL, GameEvent.FLUID_PICKUP, level, pos, player, hand);
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            return transfer(group, -1, stack, PotionContents.createItemStack(Items.POTION, Potions.WATER), SoundEvents.BOTTLE_FILL, GameEvent.FLUID_PICKUP, level, pos, player, hand);
        }
        if (stack.is(Items.POTION) && potion != null && potion.is(Potions.WATER)) {
            return transfer(group, 1, stack, new ItemStack(Items.GLASS_BOTTLE), SoundEvents.BOTTLE_EMPTY, GameEvent.FLUID_PLACE, level, pos, player, hand);
        }
        DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
        if (dyed != null) {
            if (group.amount() < 1) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                ItemStack washed = stack.copyWithCount(1);
                washed.remove(DataComponents.DYED_COLOR);
                group.add(-1);
                group.tint(dyed.rgb());
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.setItemInHand(hand, washed);
                } else if (!player.getInventory().add(washed)) {
                    player.drop(washed, false);
                }
                splash(level, pos);
                level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        WaterTroughBlockEntity.Group group = WaterTroughBlockEntity.group(level, pos);
        if (!player.isOnFire() || group.amount() < 1) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            group.add(-1);
            player.clearFire();
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 1.4F);
            splash(level, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void splash(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5F, 0.9F + level.random.nextFloat() * 0.2F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.75, pos.getZ() + 0.5, 12, 0.25, 0.05, 0.25, 0.1);
        }
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !level.isClientSide && type == EntityTypeRegistry.WATER_TROUGH.get() ? (l, p, s, be) -> WaterTroughBlockEntity.tick(l, p, s, (WaterTroughBlockEntity) be) : null;
    }

    private static ItemInteractionResult transfer(WaterTroughBlockEntity.Group group, int amount, ItemStack stack, ItemStack result, SoundEvent sound, Holder<GameEvent> event,
                                                  Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (amount > 0 ? group.space() < amount : group.amount() < -amount) {
            return ItemInteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            group.add(amount);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result));
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, event, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof WaterTroughBlockEntity trough ? trough.getWater() * 15 / WaterTroughBlockEntity.CAPACITY : 0;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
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
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterTroughBlockEntity(pos, state);
    }

    public enum Part implements StringRepresentable {
        SINGLE, LEFT, MIDDLE, RIGHT;

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
