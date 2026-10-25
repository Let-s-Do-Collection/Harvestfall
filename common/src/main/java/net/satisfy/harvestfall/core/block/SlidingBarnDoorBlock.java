package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.SlidingBarnDoorBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SlidingBarnDoorBlock extends BaseEntityBlock {
    public static final MapCodec<SlidingBarnDoorBlock> CODEC = simpleCodec(SlidingBarnDoorBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 5);
    public static final EnumProperty<HingeSide> HINGE = EnumProperty.create("hinge", HingeSide.class);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final int MASTER = 0;
    private static final int PARTS = 6;
    private static final double THICKNESS = 3.0 / 16.0;
    private static final double OPEN_WIDTH = 6.0 / 16.0;
    private static final double OPEN_INSET = 1.0 / 16.0;

    public SlidingBarnDoorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, MASTER).setValue(HINGE, HingeSide.LEFT).setValue(OPEN, false));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, HINGE, OPEN);
    }

    public static Direction lateral(Direction facing, HingeSide hinge) {
        return hinge == HingeSide.RIGHT ? facing.getClockWise() : facing.getCounterClockWise();
    }

    public static BlockPos partPos(BlockPos master, Direction facing, HingeSide hinge, int part) {
        return master.relative(lateral(facing, hinge), part % 2).above(part / 2);
    }

    public static BlockPos masterPos(BlockPos pos, BlockState state) {
        int part = state.getValue(PART);
        return pos.relative(lateral(state.getValue(FACING), state.getValue(HINGE)), -(part % 2)).below(part / 2);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return state.getValue(PART) == MASTER ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (!state.getValue(OPEN)) {
            return switch (facing) {
                case NORTH -> Shapes.box(0.0, 0.0, 0.0, 1.0, 1.0, THICKNESS);
                case SOUTH -> Shapes.box(0.0, 0.0, 1.0 - THICKNESS, 1.0, 1.0, 1.0);
                case WEST -> Shapes.box(0.0, 0.0, 0.0, THICKNESS, 1.0, 1.0);
                default -> Shapes.box(1.0 - THICKNESS, 0.0, 0.0, 1.0, 1.0, 1.0);
            };
        }
        if (state.getValue(PART) % 2 == 0) {
            return Shapes.empty();
        }
        Direction side = lateral(facing, state.getValue(HINGE));
        double d0 = OPEN_INSET, d1 = OPEN_INSET + THICKNESS;
        return switch (facing) {
            case NORTH -> side == Direction.WEST ? Shapes.box(0.0, 0.0, d0, OPEN_WIDTH, 1.0, d1) : Shapes.box(1.0 - OPEN_WIDTH, 0.0, d0, 1.0, 1.0, d1);
            case SOUTH -> side == Direction.WEST ? Shapes.box(0.0, 0.0, 1.0 - d1, OPEN_WIDTH, 1.0, 1.0 - d0) : Shapes.box(1.0 - OPEN_WIDTH, 0.0, 1.0 - d1, 1.0, 1.0, 1.0 - d0);
            case WEST -> side == Direction.NORTH ? Shapes.box(d0, 0.0, 0.0, d1, 1.0, OPEN_WIDTH) : Shapes.box(d0, 0.0, 1.0 - OPEN_WIDTH, d1, 1.0, 1.0);
            default -> side == Direction.NORTH ? Shapes.box(1.0 - d1, 0.0, 0.0, 1.0 - d0, 1.0, OPEN_WIDTH) : Shapes.box(1.0 - d1, 0.0, 1.0 - OPEN_WIDTH, 1.0 - d0, 1.0, 1.0);
        };
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos master = context.getClickedPos();
        Level level = context.getLevel();
        double hitX = context.getClickLocation().x - master.getX();
        double hitZ = context.getClickLocation().z - master.getZ();
        HingeSide hinge = switch (facing) {
            case NORTH -> hitX > 0.5 ? HingeSide.RIGHT : HingeSide.LEFT;
            case SOUTH -> hitX > 0.5 ? HingeSide.LEFT : HingeSide.RIGHT;
            case WEST -> hitZ > 0.5 ? HingeSide.LEFT : HingeSide.RIGHT;
            default -> hitZ > 0.5 ? HingeSide.RIGHT : HingeSide.LEFT;
        };
        for (int part = 0; part < PARTS; part++) {
            BlockPos pos = partPos(master, facing, hinge, part);
            if (pos.getY() >= level.getMaxBuildHeight() || !level.getBlockState(pos).canBeReplaced(context)) {
                return null;
            }
        }
        return this.defaultBlockState().setValue(FACING, facing).setValue(HINGE, hinge);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        for (int part = 0; part < PARTS; part++) {
            if (part != MASTER) {
                level.setBlock(partPos(pos, state.getValue(FACING), state.getValue(HINGE), part), state.setValue(PART, part), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockPos master = masterPos(pos, state);
        for (int part = 0; part < PARTS; part++) {
            BlockPos other = partPos(master, state.getValue(FACING), state.getValue(HINGE), part);
            if (other.equals(neighborPos)) {
                boolean intact = neighborState.is(this) && neighborState.getValue(PART) == part && neighborState.getValue(FACING) == state.getValue(FACING) && neighborState.getValue(HINGE) == state.getValue(HINGE);
                return intact ? state : Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            BlockPos master = masterPos(pos, state);
            for (int part = 0; part < PARTS; part++) {
                BlockPos other = partPos(master, state.getValue(FACING), state.getValue(HINGE), part);
                if (!other.equals(pos) && level.getBlockState(other).is(this)) {
                    level.setBlock(other, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        boolean open = !state.getValue(OPEN);
        BlockPos master = masterPos(pos, state);
        for (int part = 0; part < PARTS; part++) {
            BlockPos other = partPos(master, state.getValue(FACING), state.getValue(HINGE), part);
            BlockState otherState = level.getBlockState(other);
            if (otherState.is(this)) {
                level.setBlock(other, otherState.setValue(OPEN, open), Block.UPDATE_CLIENTS);
            }
        }
        float pitch = 1.2F + level.getRandom().nextFloat() * 0.4F;
        level.playSound(null, master, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7F, pitch);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.CONSUME;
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

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == MASTER ? new SlidingBarnDoorBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? createTickerHelper(type, EntityTypeRegistry.SLIDING_BARN_DOOR.get(), SlidingBarnDoorBlockEntity::clientTick) : null;
    }

    public enum HingeSide implements StringRepresentable {
        LEFT("left"), RIGHT("right");

        private final String name;

        HingeSide(String name) {
            this.name = name;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }
}
