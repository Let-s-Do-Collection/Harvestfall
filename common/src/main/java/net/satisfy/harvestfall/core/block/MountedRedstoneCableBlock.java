package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.MountedRedstoneCableBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WaterTankBlockEntity;
import net.satisfy.harvestfall.core.redstone.RedstoneWires;
import net.satisfy.harvestfall.core.redstone.TransformerField;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class MountedRedstoneCableBlock extends Block implements EntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final int MAX_POWER = 255;
    private static final Map<Direction, BooleanProperty> FACES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
            Direction.DOWN, Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.0D, 16.0D),
            Direction.UP, Block.box(0.0D, 15.0D, 0.0D, 16.0D, 16.0D, 16.0D),
            Direction.NORTH, Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 1.0D),
            Direction.SOUTH, Block.box(0.0D, 0.0D, 15.0D, 16.0D, 16.0D, 16.0D),
            Direction.WEST, Block.box(0.0D, 0.0D, 0.0D, 1.0D, 16.0D, 16.0D),
            Direction.EAST, Block.box(15.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D));

    static {
        for (Direction direction : Direction.values()) {
            FACES.put(direction, BooleanProperty.create("face_" + direction.getName()));
        }
    }

    public MountedRedstoneCableBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(POWERED, false);
        for (Direction direction : Direction.values()) {
            state = state.setValue(FACES.get(direction), false);
        }
        this.registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
        FACES.values().forEach(builder::add);
    }

    public static boolean hasFace(BlockState state, Direction side) {
        return state.getBlock() instanceof MountedRedstoneCableBlock && state.getValue(FACES.get(side));
    }

    public static boolean canAttach(LevelReader level, BlockPos pos, Direction side) {
        BlockPos support = pos.relative(side);
        return level.getBlockState(support).isFaceSturdy(level, support, side.getOpposite());
    }

    public static boolean canAddFace(BlockState state, BlockPlaceContext context) {
        if (context.replacingClickedOnBlock() || !context.getItemInHand().is(ObjectRegistry.REDSTONE_CABLE.get().asItem())) {
            return false;
        }
        Direction side = context.getClickedFace().getOpposite();
        if (state.getBlock() instanceof RedStoneWireBlock ? side == Direction.DOWN : hasFace(state, side)) {
            return false;
        }
        return canAttach(context.getLevel(), context.getClickedPos(), side);
    }

    public static BlockState withFace(BlockState existing, LevelAccessor level, BlockPos pos, Direction side) {
        BlockState state = existing.getBlock() instanceof MountedRedstoneCableBlock ? existing : ObjectRegistry.MOUNTED_REDSTONE_CABLE.get().defaultBlockState();
        if (existing.getBlock() instanceof RedStoneWireBlock) {
            state = state.setValue(FACES.get(Direction.DOWN), true);
        }
        return state.setValue(FACES.get(side), true);
    }

    public static int powerAt(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof RedStoneWireBlock) {
            return state.getValue(RedStoneWireBlock.POWER);
        }
        if (state.getBlock() instanceof MountedRedstoneCableBlock && level.getBlockEntity(pos) instanceof MountedRedstoneCableBlockEntity cable) {
            return cable.getPower();
        }
        return -1;
    }

    private static boolean hasCableOn(BlockGetter level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof RedStoneWireBlock) {
            return side == Direction.DOWN;
        }
        return hasFace(state, side);
    }

    public static int cornerPower(BlockGetter level, BlockPos pos, Direction side) {
        int best = -1;
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() == side.getAxis()) {
                continue;
            }
            BlockPos corner = pos.relative(direction).relative(side);
            if (hasCableOn(level, corner, direction.getOpposite())) {
                best = Math.max(best, powerAt(level, corner));
            }
        }
        return best;
    }

    public static boolean connects(BlockGetter level, BlockPos pos, BlockState state, Direction side, Direction direction) {
        if (hasFace(state, direction)) {
            return true;
        }
        BlockPos next = pos.relative(direction);
        if (hasCableOn(level, next, side) || hasCableOn(level, next.relative(side), direction.getOpposite())) {
            return true;
        }
        BlockState neighbor = level.getBlockState(next);
        if (neighbor.getBlock() instanceof BigButtonBlock) {
            return neighbor.getValue(BigButtonBlock.FACING) == side.getOpposite();
        }
        if (reachesHousing(level, pos, side, direction)) {
            return true;
        }
        return !(neighbor.getBlock() instanceof MountedRedstoneCableBlock) && !(neighbor.getBlock() instanceof RedStoneWireBlock) && neighbor.isSignalSource();
    }

    public static boolean reachesHousing(BlockGetter level, BlockPos pos, Direction side, Direction direction) {
        BlockState neighbor = level.getBlockState(pos.relative(direction));
        return neighbor.getBlock() instanceof WarningLightBlock && neighbor.getValue(WarningLightBlock.FACING) == side.getOpposite();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = state;
        for (Direction direction : Direction.values()) {
            rotated = rotated.setValue(FACES.get(rotation.rotate(direction)), state.getValue(FACES.get(direction)));
        }
        return rotated;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state;
        for (Direction direction : Direction.values()) {
            mirrored = mirrored.setValue(FACES.get(mirror.mirror(direction)), state.getValue(FACES.get(direction)));
        }
        return mirrored;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MountedRedstoneCableBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Shapes.empty();
        for (Direction direction : Direction.values()) {
            if (hasFace(state, direction)) {
                shape = Shapes.or(shape, SHAPES.get(direction));
            }
        }
        return shape;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return canAddFace(state, context);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        boolean any = false;
        for (Direction direction : Direction.values()) {
            if (hasFace(state, direction)) {
                if (!canAttach(level, pos, direction)) {
                    return false;
                }
                any = true;
            }
        }
        return any;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (hasFace(state, direction) && !canAttach(level, pos, direction)) {
            state = state.setValue(FACES.get(direction), false);
            if (level instanceof Level world && !world.isClientSide) {
                Block.popResource(world, pos, new ItemStack(ObjectRegistry.REDSTONE_CABLE.get()));
            }
            if (!canSurvive(state, level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        level.scheduleTick(pos, this, 1);
        notifyAround(level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        updatePower(level, pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.is(newState.getBlock())) {
            return;
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!level.isClientSide) {
            notifyAround(level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        if (!canSurvive(state, level, pos)) {
            dropResources(state, level, pos, level.getBlockEntity(pos));
            level.removeBlock(pos, false);
            return;
        }
        updatePower(level, pos, state);
    }

    private void updatePower(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof MountedRedstoneCableBlockEntity cable)) {
            return;
        }
        int target = calculateTargetStrength(level, pos, state);
        if (cable.getPower() == target) {
            return;
        }
        cable.setPower(target);
        if (state.getValue(POWERED) != target > 0) {
            level.setBlock(pos, state.setValue(POWERED, target > 0), Block.UPDATE_CLIENTS);
        }
        notifyAround(level, pos);
    }

    private int calculateTargetStrength(Level level, BlockPos pos, BlockState state) {
        int direct;
        RedstoneWires.setShouldSignal(false);
        TransformerField.suppress(true);
        try {
            direct = level.getBestNeighborSignal(pos);
        } finally {
            RedstoneWires.setShouldSignal(true);
            TransformerField.suppress(false);
        }
        int wire = direct;
        for (Direction direction : Direction.values()) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (neighbor.getBlock() instanceof BigRedButtonBlock && neighbor.getValue(BigRedButtonBlock.POWERED)) {
                return MAX_POWER;
            }
            if (neighbor.getBlock() instanceof TerminalBlock && neighbor.getValue(TerminalBlock.POWERED)) {
                wire = Math.max(wire, TerminalBlock.CABLE_POWER);
            }
            if (neighbor.getBlock() instanceof WaterTankBlock && level.getBlockEntity(pos.relative(direction)) instanceof WaterTankBlockEntity tank && tank.getWater() > 0) {
                wire = Math.max(wire, TerminalBlock.CABLE_POWER);
            }
            if (hasFace(state, direction)) {
                wire = Math.max(wire, cornerPower(level, pos, direction) - 1);
                continue;
            }
            wire = Math.max(wire, powerAt(level, pos.relative(direction)) - 1);
        }
        return wire;
    }

    private void notifyAround(Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return RedstoneWires.shouldSignal();
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return hasFace(state, direction.getOpposite()) ? getSignal(state, level, pos, direction) : 0;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (!RedstoneWires.shouldSignal() || !state.getValue(POWERED)) {
            return 0;
        }
        return Mth.clamp(powerAt(level, pos), 0, 15);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ObjectRegistry.REDSTONE_CABLE.get());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED) || random.nextInt(35) != 0) {
            return;
        }
        Direction side = Direction.getRandom(random);
        if (!hasFace(state, side)) {
            return;
        }
        double x = pos.getX() + 0.5D + side.getStepX() * 0.42D + (side.getStepX() == 0 ? random.nextDouble() * 0.6D - 0.3D : 0.0D);
        double y = pos.getY() + 0.5D + side.getStepY() * 0.42D + (side.getStepY() == 0 ? random.nextDouble() * 0.6D - 0.3D : 0.0D);
        double z = pos.getZ() + 0.5D + side.getStepZ() * 0.42D + (side.getStepZ() == 0 ? random.nextDouble() * 0.6D - 0.3D : 0.0D);
        int sparks = 1 + random.nextInt(3);
        for (int i = 0; i < sparks; i++) {
            level.addParticle(ParticleTypeRegistry.ELECTRIC_SPARK.get(), x, y, z, (random.nextDouble() - 0.5D) * 0.12D - side.getStepX() * 0.08D, (random.nextDouble() - 0.5D) * 0.12D - side.getStepY() * 0.08D, (random.nextDouble() - 0.5D) * 0.12D - side.getStepZ() * 0.08D);
        }
    }
}
