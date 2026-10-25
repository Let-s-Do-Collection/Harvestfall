package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.core.entity.Cinderraider;

@Environment(EnvType.CLIENT)
public final class CinderraiderPoses {
    private static final float[] CAST_TIMES = {0.0F, 8.0F, 18.0F, 22.0F, Cinderraider.CAST_RELEASE_TICK, 27.0F, Cinderraider.CAST_LENGTH};
    private static final float[] CAST_ARM_X = {0.0F, -0.3F, -0.5F, -2.7F, -1.5F, -1.4F, 0.0F};
    private static final float[] CAST_ARM_Y = {0.0F, 0.0F, 0.0F, 0.0F, -0.15F, -0.15F, 0.0F};
    private static final float[] CAST_ARM_Z = {0.0F, 1.2F, 2.2F, 0.35F, 0.1F, 0.1F, 0.0F};
    private static final float[] CAST_LEAN = {0.0F, -0.08F, -0.18F, -0.22F, 0.25F, 0.18F, 0.0F};
    private static final float[] CAST_RISE = {0.0F, -0.4F, -0.8F, -1.2F, 0.6F, 0.4F, 0.0F};
    private static final float[] CAST_SHIFT = {0.0F, 0.3F, 0.6F, 0.8F, -1.2F, -0.8F, 0.0F};
    private static final float[] CAST_HEAD = {0.0F, -0.15F, -0.3F, -0.45F, 0.1F, 0.05F, 0.0F};
    private static final float[] CAST_FRONT_LEG = {0.0F, 0.05F, 0.1F, 0.15F, -0.45F, -0.3F, 0.0F};
    private static final float[] CAST_BACK_LEG = {0.0F, 0.05F, 0.1F, 0.15F, 0.4F, 0.25F, 0.0F};
    private static final float[] CAST_BRACE = {0.0F, 0.06F, 0.1F, 0.1F, 0.06F, 0.04F, 0.0F};

    private static final float[] HEAL_TIMES = {0.0F, 10.0F, 22.0F, Cinderraider.CAST_RELEASE_TICK, 28.0F, Cinderraider.CAST_LENGTH};
    private static final float[] HEAL_ARM_X = {0.0F, -2.4F, -2.7F, -2.5F, -2.2F, 0.0F};
    private static final float[] HEAL_ARM_Z = {0.0F, 0.5F, 0.35F, 1.3F, 1.1F, 0.0F};
    private static final float[] HEAL_LEAN = {0.0F, -0.1F, -0.15F, -0.05F, 0.0F, 0.0F};
    private static final float[] HEAL_RISE = {0.0F, -0.5F, -1.0F, -1.4F, -0.8F, 0.0F};
    private static final float[] HEAL_HEAD = {0.0F, -0.35F, -0.5F, -0.4F, -0.2F, 0.0F};

    private static final float[] RING_TIMES = {0.0F, 5.0F, 8.0F, Cinderraider.RING_IMPACT_TICK, 13.0F, Cinderraider.RING_LENGTH};
    private static final float[] RING_ARM_X = {0.0F, -2.9F, -3.0F, -0.35F, -0.3F, 0.0F};
    private static final float[] RING_ARM_Z = {0.0F, 0.3F, 0.2F, 0.45F, 0.4F, 0.0F};
    private static final float[] RING_LEAN = {0.0F, -0.2F, -0.1F, 0.45F, 0.4F, 0.0F};
    private static final float[] RING_RISE = {0.0F, 0.8F, -2.2F, 3.0F, 2.6F, 0.0F};
    private static final float[] RING_SHIFT = {0.0F, 0.8F, 0.5F, -1.5F, -1.2F, 0.0F};
    private static final float[] RING_HEAD = {0.0F, -0.35F, -0.2F, 0.25F, 0.2F, 0.0F};
    private static final float[] RING_FRONT_LEG = {0.0F, 0.1F, -0.1F, -0.6F, -0.5F, 0.0F};
    private static final float[] RING_BACK_LEG = {0.0F, 0.1F, -0.1F, 0.45F, 0.4F, 0.0F};
    private static final float[] RING_BRACE = {0.0F, 0.05F, 0.0F, 0.2F, 0.18F, 0.0F};

    private CinderraiderPoses() {
    }

