package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.satisfy.foundation.block.ClothColor;
import net.satisfy.foundation.util.DyeHelper;
import net.satisfy.harvestfall.core.block.entity.TransformerBlockEntity;
import net.satisfy.harvestfall.core.redstone.TransformerField;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TransformerBlock extends BaseEntityBlock {
    public static final MapCodec<TransformerBlock> CODEC = simpleCodec(TransformerBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty BROKEN = BooleanProperty.create("broken");
    public static final EnumProperty<ClothColor> COLOR = EnumProperty.create("color", ClothColor.class);
    private static final int SWITCH_DELAY = 20;
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 15.0D, 14.0D);

    public TransformerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(ACTIVE, false).setValue(BROKEN, false).setValue(COLOR, ClothColor.NONE));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, ACTIVE, BROKEN, COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(POWERED, TransformerField.hasInput(context.getLevel(), context.getClickedPos()));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this) && state.getValue(POWERED)) {
            level.scheduleTick(pos, this, SWITCH_DELAY);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        boolean powered = TransformerField.hasInput(level, pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, SWITCH_DELAY);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof TransformerBlockEntity transformer) {
            transformer.updateActive();
        }
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(BROKEN) && level.getBlockEntity(pos) instanceof TransformerBlockEntity transformer && transformer.tryRepair(player, stack)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.getItem() instanceof DyeItem dye && state.getValue(COLOR).color() != dye.getDyeColor()) {
            return DyeHelper.apply(stack, dye.getDyeColor(), state.setValue(COLOR, ClothColor.of(dye.getDyeColor())), level, pos, player);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TransformerBlockEntity transformer ? transformer.getComparatorOutput() : 0;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, EntityTypeRegistry.TRANSFORMER.get(), level.isClientSide ? TransformerBlockEntity::clientTick : TransformerBlockEntity::serverTick);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !newState.is(this) && state.getValue(ACTIVE)) {
            int range = level.getBlockEntity(pos) instanceof TransformerBlockEntity transformer ? transformer.getFieldRange() : PlatformHelper.getTransformerRange();
            TransformerField.set(level, pos, 0);
            TransformerField.notifyArea(level, pos, this, range + TransformerField.FALLOFF);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    public static double mufflerX(BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return pos.getX() + 0.5D - facing.getStepX() * 6.0D / 16.0D + facing.getCounterClockWise().getStepX() * 2.0D / 16.0D;
    }

    public static double mufflerZ(BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return pos.getZ() + 0.5D - facing.getStepZ() * 6.0D / 16.0D + facing.getCounterClockWise().getStepZ() * 2.0D / 16.0D;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BROKEN)) {
            if (random.nextInt(2) == 0) {
                level.addParticle(ParticleTypes.LARGE_SMOKE, mufflerX(state, pos), pos.getY() + 1.0D, mufflerZ(state, pos), 0.0D, 0.04D, 0.0D);
            }
            if (random.nextInt(6) == 0) {
                level.addParticle(random.nextBoolean() ? ParticleTypeRegistry.ELECTRIC_SPARK.get() : ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + 0.3D + random.nextDouble() * 0.5D, pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
                if (level.getBlockEntity(pos) instanceof TransformerBlockEntity transformer) {
                    transformer.jolt(random, 1.4F);
                }
            }
            return;
        }
        if (!state.getValue(ACTIVE)) {
            return;
        }
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, mufflerX(state, pos), pos.getY() + 1.0D, mufflerZ(state, pos), 0.0D, 0.03D, 0.0D);
        }
        if (random.nextInt(4) == 0) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            double x = pos.getX() + 0.5D + side.getStepX() * 0.4D + (side.getStepX() == 0 ? random.nextDouble() * 0.6D - 0.3D : 0.0D);
            double z = pos.getZ() + 0.5D + side.getStepZ() * 0.4D + (side.getStepZ() == 0 ? random.nextDouble() * 0.6D - 0.3D : 0.0D);
            level.addParticle(random.nextBoolean() ? ParticleTypeRegistry.ELECTRIC_SPARK.get() : ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 0.2D + random.nextDouble() * 0.6D, z, side.getStepX() * 0.05D, 0.02D, side.getStepZ() * 0.05D);
        }
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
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
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TransformerBlockEntity(pos, state);
    }
}
