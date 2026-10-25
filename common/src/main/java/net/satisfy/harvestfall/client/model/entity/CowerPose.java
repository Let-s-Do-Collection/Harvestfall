package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class CowerPose {
    private static final float FADE = 6.0F;

    private CowerPose() {
    }

    public static float amount(int ticksLeft, int length, float partialTick) {
        float left = Math.max(0.0F, ticksLeft - partialTick);
        float elapsed = length - left;
        return Mth.clamp(Math.min(elapsed, left) / FADE, 0.0F, 1.0F);
    }

    public static void apply(float amount, float ageInTicks, ModelPart waist, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (amount <= 0.0F) {
            return;
        }
        float shiver = Mth.sin(ageInTicks * 2.2F) * 0.035F * amount;
        waist.y = Mth.lerp(amount, waist.y, waist.y + 3.0F);
        waist.xRot = Mth.lerp(amount, waist.xRot, 0.0F);
        waist.yRot = Mth.lerp(amount, waist.yRot, 0.0F);
        waist.zRot = Mth.lerp(amount, waist.zRot, 0.0F) + shiver;
        body.xRot = Mth.lerp(amount, body.xRot, 0.55F);
        head.xRot = Mth.lerp(amount, head.xRot, 0.6F);
        head.yRot = Mth.lerp(amount, head.yRot, 0.0F);
        rightArm.xRot = Mth.lerp(amount, rightArm.xRot, -2.5F) + shiver;
        rightArm.yRot = Mth.lerp(amount, rightArm.yRot, -0.35F);
        rightArm.zRot = Mth.lerp(amount, rightArm.zRot, 0.35F);
        leftArm.xRot = Mth.lerp(amount, leftArm.xRot, -2.5F) - shiver;
        leftArm.yRot = Mth.lerp(amount, leftArm.yRot, 0.35F);
        leftArm.zRot = Mth.lerp(amount, leftArm.zRot, -0.35F);
        rightLeg.xRot = Mth.lerp(amount, rightLeg.xRot, -1.48F);
        rightLeg.yRot = Mth.lerp(amount, rightLeg.yRot, 0.15F);
        rightLeg.zRot = Mth.lerp(amount, rightLeg.zRot, 0.0F);
        leftLeg.xRot = Mth.lerp(amount, leftLeg.xRot, -1.48F);
        leftLeg.yRot = Mth.lerp(amount, leftLeg.yRot, -0.15F);
        leftLeg.zRot = Mth.lerp(amount, leftLeg.zRot, 0.0F);
    }
}
