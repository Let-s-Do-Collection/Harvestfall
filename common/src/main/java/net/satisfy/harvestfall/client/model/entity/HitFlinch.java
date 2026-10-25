package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class HitFlinch {
    private HitFlinch() {
    }

    public static void apply(LivingEntity entity, float partialTick, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm) {
        if (entity.hurtTime <= 0 || entity.hurtDuration <= 0 || entity.isDeadOrDying()) {
            return;
        }
        float flinch = Mth.sin(Mth.clamp((entity.hurtTime - partialTick) / entity.hurtDuration, 0.0F, 1.0F) * Mth.PI);
        float front = 1.0F;
        float side = 0.0F;
        DamageSource source = entity.getLastDamageSource();
        Vec3 from = source == null ? null : source.getSourcePosition();
        if (from != null) {
            double dx = from.x - entity.getX();
            double dz = from.z - entity.getZ();
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length > 1.0E-4D) {
                float yaw = entity.yBodyRot * Mth.DEG_TO_RAD;
                front = (float) ((-Mth.sin(yaw) * dx + Mth.cos(yaw) * dz) / length);
                side = (float) ((-Mth.cos(yaw) * dx - Mth.sin(yaw) * dz) / length);
            }
        }
        body.xRot -= front * flinch * 0.3F;
        body.zRot += side * flinch * 0.25F;
        head.xRot -= flinch * 0.2F;
        rightArm.zRot += flinch * 0.3F;
        leftArm.zRot -= flinch * 0.3F;
    }
}
