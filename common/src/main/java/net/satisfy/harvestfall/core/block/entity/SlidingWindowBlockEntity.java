package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WindowBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class SlidingWindowBlockEntity extends BlockEntity {
    private static final float SPEED = 0.06F;

    private float slide = Float.NaN;
    private float previousSlide;
    private long toggledAt;

    public SlidingWindowBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SLIDING_WINDOW.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, SlidingWindowBlockEntity window) {
        float target = state.getValue(WindowBlock.OPEN) ? 1.0F : 0.0F;
        if (Float.isNaN(window.slide)) {
            window.slide = state.getValue(WindowBlock.SLIDING) ? 1.0F - target : target;
        }
        window.previousSlide = window.slide;
        window.slide = Mth.approach(window.slide, target, SPEED);
        if (window.previousSlide != window.slide && window.slide == target) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, target == 0.0F ? SoundEvents.GLASS_HIT : SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.3F, 1.3F + level.getRandom().nextFloat() * 0.2F, false);
        }
    }

    public void markToggled(long time) {
        toggledAt = time;
    }

    public long getToggledAt() {
        return toggledAt;
    }

    public float getSlide(float partialTick) {
        if (Float.isNaN(slide)) {
            BlockState state = getBlockState();
            boolean open = state.getValue(WindowBlock.OPEN);
            return open != state.getValue(WindowBlock.SLIDING) ? 1.0F : 0.0F;
        }
        float t = Mth.lerp(partialTick, previousSlide, slide);
        return t * t * (3.0F - 2.0F * t);
    }
}
