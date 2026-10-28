package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.Map;
import java.util.WeakHashMap;

@Environment(EnvType.CLIENT)
public final class Motion {
    private static final Map<LivingEntity, Motion> TRACKED = new WeakHashMap<>();
    private static final float HEADING_RATE = 0.35F;
    private static final float TURN_RATE = 0.25F;
    private static final float FIGHT_RATE = 0.15F;

    private float time = Float.NaN;
    private float heading;
    private float turn;
    private float fight;

    private Motion() {
    }

    public static Motion of(LivingEntity entity, float ageInTicks) {
        Motion motion = TRACKED.computeIfAbsent(entity, key -> new Motion());
        motion.update(entity, ageInTicks);
        return motion;
    }

    private void update(LivingEntity entity, float ageInTicks) {
        boolean fighting = entity instanceof Mob mob && mob.isAggressive();
        float turnTarget = Mth.wrapDegrees(entity.yBodyRot - entity.yBodyRotO);
        if (Float.isNaN(this.time)) {
            this.time = ageInTicks;
            this.turn = turnTarget;
            this.fight = fighting ? 1.0F : 0.0F;
            this.heading = targetHeading(entity, 0.0F);
            return;
        }
        float dt = Mth.clamp(ageInTicks - this.time, 0.0F, 5.0F);
        this.time = ageInTicks;
        if (dt <= 0.0F) {
            return;
        }
        float target = targetHeading(entity, this.heading);
        this.heading += Mth.wrapDegrees((target - this.heading) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * blend(HEADING_RATE, dt);
        this.turn += (turnTarget - this.turn) * blend(TURN_RATE, dt);
        this.fight += ((fighting ? 1.0F : 0.0F) - this.fight) * blend(FIGHT_RATE, dt);
    }

    private static float blend(float rate, float dt) {
        return 1.0F - (float) Math.pow(1.0F - rate, dt);
    }

    private static float targetHeading(LivingEntity entity, float fallback) {
        double dx = entity.getX() - entity.xo;
        double dz = entity.getZ() - entity.zo;
        if (dx * dx + dz * dz < 1.0E-5D) {
            return fallback;
        }
        float move = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        return Mth.wrapDegrees(move - entity.yBodyRot) * Mth.DEG_TO_RAD;
    }

    public float forward() {
        return Mth.cos(this.heading);
    }

    public float side() {
        return Mth.sin(this.heading);
    }

    public float turn() {
        return this.turn;
    }

    public float calm() {
        return 1.0F - this.fight;
    }
}
