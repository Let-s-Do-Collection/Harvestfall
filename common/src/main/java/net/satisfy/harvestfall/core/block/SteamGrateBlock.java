package net.satisfy.harvestfall.core.block;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.satisfy.harvestfall.core.block.entity.SteamGrateBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class SteamGrateBlock extends DirectionalBlock implements EntityBlock {
    public static final MapCodec<SteamGrateBlock> CODEC = simpleCodec(SteamGrateBlock::new);
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);
    private static final double SURFACE = 2.0D / 16.0D;

    static {
        SHAPES.put(Direction.UP, Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D));
        SHAPES.put(Direction.DOWN, Block.box(0.0D, 14.0D, 0.0D, 16.0D, 16.0D, 16.0D));
        SHAPES.put(Direction.NORTH, Block.box(0.0D, 0.0D, 14.0D, 16.0D, 16.0D, 16.0D));
        SHAPES.put(Direction.SOUTH, Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 2.0D));
        SHAPES.put(Direction.WEST, Block.box(14.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D));
        SHAPES.put(Direction.EAST, Block.box(0.0D, 0.0D, 0.0D, 2.0D, 16.0D, 16.0D));
    }

    public SteamGrateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.DOWN));
    }

    @Override
    protected @NotNull MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) != 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        Vec3 at = point(pos, facing, random);
        level.addParticle(ParticleTypes.WHITE_SMOKE, at.x, at.y, at.z, facing.getStepX() * 0.02D, facing.getStepY() * 0.02D + 0.005D, facing.getStepZ() * 0.02D);
    }

    public static void hiss(ServerLevel level, BlockPos pos, BlockState state) {
        puff(level, pos, state, ParticleTypes.WHITE_SMOKE, 8, 0.08D);
    }

    public static void blast(ServerLevel level, BlockPos pos, BlockState state) {
        puff(level, pos, state, ParticleTypes.CLOUD, 30, 0.3D);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.2F, 0.6F + level.random.nextFloat() * 0.2F);
    }

    private static void puff(ServerLevel level, BlockPos pos, BlockState state, ParticleOptions particle, int count, double speed) {
        Direction facing = state.getValue(FACING);
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            Vec3 at = point(pos, facing, random);
            double vx = facing.getStepX() + (random.nextDouble() - 0.5D) * 0.2D;
            double vy = facing.getStepY() + (random.nextDouble() - 0.5D) * 0.2D;
            double vz = facing.getStepZ() + (random.nextDouble() - 0.5D) * 0.2D;
            level.sendParticles(particle, at.x, at.y, at.z, 0, vx, vy, vz, speed * (0.6D + random.nextDouble() * 0.6D));
        }
    }

    private static Vec3 point(BlockPos pos, Direction facing, RandomSource random) {
        double u = random.nextDouble() * 0.8D + 0.1D;
        double v = random.nextDouble() * 0.8D + 0.1D;
        Vec3 base = Vec3.atLowerCornerOf(pos);
        double outer = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? SURFACE : 1.0D - SURFACE;
        return switch (facing.getAxis()) {
            case X -> base.add(outer, u, v);
            case Y -> base.add(u, outer, v);
            case Z -> base.add(u, v, outer);
        };
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SteamGrateBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != EntityTypeRegistry.STEAM_GRATE.get() ? null : (BlockEntityTicker<T>) (BlockEntityTicker<SteamGrateBlockEntity>) SteamGrateBlockEntity::serverTick;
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
