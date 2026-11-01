package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.satisfy.harvestfall.core.entity.Strawlurker;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.MobSpawnType;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.world.structure.MineTracker;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class HayPileBlock extends SlabBlock {
    public static final BooleanProperty LURKING = BooleanProperty.create("lurking");
    private static final int CHECK_INTERVAL = 10;
    private static final double TRIGGER_RANGE = 4.0D;

    public HayPileBlock(BlockBehaviour.Properties properties) {
        super(properties.sound(SoundType.GRASS).noOcclusion());
        this.registerDefaultState(this.defaultBlockState().setValue(LURKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LURKING);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(LURKING);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, CHECK_INTERVAL);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (state.getValue(LURKING)) {
            level.scheduleTick(pos, this, CHECK_INTERVAL);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LURKING) || !PlatformHelper.isHayPileAmbushesEnabled()) {
            return;
        }
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, TRIGGER_RANGE, target -> target instanceof Player candidate && !candidate.isCreative() && !candidate.isSpectator());
        if (player != null && level.getDifficulty() != Difficulty.PEACEFUL) {
            level.setBlock(pos, state.setValue(LURKING, false), Block.UPDATE_ALL);
            ambush(level, pos, player);
            return;
        }
        level.scheduleTick(pos, this, CHECK_INTERVAL);
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (state.getValue(LURKING) && level.getDifficulty() != Difficulty.PEACEFUL) {
            ambush(level, pos, level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LURKING) || !PlatformHelper.isHayPileAmbushesEnabled()) {
            return;
        }
        if (random.nextInt(14) == 0) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEventRegistry.HAY_PILE_RUSTLE.get(), SoundSource.BLOCKS, 0.5F + random.nextFloat() * 0.3F, 0.8F + random.nextFloat() * 0.4F, false);
        }
        if (random.nextInt(3) == 0) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            double top = state.getValue(TYPE) == SlabType.BOTTOM ? 0.5D : 1.0D;
            double x = pos.getX() + 0.5D + side.getStepX() * 0.52D + (side.getStepX() == 0 ? random.nextDouble() - 0.5D : 0.0D);
            double z = pos.getZ() + 0.5D + side.getStepZ() * 0.52D + (side.getStepZ() == 0 ? random.nextDouble() - 0.5D : 0.0D);
            double y = pos.getY() + top * (0.4D + random.nextDouble() * 0.6D);
            level.addParticle(ParticleTypeRegistry.STRAW.get(), x, y, z, side.getStepX() * 0.02D, 0.0D, side.getStepZ() * 0.02D);
        }
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        entity.causeFallDamage(distance, 0.0F, level.damageSources().fall());
        if (!level.isClientSide) {
            for (int i = 0; i < 140; i++) {
                double px = entity.getX() + (level.random.nextDouble() - 0.5) * 1.6;
                double py = pos.getY() + 0.6 + level.random.nextDouble();
                double pz = entity.getZ() + (level.random.nextDouble() - 0.5) * 1.6;
                double vy = 0.02 + level.random.nextDouble() * 0.08;
                level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), px, py, pz, 0.0, vy, 0.0);
            }
            level.playSound(null, pos, SoundEvents.GRASS_STEP, SoundSource.BLOCKS, 0.8F, 0.8F + level.random.nextFloat() * 0.2F);
        }
    }

    private static void ambush(ServerLevel level, BlockPos pos, @Nullable Player player) {
        if (MineTracker.floorAt(level, pos) != 1) {
            Strawlurker.emerge(level, pos, player);
            return;
        }
        Harrower harrower = EntityTypeRegistry.HARROWER.get().create(level);
        if (harrower == null) {
            return;
        }
        harrower.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
        harrower.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
        harrower.setPersistenceRequired();
        harrower.setDeltaMovement(0.0D, 0.4D, 0.0D);
        level.addFreshEntity(harrower);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(pos)), pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 20, 0.4D, 0.4D, 0.4D, 0.05D);
        if (player != null) {
            harrower.raiseAlarm(player);
        }
    }
}