    public static void cast(float t, float headPitch, float netHeadYaw, ModelPart waist, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float armX = keys(t, CAST_TIMES, CAST_ARM_X);
        float armY = keys(t, CAST_TIMES, CAST_ARM_Y);
        float armZ = keys(t, CAST_TIMES, CAST_ARM_Z);
        float aim = span(t, 22.0F, Cinderraider.CAST_RELEASE_TICK) * (1.0F - span(t, 27.0F, Cinderraider.CAST_LENGTH));
        float pitch = headPitch * Mth.DEG_TO_RAD * aim;
        float yaw = netHeadYaw * Mth.DEG_TO_RAD * 0.5F * aim;
        arms(rightArm, leftArm, armX + pitch, armY, armZ);
        rightArm.yRot += yaw;
        leftArm.yRot += yaw;

        float hover = span(t, 18.0F, 22.0F) * (1.0F - span(t, 22.0F, Cinderraider.CAST_RELEASE_TICK));
        waist.xRot += keys(t, CAST_TIMES, CAST_LEAN);
        waist.y += keys(t, CAST_TIMES, CAST_RISE) + Mth.sin(t * 0.8F) * 0.3F * hover;
        waist.z += keys(t, CAST_TIMES, CAST_SHIFT);
        head.xRot += keys(t, CAST_TIMES, CAST_HEAD);
        rightLeg.xRot += keys(t, CAST_TIMES, CAST_FRONT_LEG);
        leftLeg.xRot += keys(t, CAST_TIMES, CAST_BACK_LEG);
        float brace = keys(t, CAST_TIMES, CAST_BRACE);
        rightLeg.zRot += brace;
        leftLeg.zRot -= brace;
    }

    public static void heal(float t, ModelPart waist, ModelPart head, ModelPart rightArm, ModelPart leftArm) {
        float bob = span(t, 0.0F, 10.0F) * (1.0F - span(t, 28.0F, Cinderraider.CAST_LENGTH));
        arms(rightArm, leftArm, keys(t, HEAL_TIMES, HEAL_ARM_X) + Mth.sin(t * 0.3F) * 0.05F * bob, 0.0F, keys(t, HEAL_TIMES, HEAL_ARM_Z));
        waist.xRot += keys(t, HEAL_TIMES, HEAL_LEAN);
        waist.y += keys(t, HEAL_TIMES, HEAL_RISE) + Mth.sin(t * 0.3F) * 0.3F * bob;
        head.xRot += keys(t, HEAL_TIMES, HEAL_HEAD);
    }

    public static void ring(float t, ModelPart waist, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        arms(rightArm, leftArm, keys(t, RING_TIMES, RING_ARM_X), 0.0F, keys(t, RING_TIMES, RING_ARM_Z));
        waist.xRot += keys(t, RING_TIMES, RING_LEAN);
        waist.y += keys(t, RING_TIMES, RING_RISE);
        waist.z += keys(t, RING_TIMES, RING_SHIFT);
        head.xRot += keys(t, RING_TIMES, RING_HEAD);
        rightLeg.xRot += keys(t, RING_TIMES, RING_FRONT_LEG);
        leftLeg.xRot += keys(t, RING_TIMES, RING_BACK_LEG);
        float brace = keys(t, RING_TIMES, RING_BRACE);
        rightLeg.zRot += brace;
        leftLeg.zRot -= brace;
        float quake = span(t, Cinderraider.RING_IMPACT_TICK - 0.5F, Cinderraider.RING_IMPACT_TICK) * (1.0F - span(t, Cinderraider.RING_IMPACT_TICK, 13.0F));
        body.zRot += Mth.sin(t * 5.0F) * 0.05F * quake;
    }

    private static void arms(ModelPart rightArm, ModelPart leftArm, float x, float y, float z) {
        rightArm.xRot += x;
        rightArm.yRot += y;
        rightArm.zRot += z;
        leftArm.xRot += x;
        leftArm.yRot -= y;
        leftArm.zRot -= z;
    }

    private static float keys(float t, float[] times, float[] values) {
        if (t <= times[0]) {
            return values[0];
        }
        for (int i = 1; i < times.length; i++) {
            if (t <= times[i]) {
                return Mth.lerp(span(t, times[i - 1], times[i]), values[i - 1], values[i]);
            }
        }
        return values[values.length - 1];
    }

    private static float span(float t, float from, float to) {
        float x = Mth.clamp((t - from) / (to - from), 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }
}
