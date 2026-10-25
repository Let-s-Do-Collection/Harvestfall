package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.SlidingBarnDoorBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class SlidingBarnDoorBlockEntity extends BlockEntity {
    private static final float SPEED = 0.06F;
    private static final float SWING_SPRING = 0.12F;
    private static final float SWING_DAMPING = 0.88F;
    private static final float ARRIVE_KICK = 1.6F;
    private static final float START_KICK = 0.7F;
    private float progress = -1.0F;
    private float lastProgress;
    private float swing;
    private float prevSwing;
    private float swingVelocity;

    public SlidingBarnDoorBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SLIDING_BARN_DOOR.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, SlidingBarnDoorBlockEntity door) {
        float target = state.getValue(SlidingBarnDoorBlock.OPEN) ? 1.0F : 0.0F;
        if (door.progress < 0.0F) {
            door.progress = target;
        }
        door.lastProgress = door.progress;
        door.progress = Mth.approach(door.progress, target, SPEED);
        float direction = target > 0.5F ? 1.0F : -1.0F;
        boolean wasMoving = door.lastProgress != door.progress;
        if (wasMoving && door.lastProgress == 1.0F - target) {
            door.swingVelocity -= direction * START_KICK;
        }
        if (wasMoving && door.progress == target) {
            door.swingVelocity += direction * ARRIVE_KICK;
        }
        door.prevSwing = door.swing;
        door.swingVelocity = (door.swingVelocity - door.swing * SWING_SPRING) * SWING_DAMPING;
        door.swing += door.swingVelocity;
    }

    public float getSwing(float partialTick) {
        return Mth.lerp(partialTick, prevSwing, swing);
    }

    public float getProgress(float partialTick) {
        if (progress < 0.0F) {
            return getBlockState().getValue(SlidingBarnDoorBlock.OPEN) ? 1.0F : 0.0F;
        }
        float t = Mth.lerp(partialTick, lastProgress, progress);
        return t * t * (3.0F - 2.0F * t);
    }
}
