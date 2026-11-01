package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CandelabraBlock extends Block {
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final IntegerProperty CANDLES = BlockStateProperties.CANDLES;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape BASE_SHAPE = Shapes.or(Block.box(4, 0, 4, 12, 5, 12), Block.box(7, 5, 7, 9, 16, 9));
    private static final VoxelShape STANDALONE_FOOT = Shapes.or(Block.box(6, 0, 6, 10, 2, 10), Block.box(7, 2, 7, 9, 6, 9));
    private static final VoxelShape STANDALONE_ARMS_X = Shapes.or(Block.box(1, 3, 7.5, 15, 8, 8.5), Block.box(1, 8, 6, 5, 9, 10), Block.box(11, 8, 6, 15, 9, 10), Block.box(2, 9, 7, 4, 14, 9), Block.box(12, 9, 7, 14, 14, 9));
    private static final VoxelShape STANDALONE_ARMS_Z = Shapes.or(Block.box(7.5, 3, 1, 8.5, 8, 15), Block.box(6, 8, 1, 10, 9, 5), Block.box(6, 8, 11, 10, 9, 15), Block.box(7, 9, 2, 9, 14, 4), Block.box(7, 9, 12, 9, 14, 14));
    private static final VoxelShape STANDALONE_CENTER = Shapes.or(Block.box(6, 6, 6, 10, 7, 10), Block.box(7, 7, 7, 9, 12, 9));
    private static final VoxelShape STANDALONE_SHAPE = Shapes.or(STANDALONE_FOOT, STANDALONE_CENTER);
    private static final VoxelShape STANDALONE_TWO_X_SHAPE = Shapes.or(STANDALONE_FOOT, STANDALONE_ARMS_X);
    private static final VoxelShape STANDALONE_TWO_Z_SHAPE = Shapes.or(STANDALONE_FOOT, STANDALONE_ARMS_Z);
    private static final VoxelShape STANDALONE_THREE_X_SHAPE = Shapes.or(STANDALONE_TWO_X_SHAPE, STANDALONE_CENTER);
    private static final VoxelShape STANDALONE_THREE_Z_SHAPE = Shapes.or(STANDALONE_TWO_Z_SHAPE, STANDALONE_CENTER);
    private static final VoxelShape STANDALONE_FOUR_SHAPE = Shapes.or(Block.box(6, 0, 6, 10, 2, 10), Block.box(7, 2, 7, 9, 7, 9), STANDALONE_ARMS_X.move(0, 1 / 16.0, 0), STANDALONE_ARMS_Z.move(0, 1 / 16.0, 0));
    private static final VoxelShape STEM_SHAPE = Block.box(7, 0, 7, 9, 16, 9);
    private static final VoxelShape TOP_POST = Block.box(7, 0, 7, 9, 4, 9);
    private static final VoxelShape CENTER_CANDLE = Shapes.or(Block.box(6, 4, 6, 10, 5, 10), Block.box(7, 5, 7, 9, 11, 9));
    private static final VoxelShape ARMS_X = Shapes.or(Block.box(1, 1, 7.5, 15, 6, 8.5), Block.box(1, 6, 6, 5, 7, 10), Block.box(11, 6, 6, 15, 7, 10), Block.box(2, 7, 7, 4, 13, 9), Block.box(12, 7, 7, 14, 13, 9));
    private static final VoxelShape ARMS_Z = Shapes.or(Block.box(7.5, 1, 1, 8.5, 6, 15), Block.box(6, 6, 1, 10, 7, 5), Block.box(6, 6, 11, 10, 7, 15), Block.box(7, 7, 2, 9, 13, 4), Block.box(7, 7, 12, 9, 13, 14));
    private static final VoxelShape ONE_CANDLE_SHAPE = Shapes.or(TOP_POST, CENTER_CANDLE);
    private static final VoxelShape TWO_CANDLES_X_SHAPE = Shapes.or(TOP_POST, ARMS_X);
    private static final VoxelShape TWO_CANDLES_Z_SHAPE = Shapes.or(TOP_POST, ARMS_Z);
    private static final VoxelShape THREE_CANDLES_X_SHAPE = Shapes.or(TWO_CANDLES_X_SHAPE, CENTER_CANDLE);
    private static final VoxelShape THREE_CANDLES_Z_SHAPE = Shapes.or(TWO_CANDLES_Z_SHAPE, CENTER_CANDLE);
    private static final VoxelShape FOUR_CANDLES_SHAPE = Shapes.or(TOP_POST, ARMS_X, ARMS_Z);

    public CandelabraBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PART, Part.STANDALONE).setValue(CANDLES, 1).setValue(LIT, false).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, CANDLES, LIT, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState below = level.getBlockState(pos.below());
        BlockState state = this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        if (below.is(this) && below.getValue(PART).hasCandles()) {
            state = state.setValue(CANDLES, below.getValue(CANDLES)).setValue(LIT, below.getValue(LIT)).setValue(FACING, below.getValue(FACING));
        }
        return state.setValue(PART, partFor(level, pos));
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction dir, BlockState adj, LevelAccessor level, BlockPos pos, BlockPos adjPos) {
        if (dir.getAxis() != Direction.Axis.Y) return state;
        Part part = partFor(level, pos);
        if (part == state.getValue(PART)) return state;
        BlockState updated = state.setValue(PART, part);
        if (!part.hasCandles()) {
            updated = updated.setValue(CANDLES, 1).setValue(LIT, false);
        }
        return updated;
    }

    private Part partFor(BlockGetter level, BlockPos pos) {
        boolean below = level.getBlockState(pos.below()).is(this);
        boolean above = level.getBlockState(pos.above()).is(this);
        if (below && above) return Part.STEM;
        if (below) return Part.TOP;
        if (above) return Part.BASE;
        return Part.STANDALONE;
    }

    @Override
    public @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Part part = state.getValue(PART);
        if (!part.hasCandles()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if ((stack.is(Items.CANDLE) || stack.is(this.asItem()) && hit.getDirection() != Direction.UP) && state.getValue(CANDLES) < 4) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(CANDLES, state.getValue(CANDLES) + 1), 3);
                level.playSound(null, pos, SoundEvents.CANDLE_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                stack.consume(1, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!state.getValue(LIT) && (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE))) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, true), 11);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                if (stack.is(Items.FLINT_AND_STEEL)) {
                    level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                } else {
                    level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                    stack.consume(1, player);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(LIT)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(LIT, false), 11);
            level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        } else {
            for (Vec3 flame : flames(state)) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + flame.x, pos.getY() + flame.y, pos.getZ() + flame.z, 0.0, 0.1, 0.0);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        for (Vec3 flame : flames(state)) {
            double x = pos.getX() + flame.x;
            double y = pos.getY() + flame.y;
            double z = pos.getZ() + flame.z;
            if (random.nextFloat() < 0.17F) {
                level.playLocalSound(x, y, z, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F, false);
            }
            if (random.nextFloat() < 0.3F) {
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
            }
            level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    private static List<Vec3> flames(BlockState state) {
        boolean alongZ = state.getValue(FACING).getAxis() == Direction.Axis.X;
        Vec3 left = alongZ ? flame(8, 13, 3) : flame(3, 13, 8);
        Vec3 right = alongZ ? flame(8, 13, 13) : flame(13, 13, 8);
        if (state.getValue(PART) == Part.STANDALONE) {
            return switch (state.getValue(CANDLES)) {
                case 2 -> List.of(alongZ ? flame(8, 14, 3) : flame(3, 14, 8), alongZ ? flame(8, 14, 13) : flame(13, 14, 8));
                case 3 -> List.of(alongZ ? flame(8, 14, 3) : flame(3, 14, 8), alongZ ? flame(8, 14, 13) : flame(13, 14, 8), flame(8, 12, 8));
                case 4 -> List.of(flame(3, 15, 8), flame(13, 15, 8), flame(8, 15, 3), flame(8, 15, 13));
                default -> List.of(flame(8, 12, 8));
            };
        }
        return switch (state.getValue(CANDLES)) {
            case 2 -> List.of(left, right);
            case 3 -> List.of(left, right, flame(8, 11, 8));
            case 4 -> List.of(flame(3, 13, 8), flame(13, 13, 8), flame(8, 13, 3), flame(8, 13, 13));
            default -> List.of(flame(8, 11, 8));
        };
    }

    private static Vec3 flame(double x, double y, double z) {
        return new Vec3(x / 16.0, y / 16.0, z / 16.0);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(PART)) {
            case STANDALONE -> switch (state.getValue(CANDLES)) {
                case 1 -> STANDALONE_SHAPE;
                case 4 -> STANDALONE_FOUR_SHAPE;
                case 2 -> state.getValue(FACING).getAxis() == Direction.Axis.X ? STANDALONE_TWO_Z_SHAPE : STANDALONE_TWO_X_SHAPE;
                default -> state.getValue(FACING).getAxis() == Direction.Axis.X ? STANDALONE_THREE_Z_SHAPE : STANDALONE_THREE_X_SHAPE;
            };
            case BASE -> BASE_SHAPE;
            case STEM -> STEM_SHAPE;
            case TOP -> switch (state.getValue(CANDLES)) {
                case 1 -> ONE_CANDLE_SHAPE;
                case 4 -> FOUR_CANDLES_SHAPE;
                case 2 -> state.getValue(FACING).getAxis() == Direction.Axis.X ? TWO_CANDLES_Z_SHAPE : TWO_CANDLES_X_SHAPE;
                default -> state.getValue(FACING).getAxis() == Direction.Axis.X ? THREE_CANDLES_Z_SHAPE : THREE_CANDLES_X_SHAPE;
            };
        };
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public static int lightLevel(BlockState state) {
        return state.getValue(LIT) ? 3 * state.getValue(CANDLES) : 0;
    }

    public enum Part implements StringRepresentable {
        STANDALONE("standalone"),
        BASE("base"),
        STEM("stem"),
        TOP("top");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        public boolean hasCandles() {
            return this == STANDALONE || this == TOP;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }
}
