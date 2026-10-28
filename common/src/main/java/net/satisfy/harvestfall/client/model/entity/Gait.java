package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class Gait {
    private static final float LENGTH = 1.2422F;

    private Gait() {
    }

    public static float phase(float limbSwing, float scaleFactor) {
        float time = limbSwing * scaleFactor * 0.05F;
        return (time % LENGTH) / LENGTH;
    }

    public static float weight(float limbSwingAmount) {
        return Math.min(limbSwingAmount * 2.0F, 1.0F);
    }

    public static void walk(float limbSwing, float limbSwingAmount, float scaleFactor, Motion motion, ModelPart waist, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float weight = weight(limbSwingAmount);
        if (weight <= 0.0F) {
            return;
        }
        float phase = phase(limbSwing, scaleFactor) * Mth.TWO_PI;
        float swing = Mth.cos(phase);
        float side = Mth.sin(phase);
        float stride = swing * motion.forward();
        float sideways = motion.side();
        float arms = 1.0F - 0.6F * Math.abs(sideways);

        waist.xRot += 5.0F * Mth.DEG_TO_RAD * weight * Math.max(0.0F, motion.forward());
        waist.yRot += 4.9F * Mth.DEG_TO_RAD * stride * weight;
        waist.zRot += 0.9F * Mth.DEG_TO_RAD * swing * weight;
        waist.y += (0.67F + 0.49F * Mth.cos(phase * 2.0F)) * weight;
        waist.z -= 0.9F * weight;

        head.xRot -= 2.5F * Mth.DEG_TO_RAD * weight;
        head.yRot -= 5.0F * Mth.DEG_TO_RAD * stride * weight;

        leftLeg.xRot += (-2.4F - 19.9F * stride) * Mth.DEG_TO_RAD * weight;
        rightLeg.xRot += (-2.4F + 19.9F * stride) * Mth.DEG_TO_RAD * weight;
        leftLeg.yRot -= 6.0F * Mth.DEG_TO_RAD * (1.0F - stride) * weight;
        rightLeg.yRot += 6.0F * Mth.DEG_TO_RAD * (1.0F + stride) * weight;
        leftLeg.zRot += 16.0F * Mth.DEG_TO_RAD * sideways * (1.0F + swing) * 0.5F * weight;
        rightLeg.zRot += 16.0F * Mth.DEG_TO_RAD * sideways * (1.0F - swing) * 0.5F * weight;
        leftLeg.y -= (1.06F + 0.46F * swing) * weight;
        rightLeg.y -= (1.06F - 0.46F * swing) * weight;
        leftLeg.z += (-0.32F - 1.21F * stride) * weight;
        rightLeg.z += (-0.32F + 1.21F * stride) * weight;

        rightArm.xRot += (-7.0F + (-21.0F * swing - 3.0F * side) * arms) * Mth.DEG_TO_RAD * weight;
        leftArm.xRot += (-7.0F + (21.0F * swing + 3.0F * side) * arms) * Mth.DEG_TO_RAD * weight;
        rightArm.yRot += (9.0F - 5.0F * swing * arms) * Mth.DEG_TO_RAD * weight;
        leftArm.yRot -= (9.0F + 5.0F * swing * arms) * Mth.DEG_TO_RAD * weight;
        rightArm.zRot += 11.0F * Mth.DEG_TO_RAD * weight;
        leftArm.zRot -= 11.0F * Mth.DEG_TO_RAD * weight;
    }

    public static void lean(float amount, ModelPart body, ModelPart rightLeg, ModelPart leftLeg) {
        body.xRot += amount;
        body.z += 12.0F * Mth.sin(amount);
        rightLeg.xRot -= amount;
        leftLeg.xRot -= amount;
    }

    public static void run(float limbSwing, float limbSwingAmount, float scaleFactor, Motion motion, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float run = Mth.clamp((limbSwingAmount - 0.45F) / 0.4F, 0.0F, 1.0F);
        if (run <= 0.0F) {
            return;
        }
        float swing = Mth.cos(phase(limbSwing, scaleFactor) * Mth.TWO_PI) * run;
        float arms = 1.0F - 0.6F * Math.abs(motion.side());
        rightArm.xRot -= swing * 0.6F * arms;
        leftArm.xRot += swing * 0.6F * arms;
        rightLeg.xRot += swing * 0.35F * motion.forward();
        leftLeg.xRot -= swing * 0.35F * motion.forward();
        lean(0.22F * run * Math.max(0.0F, motion.forward()), body, rightLeg, leftLeg);
    }

    public static void turn(Motion motion, float limbSwingAmount, ModelPart body) {
        body.zRot -= Mth.clamp(motion.turn() * 0.02F, -0.15F, 0.15F) * weight(limbSwingAmount);
    }

    public static void heavy(float limbSwing, float limbSwingAmount, float scaleFactor, ModelPart waist, ModelPart body, ModelPart rightArm, ModelPart leftArm) {
        float weight = weight(limbSwingAmount);
        if (weight <= 0.0F) {
            return;
        }
        float phase = phase(limbSwing, scaleFactor) * Mth.TWO_PI;
        waist.y += 0.8F * weight * Math.max(0.0F, Mth.cos(phase * 2.0F));
        body.zRot += 0.05F * weight * Mth.sin(phase);
        float damp = Mth.lerp(weight, 1.0F, 0.6F);
        rightArm.xRot *= damp;
        leftArm.xRot *= damp;
    }

    public static void sneak(float amount, float limbSwing, float limbSwingAmount, float ageInTicks, ModelPart waist, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (amount <= 0.01F) {
            return;
        }
        float moving = weight(limbSwingAmount);
        float phase = phase(limbSwing, 1.6F) * Mth.TWO_PI;
        float step = Mth.cos(phase) * moving;
        float sway = Mth.sin(phase) * moving;
        float still = 1.0F - moving;

        waist.y += amount * (1.0F + 0.5F * Math.abs(sway));
        lean(0.45F * amount, body, rightLeg, leftLeg);
        body.xRot += amount * Mth.sin(ageInTicks * 0.1F) * 0.02F * still;
        body.zRot += amount * sway * 0.06F;

        head.xRot -= 0.35F * amount;
        head.yRot += amount * Mth.sin(ageInTicks * 0.04F) * 0.5F * still;

        rightArm.xRot = Mth.lerp(amount, rightArm.xRot, -0.7F + sway * 0.1F);
        rightArm.yRot = Mth.lerp(amount, rightArm.yRot, -0.2F);
        rightArm.zRot = Mth.lerp(amount, rightArm.zRot, 0.1F);
        leftArm.xRot = Mth.lerp(amount, leftArm.xRot, -0.9F - sway * 0.1F);
        leftArm.yRot = Mth.lerp(amount, leftArm.yRot, 0.4F);
        leftArm.zRot = Mth.lerp(amount, leftArm.zRot, -0.1F);

        rightLeg.xRot += amount * step * 0.5F;
        leftLeg.xRot -= amount * step * 0.5F;
    }

    public static void caster(float limbSwingAmount, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float weight = weight(limbSwingAmount);
        if (weight <= 0.0F) {
            return;
        }
        rightArm.xRot = Mth.lerp(weight, rightArm.xRot, rightArm.xRot * 0.4F - 0.35F);
        leftArm.xRot = Mth.lerp(weight, leftArm.xRot, leftArm.xRot * 0.4F - 0.35F);
        rightArm.zRot -= 0.1F * weight;
        leftArm.zRot += 0.1F * weight;
        lean(0.08F * weight, body, rightLeg, leftLeg);
    }
}
