package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;

public class HarvestBellBlockEntity extends BlockEntity {
    public static final int SWING_TICKS = 125;
    private static final int RING_EVENT = 1;
    private static final long NOON = 6000L;
    private static final long MIDNIGHT = 18000L;

    private int swingTicks;

    public HarvestBellBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.HARVEST_BELL.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HarvestBellBlockEntity bell) {
        if (bell.swingTicks > 0) {
            bell.swingTicks--;
        }
        if (!level.isClientSide) {
            long time = level.getDayTime() % 24000L;
            if (time == NOON || time == MIDNIGHT) {
                bell.ring(level, pos);
            }
        }
    }

    public boolean ring(Level level, BlockPos pos) {
        if (swingTicks > SWING_TICKS / 4) {
            return false;
        }
        if (!level.isClientSide) {
            level.blockEvent(pos, getBlockState().getBlock(), RING_EVENT, 0);
            boolean second = level.random.nextBoolean();
            level.playSound(null, pos, second ? SoundEventRegistry.HARVEST_BELL_RING_2.get() : SoundEventRegistry.HARVEST_BELL_RING_1.get(), SoundSource.BLOCKS, 4.0F, 1.0F);
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        }
        return true;
    }

    public boolean triggerEvent(int id, int param) {
        if (id == RING_EVENT) {
            swingTicks = SWING_TICKS;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    public float getSwingAngle(float partialTick) {
        if (swingTicks <= 0) {
            return 0.0F;
        }
        float elapsed = SWING_TICKS - swingTicks + partialTick;
        float decay = Mth.clamp((swingTicks - partialTick) / SWING_TICKS, 0.0F, 1.0F);
        return Mth.sin(elapsed * 0.12F) * 22.0F * decay;
    }
}
