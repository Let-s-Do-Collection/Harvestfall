package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.harvestfall.core.entity.HumanoidDeath;

@Environment(EnvType.CLIENT)
public final class DeathPose {
    private static final float GROUND = 24.0F;
    private static final float DEPTH = 3.5F;
    private static final float WIDTH = 4.0F;
    private static final float KNEEL = 1.35F;
    private static final float SIT = 1.5F;

    private DeathPose() {
    }

    public static boolean apply(LivingEntity entity, float ageInTicks, ModelPart waist, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (entity.deathTime <= 0) {
            return false;
        }
        HumanoidDeath.Style style = HumanoidDeath.style(entity);
        float u = (entity.deathTime + ageInTicks - entity.tickCount) / HumanoidDeath.pace(entity);
        long seed = entity.getUUID().getMostSignificantBits();
        float side = (seed & 2L) == 0L ? 1.0F : -1.0F;
        float twist = (Math.floorMod(seed >> 3, 7) - 3) * 0.12F;
        Rig rig = new Rig(waist, body, head, rightArm, leftArm, rightLeg, leftLeg);
        rig.reset();
        float bounce = Mth.sin(Mth.clamp((u - style.impact) / 5.0F, 0.0F, 1.0F) * Mth.PI) * 0.1F;
        float rest = Pose.span(u, style.impact, style.impact + 9.0F);
        switch (style) {
            case BACKWARD -> backward(rig, u, bounce, rest, twist);
            case FORWARD -> forward(rig, u, bounce, rest, twist);
            case SIDEWAYS -> sideways(rig, u, bounce, rest, side, twist);
            case SPIN -> spin(rig, u, bounce, rest, side);
            case KNEEL -> kneel(rig, u, bounce, rest, twist);
            case SLUMP -> slump(rig, u, bounce, rest, twist);
        }
        return true;
    }

    private static void backward(Rig rig, float u, float bounce, float rest, float twist) {
        float stagger = Pose.span(u, 0.0F, 5.0F);
        float fall = drop(u, 5.0F, 14.0F);
        float tilt = Mth.lerp(fall, 0.2F * stagger, Mth.HALF_PI) - bounce;
        rig.tipX(-tilt, fall, twist);
        rig.head.xRot = 0.45F * stagger * (1.0F - fall);
        rig.restHead(rest, twist);
        rig.rightArm.xRot = Mth.lerp(fall, -0.5F * stagger, 0.2F);
        rig.leftArm.xRot = Mth.lerp(fall, -0.4F * stagger, 0.2F);
        rig.rightArm.zRot = 0.15F * stagger + 1.05F * fall + bounce * 2.0F;
        rig.leftArm.zRot = -0.15F * stagger - 0.9F * fall - bounce * 2.0F;
        rig.rightLeg.xRot = 0.35F * stagger * (1.0F - fall);
        rig.leftLeg.xRot = -0.3F * rest;
        rig.rightLeg.zRot = 0.18F * fall;
        rig.leftLeg.zRot = -0.12F * fall;
    }

    private static void forward(Rig rig, float u, float bounce, float rest, float twist) {
        float clutch = Pose.span(u, 0.0F, 6.0F);
        float fall = drop(u, 6.0F, 14.0F);
        float tilt = Mth.lerp(fall, 0.35F * clutch, Mth.HALF_PI) - bounce;
        rig.tipX(tilt, fall, twist);
        rig.head.xRot = 0.4F * clutch * (1.0F - fall);
        rig.restHead(rest, twist);
        rig.rightArm.xRot = Mth.lerp(fall, -0.9F * clutch, -2.7F);
        rig.leftArm.xRot = Mth.lerp(fall, -0.9F * clutch, -2.6F);
        rig.rightArm.zRot = Mth.lerp(fall, -0.35F * clutch, 0.35F) + bounce;
        rig.leftArm.zRot = Mth.lerp(fall, 0.35F * clutch, -0.35F) - bounce;
        rig.leftLeg.xRot = -0.35F * clutch * (1.0F - fall);
        rig.rightLeg.xRot = 0.25F * rest;
        rig.rightLeg.zRot = 0.12F * fall;
        rig.leftLeg.zRot = -0.12F * fall;
    }

    private static void sideways(Rig rig, float u, float bounce, float rest, float side, float twist) {
        float clutch = Pose.span(u, 0.0F, 6.0F);
        float fall = drop(u, 6.0F, 15.0F);
        float lean = Mth.lerp(fall, 0.12F * clutch, Mth.HALF_PI) - bounce;
        rig.tipZ(side * lean, fall, twist * 0.5F);
        ModelPart under = side > 0.0F ? rig.leftArm : rig.rightArm;
        ModelPart over = side > 0.0F ? rig.rightArm : rig.leftArm;
        over.xRot = Mth.lerp(fall, -1.2F * clutch, -0.7F);
        over.yRot = side * 0.5F * clutch * (1.0F - fall);
        over.zRot = -side * Mth.lerp(fall, -0.2F * clutch, 0.2F);
        under.xRot = Mth.lerp(fall, -0.3F * clutch, -0.2F);
        under.zRot = -side * Mth.lerp(fall, 0.3F * clutch, 2.6F);
        rig.head.zRot = side * (0.3F * clutch * (1.0F - fall) - 0.35F * rest);
        rig.head.xRot = 0.2F * rest;
        ModelPart overLeg = side > 0.0F ? rig.rightLeg : rig.leftLeg;
        overLeg.xRot = -0.5F * fall;
    }

