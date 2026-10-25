package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.SlidingGlassDoorBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class SlidingGlassDoorBlockEntity extends BlockEntity {
    private static final float SPEED = 0.08F;
    private float progress = -1.0F;
    private float lastProgress;

    public SlidingGlassDoorBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SLIDING_GLASS_DOOR.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, SlidingGlassDoorBlockEntity door) {
        float target = state.getValue(SlidingGlassDoorBlock.OPEN) ? 1.0F : 0.0F;
        if (door.progress < 0.0F) {
            door.progress = target;
        }
        door.lastProgress = door.progress;
        door.progress = Mth.approach(door.progress, target, SPEED);
    }

    public float getProgress(float partialTick) {
        if (progress < 0.0F) {
            return getBlockState().getValue(SlidingGlassDoorBlock.OPEN) ? 1.0F : 0.0F;
        }
        float t = Mth.lerp(partialTick, lastProgress, progress);
        return t * t * (3.0F - 2.0F * t);
    }
}
