package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class HumanoidPoses {
    private static final float[] ATTACK_TIMES = {0.0F, 0.25F, 0.38F, 0.45F, 0.55F, 0.75F};
    private static final float[] ATTACK_WAIST_Y = {0.0F, 20.0F, -55.0F, -60.0F, -45.0F, 0.0F};
    private static final float[] ATTACK_BODY_X = {0.0F, -5.0F, 12.0F, 12.0F, 8.0F, 0.0F};
    private static final float[] ATTACK_BODY_Z = {0.0F, 5.0F, -12.0F, -12.0F, -8.0F, 0.0F};
    private static final float[] ATTACK_HEAD_Y = {0.0F, -15.0F, 45.0F, 50.0F, 35.0F, 0.0F};
    private static final float[] ATTACK_RIGHT_ARM_X = {0.0F, -60.0F, -95.0F, -80.0F, -50.0F, 0.0F};
    private static final float[] ATTACK_RIGHT_ARM_Y = {0.0F, -40.0F, 55.0F, 70.0F, 50.0F, 0.0F};
    private static final float[] ATTACK_RIGHT_ARM_Z = {0.0F, 30.0F, 12.0F, 5.0F, 5.0F, 0.0F};
    private static final float[] ATTACK_LEFT_ARM_X = {0.0F, -20.0F, -10.0F, 0.0F, 0.0F, 0.0F};
    private static final float[] ATTACK_LEFT_ARM_Z = {0.0F, -20.0F, -65.0F, -60.0F, -40.0F, 0.0F};
    private static final float[] ATTACK_RIGHT_LEG_Y = {0.0F, 10.0F, 22.0F, 22.0F, 15.0F, 0.0F};
    private static final float[] ATTACK_LEFT_LEG_Y = {0.0F, -10.0F, -22.0F, -22.0F, -15.0F, 0.0F};
    private static final float[] ATTACK_LEFT_LEG_Z = {0.0F, 0.0F, -5.0F, -5.0F, -3.0F, 0.0F};

    private static final float[] CRITICAL_TIMES = {0.0F, 0.2F, 0.3F, 0.4F, 0.5F, 0.75F};
    private static final float[] CRITICAL_WAIST_X = {0.0F, -8.0F, -10.0F, 18.0F, 15.0F, 0.0F};
    private static final float[] CRITICAL_WAIST_Y = {0.0F, 30.0F, 35.0F, -10.0F, -15.0F, 0.0F};
    private static final float[] CRITICAL_WAIST_DROP = {0.0F, -0.5F, -1.0F, 1.5F, 1.2F, 0.0F};
    private static final float[] CRITICAL_HEAD_X = {0.0F, -15.0F, -20.0F, 10.0F, 8.0F, 0.0F};
    private static final float[] CRITICAL_HEAD_Y = {0.0F, -25.0F, -30.0F, 10.0F, 10.0F, 0.0F};
    private static final float[] CRITICAL_RIGHT_ARM_X = {0.0F, -150.0F, -165.0F, -40.0F, -35.0F, 0.0F};
    private static final float[] CRITICAL_RIGHT_ARM_Y = {0.0F, 20.0F, 25.0F, -10.0F, -10.0F, 0.0F};
    private static final float[] CRITICAL_RIGHT_ARM_Z = {0.0F, -20.0F, -25.0F, -10.0F, -5.0F, 0.0F};
    private static final float[] CRITICAL_LEFT_ARM_X = {0.0F, -70.0F, -80.0F, -20.0F, -15.0F, 0.0F};
    private static final float[] CRITICAL_LEFT_ARM_Y = {0.0F, -30.0F, -35.0F, 0.0F, 0.0F, 0.0F};
    private static final float[] CRITICAL_LEFT_ARM_Z = {0.0F, -10.0F, -10.0F, -30.0F, -25.0F, 0.0F};
    private static final float[] CRITICAL_RIGHT_LEG_X = {0.0F, 0.0F, 0.0F, -30.0F, -25.0F, 0.0F};
    private static final float[] CRITICAL_LEFT_LEG_X = {0.0F, 0.0F, 0.0F, 20.0F, 15.0F, 0.0F};

    private static final float[] RANGED_TIMES = {0.0F, 0.35F, 0.7F, 1.15F, 1.25F, 1.35F, 1.5F, 1.75F};
    private static final float[] RANGED_WAIST_X = {0.0F, -3.0F, -8.0F, -10.0F, -12.0F, 18.0F, 12.0F, 0.0F};
    private static final float[] RANGED_WAIST_Y = {0.0F, 25.0F, 50.0F, 50.0F, 40.0F, -15.0F, -10.0F, 0.0F};
    private static final float[] RANGED_WAIST_DROP = {0.0F, 0.3F, 1.0F, 1.0F, 1.2F, 4.0F, 3.0F, 0.0F};
    private static final float[] RANGED_HEAD_X = {0.0F, 8.0F, 18.0F, 18.0F, 15.0F, -14.0F, -8.0F, 0.0F};
    private static final float[] RANGED_HEAD_Y = {0.0F, -20.0F, -40.0F, -40.0F, -30.0F, 8.0F, 5.0F, 0.0F};
    private static final float[] RANGED_RIGHT_ARM_X = {0.0F, -60.0F, -140.0F, -144.0F, -160.0F, -64.0F, -40.0F, 0.0F};
    private static final float[] RANGED_RIGHT_ARM_Y = {0.0F, -10.0F, -20.0F, -21.0F, -45.0F, -15.0F, -10.0F, 0.0F};
    private static final float[] RANGED_RIGHT_ARM_Z = {0.0F, 10.0F, 20.0F, 21.0F, 20.0F, -15.0F, -10.0F, 0.0F};
    private static final float[] RANGED_LEFT_ARM_X = {0.0F, -50.0F, -135.0F, -140.0F, -148.0F, -71.0F, -40.0F, 0.0F};
    private static final float[] RANGED_LEFT_ARM_Y = {0.0F, 10.0F, 20.0F, 20.0F, 0.0F, 24.0F, 15.0F, 0.0F};
    private static final float[] RANGED_LEFT_ARM_Z = {0.0F, -5.0F, -13.0F, -13.0F, 0.0F, 8.0F, 5.0F, 0.0F};
    private static final float[] RANGED_LEFT_LEG_X = {0.0F, 3.0F, 6.0F, 6.0F, 10.0F, 21.0F, 15.0F, 0.0F};
    private static final float[] RANGED_LEFT_LEG_Y = {0.0F, -30.0F, -52.0F, -52.0F, -45.0F, -34.0F, -25.0F, 0.0F};
    private static final float[] RANGED_LEFT_LEG_Z = {0.0F, -4.0F, -8.0F, -8.0F, -7.0F, -5.0F, -3.0F, 0.0F};
    private static final float[] RANGED_RIGHT_LEG_Y = {0.0F, 18.0F, 32.0F, 32.0F, 28.0F, 20.0F, 12.0F, 0.0F};
    private static final float[] RANGED_RIGHT_LEG_Z = {0.0F, 8.0F, 15.0F, 15.0F, 12.0F, 9.0F, 5.0F, 0.0F};

    private static final float[] HORN_TIMES = {0.0F, 0.3F, 0.4F, 0.5F, 1.2F, 1.6F, 1.7F, 2.0F};
    private static final float[] HORN_WAIST_X = {0.0F, 3.0F, -6.0F, -10.0F, -13.0F, -12.0F, -6.0F, 0.0F};
    private static final float[] HORN_WAIST_DROP = {0.0F, 0.4F, -0.3F, -0.5F, -0.6F, -0.5F, -0.2F, 0.0F};
    private static final float[] HORN_HEAD_X = {0.0F, 10.0F, -15.0F, -30.0F, -38.0F, -35.0F, -15.0F, 0.0F};
    private static final float[] HORN_RIGHT_ARM_X = {0.0F, -110.0F, -125.0F, -130.0F, -135.0F, -130.0F, -90.0F, 0.0F};
    private static final float[] HORN_RIGHT_ARM_Y = {0.0F, -30.0F, -38.0F, -40.0F, -40.0F, -40.0F, -20.0F, 0.0F};
    private static final float[] HORN_LEFT_ARM_X = {0.0F, -30.0F, -25.0F, -20.0F, -25.0F, -25.0F, -10.0F, 0.0F};
    private static final float[] HORN_LEFT_ARM_Z = {0.0F, -25.0F, -35.0F, -45.0F, -50.0F, -50.0F, -20.0F, 0.0F};
    private static final float[] HORN_RIGHT_LEG_X = {0.0F, 5.0F, 5.0F, 5.0F, 5.0F, 5.0F, 3.0F, 0.0F};
    private static final float[] HORN_RIGHT_LEG_Z = {0.0F, 6.0F, 6.0F, 6.0F, 6.0F, 6.0F, 3.0F, 0.0F};
    private static final float[] HORN_LEFT_LEG_X = {0.0F, -8.0F, -8.0F, -8.0F, -8.0F, -8.0F, -4.0F, 0.0F};
    private static final float[] HORN_LEFT_LEG_Z = {0.0F, -6.0F, -6.0F, -6.0F, -6.0F, -6.0F, -3.0F, 0.0F};

    private HumanoidPoses() {
    }

    public static void horn(float t, float ageInTicks, ModelPart waist, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (t < 0.0F) {
            return;
        }
        Pose.rotate(waist, t, HORN_TIMES, HORN_WAIST_X, null, null);
        Pose.move(waist, t, HORN_TIMES, null, HORN_WAIST_DROP, null);
        Pose.rotate(head, t, HORN_TIMES, HORN_HEAD_X, null, null);
        Pose.rotate(rightArm, t, HORN_TIMES, HORN_RIGHT_ARM_X, HORN_RIGHT_ARM_Y, null);
        Pose.rotate(leftArm, t, HORN_TIMES, HORN_LEFT_ARM_X, null, HORN_LEFT_ARM_Z);
        Pose.rotate(rightLeg, t, HORN_TIMES, HORN_RIGHT_LEG_X, null, HORN_RIGHT_LEG_Z);
        Pose.rotate(leftLeg, t, HORN_TIMES, HORN_LEFT_LEG_X, null, HORN_LEFT_LEG_Z);
        float effort = Pose.span(t, 0.4F, 0.5F) * (1.0F - Pose.span(t, 1.5F, 1.7F));
        head.zRot += Mth.sin(ageInTicks * 3.0F) * 0.03F * effort;
        rightArm.zRot += Mth.sin(ageInTicks * 2.6F) * 0.03F * effort;
    }

    public static void idle(float ageInTicks, float weight, ModelPart waist, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (weight <= 0.0F) {
            return;
        }
        float breath = Mth.sin(ageInTicks * Mth.TWO_PI / 40.0F);
        leftLeg.yRot -= 15.0F * Mth.DEG_TO_RAD * weight;
        rightLeg.yRot += 8.0F * Mth.DEG_TO_RAD * weight;
        leftLeg.x += 0.5F * weight;
        rightLeg.z -= 0.6F * weight;
        rightArm.zRot += (0.06F + 0.03F * breath) * weight;
        leftArm.zRot -= (0.06F + 0.03F * breath) * weight;
        body.xRot += 0.015F * breath * weight;
        waist.y += 0.2F * breath * weight;
        waist.zRot += Mth.sin(ageInTicks * 0.02F) * 0.03F * weight;
        head.yRot += Mth.sin(ageInTicks * 0.031F) * Mth.sin(ageInTicks * 0.013F) * 0.35F * weight;
    }

    public static void feint(float amount, ModelPart waist, ModelPart head, ModelPart rightArm, ModelPart leftArm) {
        if (amount <= 0.0F) {
            return;
        }
        waist.yRot += 0.45F * amount;
        head.yRot -= 0.3F * amount;
        rightArm.xRot -= 1.7F * amount;
        rightArm.yRot += 0.5F * amount;
        leftArm.zRot -= 0.4F * amount;
    }

    public static void attack(float t, ModelPart waist, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (t < 0.0F) {
            return;
        }
        Pose.rotate(waist, t, ATTACK_TIMES, null, ATTACK_WAIST_Y, null);
        Pose.rotate(body, t, ATTACK_TIMES, ATTACK_BODY_X, null, ATTACK_BODY_Z);
        Pose.rotate(head, t, ATTACK_TIMES, null, ATTACK_HEAD_Y, null);
        Pose.rotate(rightArm, t, ATTACK_TIMES, ATTACK_RIGHT_ARM_X, ATTACK_RIGHT_ARM_Y, ATTACK_RIGHT_ARM_Z);
        Pose.rotate(leftArm, t, ATTACK_TIMES, ATTACK_LEFT_ARM_X, null, ATTACK_LEFT_ARM_Z);
        Pose.rotate(rightLeg, t, ATTACK_TIMES, null, ATTACK_RIGHT_LEG_Y, null);
        Pose.rotate(leftLeg, t, ATTACK_TIMES, null, ATTACK_LEFT_LEG_Y, ATTACK_LEFT_LEG_Z);
    }

    public static void critical(float t, ModelPart waist, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (t < 0.0F) {
            return;
        }
        Pose.rotate(waist, t, CRITICAL_TIMES, CRITICAL_WAIST_X, CRITICAL_WAIST_Y, null);
        Pose.move(waist, t, CRITICAL_TIMES, null, CRITICAL_WAIST_DROP, null);
        Pose.rotate(head, t, CRITICAL_TIMES, CRITICAL_HEAD_X, CRITICAL_HEAD_Y, null);
        Pose.rotate(rightArm, t, CRITICAL_TIMES, CRITICAL_RIGHT_ARM_X, CRITICAL_RIGHT_ARM_Y, CRITICAL_RIGHT_ARM_Z);
        Pose.rotate(leftArm, t, CRITICAL_TIMES, CRITICAL_LEFT_ARM_X, CRITICAL_LEFT_ARM_Y, CRITICAL_LEFT_ARM_Z);
        Pose.rotate(rightLeg, t, CRITICAL_TIMES, CRITICAL_RIGHT_LEG_X, null, null);
        Pose.rotate(leftLeg, t, CRITICAL_TIMES, CRITICAL_LEFT_LEG_X, null, null);
    }

    public static void ranged(float t, ModelPart waist, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (t < 0.0F) {
            return;
        }
        Pose.rotate(waist, t, RANGED_TIMES, RANGED_WAIST_X, RANGED_WAIST_Y, null);
        Pose.move(waist, t, RANGED_TIMES, null, RANGED_WAIST_DROP, null);
        Pose.rotate(head, t, RANGED_TIMES, RANGED_HEAD_X, RANGED_HEAD_Y, null);
        Pose.rotate(rightArm, t, RANGED_TIMES, RANGED_RIGHT_ARM_X, RANGED_RIGHT_ARM_Y, RANGED_RIGHT_ARM_Z);
        Pose.rotate(leftArm, t, RANGED_TIMES, RANGED_LEFT_ARM_X, RANGED_LEFT_ARM_Y, RANGED_LEFT_ARM_Z);
        Pose.rotate(leftLeg, t, RANGED_TIMES, RANGED_LEFT_LEG_X, RANGED_LEFT_LEG_Y, RANGED_LEFT_LEG_Z);
        Pose.rotate(rightLeg, t, RANGED_TIMES, null, RANGED_RIGHT_LEG_Y, RANGED_RIGHT_LEG_Z);
    }
}
