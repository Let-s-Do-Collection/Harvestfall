package net.satisfy.harvestfall.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public final class Bumps {
    public static final int INTERVAL = 2;
    private static final double MARGIN = 0.08;
    private static final double PLAYER_RANGE = 16.0;

    private Bumps() {
    }

    public static boolean shouldCheck(Level level, BlockPos pos) {
        return PlatformHelper.isBumpSwingingEnabled() && level.getGameTime() % INTERVAL == 0L && level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, PLAYER_RANGE);
    }

    public static @Nullable Entity touching(Level level, BlockPos pos, VoxelShape shape) {
        if (shape.isEmpty()) {
            return null;
        }
        AABB box = shape.bounds().move(pos).inflate(MARGIN);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box, entity -> !entity.isSpectator())) {
            for (AABB part : shape.toAabbs()) {
                if (part.move(pos).inflate(MARGIN).intersects(entity.getBoundingBox())) {
                    return entity;
                }
            }
        }
        return null;
    }
}
