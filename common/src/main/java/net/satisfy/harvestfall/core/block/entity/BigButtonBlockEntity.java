package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.BigButtonBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class BigButtonBlockEntity extends BlockEntity {
    private static final float PRESS_SPEED = 0.35F;
    private static final float RELEASE_SPEED = 0.12F;

    private float press = -1.0F;
    private float previousPress;

    public BigButtonBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.BIG_BUTTON.get(), pos, state);
    }

    public void clientTick(BlockState state) {
        float target = state.getValue(BigButtonBlock.POWERED) ? 1.0F : 0.0F;
        if (press < 0.0F) {
            press = target;
        }
        previousPress = press;
        float speed = target > press ? PRESS_SPEED : RELEASE_SPEED;
        press = Mth.clamp(press + Math.signum(target - press) * Math.min(speed, Math.abs(target - press)), 0.0F, 1.0F);
    }

    public float getPress(float partialTick) {
        if (press < 0.0F) {
            return getBlockState().getValue(BigButtonBlock.POWERED) ? 1.0F : 0.0F;
        }
        return Mth.lerp(partialTick, previousPress, press);
    }
}
