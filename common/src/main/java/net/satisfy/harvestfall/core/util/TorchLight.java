package net.satisfy.harvestfall.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.entity.SignalFlare;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public final class TorchLight {
    private static final double CARRY_RANGE = 1.5D;

    private TorchLight() {
    }

    public static boolean isCarrying(LivingEntity entity) {
        return entity.isAlive() && (entity.getMainHandItem().is(ObjectRegistry.RAIDER_TORCH.get()) || entity.getOffhandItem().is(ObjectRegistry.RAIDER_TORCH.get()));
    }

    public static void carry(LivingEntity entity) {
        Level level = entity.level();
        if (level.isClientSide() || entity.isSpectator() || !isCarrying(entity)) {
            return;
        }
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
        BlockState state = level.getBlockState(pos);
        if (state.isAir() && !state.is(ObjectRegistry.TORCH_LIGHT.get())) {
            level.setBlock(pos, ObjectRegistry.TORCH_LIGHT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public static boolean isCarriedAt(Level level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(CARRY_RANGE);
        return !level.getEntities((Entity) null, area, entity -> entity instanceof LivingEntity living ? isCarrying(living) : entity instanceof SignalFlare flare && flare.isBurst()).isEmpty();
    }
}
