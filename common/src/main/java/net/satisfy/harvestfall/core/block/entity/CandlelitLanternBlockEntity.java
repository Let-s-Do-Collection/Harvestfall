package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.util.Bumps;

public class CandlelitLanternBlockEntity extends BlockEntity {
    private static final float STIFFNESS = 0.04F;
    private static final float DAMPING = 0.95F;
    private static final float IMPULSE = 4.0F;
    private static final float MAX_ANGLE = 30.0F;

    private final float phase;
    private boolean touched;
    private float angleX;
    private float angleZ;
    private float prevAngleX;
    private float prevAngleZ;
    private float velocityX;
    private float velocityZ;

    public CandlelitLanternBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.CANDLELIT_LANTERN.get(), pos, state);
        this.phase = (Mth.getSeed(pos) & 0xFFFFL) / 64.0F;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CandlelitLanternBlockEntity lantern) {
        if (Bumps.shouldCheck(level, pos)) {
            Entity entity = Bumps.touching(level, pos, state.getShape(level, pos));
            if (entity != null && !lantern.touched) {
                Vec3 motion = entity.getDeltaMovement();
                double dx = motion.x;
                double dz = motion.z;
                if (dx * dx + dz * dz < 1.0E-4) {
                    dx = pos.getX() + 0.5D - entity.getX();
                    dz = pos.getZ() + 0.5D - entity.getZ();
                }
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length > 1.0E-4) {
                    lantern.velocityX += (float) (dz / length) * IMPULSE;
                    lantern.velocityZ -= (float) (dx / length) * IMPULSE;
                }
            }
            lantern.touched = entity != null;
        }
        lantern.prevAngleX = lantern.angleX;
        lantern.prevAngleZ = lantern.angleZ;
        if (lantern.angleX == 0.0F && lantern.angleZ == 0.0F && lantern.velocityX == 0.0F && lantern.velocityZ == 0.0F) {
            return;
        }
        lantern.velocityX = (lantern.velocityX - lantern.angleX * STIFFNESS) * DAMPING;
        lantern.velocityZ = (lantern.velocityZ - lantern.angleZ * STIFFNESS) * DAMPING;
        lantern.angleX = Mth.clamp(lantern.angleX + lantern.velocityX, -MAX_ANGLE, MAX_ANGLE);
        lantern.angleZ = Mth.clamp(lantern.angleZ + lantern.velocityZ, -MAX_ANGLE, MAX_ANGLE);
        if (Math.abs(lantern.angleX) + Math.abs(lantern.angleZ) + Math.abs(lantern.velocityX) + Math.abs(lantern.velocityZ) < 0.01F) {
            lantern.angleX = 0.0F;
            lantern.angleZ = 0.0F;
            lantern.velocityX = 0.0F;
            lantern.velocityZ = 0.0F;
        }
    }

    public float getPhase() {
        return phase;
    }

    public float getAngleX(float partialTick) {
        return Mth.lerp(partialTick, prevAngleX, angleX);
    }

    public float getAngleZ(float partialTick) {
        return Mth.lerp(partialTick, prevAngleZ, angleZ);
    }
}