    private static void spin(Rig rig, float u, float bounce, float rest, float side) {
        float turn = Pose.span(u, 0.0F, 12.0F);
        float fall = drop(u, 10.0F, 20.0F);
        float lean = Mth.lerp(fall, 0.1F * turn, Mth.HALF_PI) - bounce;
        rig.tipZ(side * lean, fall, side * 2.2F * turn);
        rig.rightArm.zRot = Mth.lerp(fall, 1.2F * turn, side > 0.0F ? -0.2F : 2.6F);
        rig.leftArm.zRot = Mth.lerp(fall, -1.2F * turn, side > 0.0F ? -2.6F : 0.2F);
        ModelPart over = side > 0.0F ? rig.rightArm : rig.leftArm;
        over.xRot = -0.6F * fall;
        rig.head.xRot = -0.5F * turn * (1.0F - fall) + 0.2F * rest;
        rig.head.zRot = -side * 0.35F * rest;
        rig.rightLeg.zRot = Mth.lerp(fall, -0.15F * turn, 0.12F);
        rig.leftLeg.zRot = Mth.lerp(fall, 0.15F * turn, -0.12F);
    }

    private static void kneel(Rig rig, float u, float bounce, float rest, float twist) {
        float knees = Pose.span(u, 0.0F, 8.0F);
        float fall = drop(u, 16.0F, 26.0F);
        float sway = Mth.sin(u * 0.5F) * 0.05F * Pose.span(u, 8.0F, 10.0F) * (1.0F - fall);
        float legs = Mth.lerp(fall, KNEEL * knees, 0.15F);
        rig.rightLeg.xRot = legs;
        rig.leftLeg.xRot = legs;
        rig.rightLeg.zRot = 0.08F;
        rig.leftLeg.zRot = -0.08F;
        rig.body.y = Mth.lerp(fall, 12.0F * (1.0F - Mth.cos(KNEEL * knees)), 0.0F);
        float tilt = Mth.lerp(fall, 0.15F * knees, Mth.HALF_PI) - bounce;
        rig.tipX(tilt, fall, twist);
        rig.waist.zRot = sway;
        rig.head.xRot = 0.5F * knees * (1.0F - fall);
        rig.restHead(rest, twist);
        rig.rightArm.xRot = Mth.lerp(fall, -0.25F * knees, -0.3F);
        rig.leftArm.xRot = Mth.lerp(fall, -0.25F * knees, -0.3F);
        rig.rightArm.zRot = Mth.lerp(fall, 0.1F * knees, 0.6F) + bounce;
        rig.leftArm.zRot = Mth.lerp(fall, -0.1F * knees, -0.5F) - bounce;
    }

    private static void slump(Rig rig, float u, float bounce, float rest, float twist) {
        float sit = Pose.span(u, 0.0F, 9.0F);
        float fall = drop(u, 14.0F, 24.0F);
        float nod = Mth.sin(Mth.clamp((u - 9.0F) / 5.0F, 0.0F, 1.0F) * Mth.PI) * 0.15F;
        float legs = Mth.lerp(fall, -SIT * sit, -0.15F);
        rig.rightLeg.xRot = legs;
        rig.leftLeg.xRot = legs;
        rig.rightLeg.yRot = 0.25F * sit;
        rig.leftLeg.yRot = -0.25F * sit;
        rig.body.y = Mth.lerp(fall, 10.0F * sit, 0.0F);
        float tilt = Mth.lerp(fall, 0.12F * sit, Mth.HALF_PI) - bounce;
        rig.tipX(-tilt, fall, twist);
        rig.head.xRot = Mth.lerp(fall, 0.55F * sit + nod, 0.1F);
        rig.restHead(rest, twist);
        rig.rightArm.xRot = -0.15F * sit * (1.0F - fall);
        rig.leftArm.xRot = -0.15F * sit * (1.0F - fall);
        rig.rightArm.zRot = Mth.lerp(fall, 0.35F * sit, 1.2F) + bounce * 2.0F;
        rig.leftArm.zRot = Mth.lerp(fall, -0.35F * sit, -1.1F) - bounce * 2.0F;
    }

    private static float drop(float u, float from, float to) {
        float x = Mth.clamp((u - from) / (to - from), 0.0F, 1.0F);
        return x * x;
    }

    private record Rig(ModelPart waist, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        void reset() {
            for (ModelPart part : new ModelPart[]{this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg}) {
                part.xRot = 0.0F;
                part.yRot = 0.0F;
                part.zRot = 0.0F;
            }
            this.waist.y = GROUND;
            this.body.y = 0.0F;
        }

        void tipX(float angle, float fall, float yaw) {
            this.waist.xRot = angle;
            this.waist.yRot = yaw * fall;
            this.waist.y -= DEPTH * Math.abs(Mth.sin(angle)) * fall;
        }

        void tipZ(float angle, float fall, float yaw) {
            this.waist.zRot = angle;
            this.waist.yRot = yaw;
            this.waist.y -= WIDTH * Math.abs(Mth.sin(angle)) * fall;
        }

        void restHead(float rest, float twist) {
            this.head.yRot = (twist >= 0.0F ? 0.6F : -0.6F) * rest;
        }
    }
}
