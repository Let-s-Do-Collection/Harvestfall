package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public class CaveInTriggerBlockEntity extends BlockEntity {
    private static final int GROUP_RANGE = 4;
    private static final int DELAY = 30;
    private static final int RADIUS = 2;
    private static final int CEILING_SEARCH = 10;
    private boolean fired;
    private int countdown;

    public CaveInTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.CAVE_IN_TRIGGER.get(), pos, state);
    }

    public static void springAround(Level level, BlockPos center) {
        for (BlockPos near : BlockPos.betweenClosed(center.offset(-GROUP_RANGE, -1, -GROUP_RANGE), center.offset(GROUP_RANGE, 1, GROUP_RANGE))) {
            if (level.getBlockEntity(near) instanceof CaveInTriggerBlockEntity trigger) {
                trigger.spring();
            }
        }
    }

    public void spring() {
        if (fired || level == null) {
            return;
        }
        fired = true;
        countdown = DELAY;
        level.playSound(null, worldPosition, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.BLOCKS, 0.8F, 0.5F);
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CaveInTriggerBlockEntity trigger) {
        if (!trigger.fired || trigger.countdown <= 0 || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        trigger.countdown--;
        trigger.setChanged();
        if (trigger.countdown > 0) {
            dust(serverLevel, pos);
            if (trigger.countdown % 10 == 0) {
                level.playSound(null, pos, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 0.6F, 0.7F);
            }
            return;
        }
        collapse(serverLevel, pos);
    }

    private static void dust(ServerLevel level, BlockPos pos) {
        RandomSource random = level.random;
        BlockPos ceiling = ceiling(level, pos.offset(random.nextInt(RADIUS * 2 + 1) - RADIUS, 0, random.nextInt(RADIUS * 2 + 1) - RADIUS));
        if (ceiling == null) {
            return;
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, level.getBlockState(ceiling)), ceiling.getX() + random.nextDouble(), ceiling.getY() - 0.05D, ceiling.getZ() + random.nextDouble(), 2, 0.2D, 0.0D, 0.2D, 0.0D);
    }

    private static void collapse(ServerLevel level, BlockPos pos) {
        RandomSource random = level.random;
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.6F, 0.6F);
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > RADIUS + 1 || random.nextInt(4) == 0) {
                    continue;
                }
                BlockPos ceiling = ceiling(level, pos.offset(dx, 0, dz));
                if (ceiling == null) {
                    continue;
                }
                BlockState rubble = random.nextInt(3) == 0 ? Blocks.GRAVEL.defaultBlockState() : ObjectRegistry.COBBLED_CALICHE.get().defaultBlockState();
                level.setBlock(ceiling, rubble, Block.UPDATE_ALL);
                FallingBlockEntity falling = FallingBlockEntity.fall(level, ceiling, rubble);
                falling.setHurtsEntities(2.0F, 20);
            }
        }
    }

    private static BlockPos ceiling(Level level, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < CEILING_SEARCH; i++) {
            cursor.move(0, 1, 0);
            BlockState state = level.getBlockState(cursor);
            if (state.isAir()) {
                continue;
            }
            if (level.getBlockEntity(cursor) != null || state.getDestroySpeed(level, cursor) < 0 || !state.isCollisionShapeFullBlock(level, cursor)) {
                return null;
            }
            return level.getBlockState(cursor.below()).isAir() ? cursor.immutable() : null;
        }
        return null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Fired", fired);
        tag.putInt("Countdown", countdown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fired = tag.getBoolean("Fired");
        countdown = tag.getInt("Countdown");
    }
}
