package net.satisfy.harvestfall.client.model.entity;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.client.StatusClientState;
import net.satisfy.harvestfall.core.network.StatusSyncPayload;

@Environment(EnvType.CLIENT)
public final class StatusPose {
    private static final float BEAT_TICKS = 20.0F * 60.0F / 128.0F;
    private static final IntOpenHashSet EMOTING = new IntOpenHashSet();

    private StatusPose() {
    }

    public static boolean apply(LivingEntity entity, float ageInTicks, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        return apply(entity, ageInTicks, head, body, rightArm, leftArm, rightLeg, leftLeg, true);
    }

    public static boolean apply(LivingEntity entity, float ageInTicks, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg, boolean shock) {
        float partialTick = ageInTicks - entity.tickCount;
        float blind = StatusClientState.strength(entity, StatusSyncPayload.BLIND, partialTick);
        float confused = StatusClientState.strength(entity, StatusSyncPayload.CONFUSED, partialTick);
        float shocked = !shock || entity instanceof Player ? 0.0F : StatusClientState.strength(entity, StatusSyncPayload.SHOCKED, partialTick);
        float t = ageInTicks + entity.getId() * 0.71F;
        if (blind > 0.0F) {
            boolean leftRubs = (entity.getId() & 1) == 0;
            blind(blind, t, head, body, leftRubs ? leftArm : rightArm, leftRubs ? rightArm : leftArm, leftRubs ? 1.0F : -1.0F);
        }
        if (confused > 0.0F) {
            confused(confused, t, head, body, rightArm, leftArm, rightLeg, leftLeg);
        }
        if (shocked > 0.0F) {
            shocked(shocked, ageInTicks * 3.7F, head, body, rightArm, leftArm, rightLeg, leftLeg);
        }
        boolean emoting = entity instanceof Player && emote(entity, partialTick, ageInTicks, head, body, rightArm, leftArm, rightLeg, leftLeg);
        return blind > 0.0F || confused > 0.0F || shocked > 0.0F || emoting;
    }

    private static boolean emote(LivingEntity entity, float partialTick, float ageInTicks, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        boolean any = false;
        boolean was = EMOTING.contains(entity.getId());
        for (byte status = StatusSyncPayload.DANCE; status < StatusSyncPayload.COUNT; status++) {
            if (StatusClientState.strength(entity, status, partialTick) > 0.0F) {
                any = true;
            }
        }
        if (any || was) {
            head.z = 0.0F;
            head.zRot = 0.0F;
            body.z = 0.0F;
            body.zRot = 0.0F;
            rightArm.z = 0.0F;
            leftArm.z = 0.0F;
        }
        if (any) {
            EMOTING.add(entity.getId());
        } else {
            EMOTING.remove(entity.getId());
            return was;
        }
        for (byte status = StatusSyncPayload.DANCE; status < StatusSyncPayload.COUNT; status++) {
            float s = StatusClientState.strength(entity, status, partialTick);
            if (s <= 0.0F) {
                continue;
            }
            float e = StatusClientState.elapsed(entity, status, partialTick);
            switch (status) {
                case StatusSyncPayload.DANCE -> rave(s, ageInTicks / BEAT_TICKS, head, body, rightArm, leftArm, rightLeg, leftLeg);
                case StatusSyncPayload.WAVE -> wave(s, e, head, rightArm);
                case StatusSyncPayload.CHEER -> cheer(s, e, head, body, rightArm, leftArm, rightLeg, leftLeg);
                case StatusSyncPayload.SIT -> sit(s, ageInTicks, head, body, rightArm, leftArm, rightLeg, leftLeg);
                case StatusSyncPayload.BOW -> bow(s, e, head, body, rightArm, leftArm);
                case StatusSyncPayload.SHIVER -> shiver(s, ageInTicks, head, rightArm, leftArm);
                case StatusSyncPayload.POINT -> point(s, head, rightArm);
                case StatusSyncPayload.YAWN -> yawn(s, e, head, body, rightArm, leftArm);
                case StatusSyncPayload.BLOW_KISS -> blowKiss(s, e, head, rightArm);
                default -> {
                }
            }
        }
        return any;
    }

    private static float phase(float elapsed, float from, float to) {
        float p = Mth.clamp((elapsed - from) / (to - from), 0.0F, 1.0F);
        return p * p * (3.0F - 2.0F * p);
    }

    private static void wave(float s, float e, ModelPart head, ModelPart rightArm) {
        head.zRot = Mth.lerp(s, head.zRot, 0.1F);
        rightArm.xRot = Mth.lerp(s, rightArm.xRot, -0.3F);
        rightArm.yRot = Mth.lerp(s, rightArm.yRot, 0.0F);
        rightArm.zRot = Mth.lerp(s, rightArm.zRot, 2.5F + Mth.sin(e * 0.55F) * 0.35F);
    }

    private static void cheer(float s, float e, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float hop = Math.abs(Mth.sin(e * 0.3F));
        float lift = -hop * 1.5F * s;
        head.y += lift;
        body.y += lift;
        rightArm.y += lift;
        leftArm.y += lift;
        rightLeg.y += lift;
        leftLeg.y += lift;
        head.xRot = Mth.lerp(s, head.xRot, -0.35F);
        rightArm.xRot = Mth.lerp(s, rightArm.xRot, -2.9F + hop * 0.3F);
        rightArm.yRot = Mth.lerp(s, rightArm.yRot, 0.0F);
        rightArm.zRot = Mth.lerp(s, rightArm.zRot, 0.3F);
        leftArm.xRot = Mth.lerp(s, leftArm.xRot, -2.9F + hop * 0.3F);
        leftArm.yRot = Mth.lerp(s, leftArm.yRot, 0.0F);
        leftArm.zRot = Mth.lerp(s, leftArm.zRot, -0.3F);
        rightLeg.xRot = Mth.lerp(s, rightLeg.xRot, hop * 0.2F);
        leftLeg.xRot = Mth.lerp(s, leftLeg.xRot, -hop * 0.2F);
    }

    private static void sit(float s, float t, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float drop = 10.0F * s;
        head.y += drop;
        body.y += drop;
        rightArm.y += drop;
        leftArm.y += drop;
        rightLeg.y += drop;
        leftLeg.y += drop;
        body.xRot = Mth.lerp(s, body.xRot, Mth.sin(t * 0.05F) * 0.03F);
        rightArm.xRot = Mth.lerp(s, rightArm.xRot, -0.6F);
        rightArm.yRot = Mth.lerp(s, rightArm.yRot, 0.0F);
        rightArm.zRot = Mth.lerp(s, rightArm.zRot, 0.15F);
        leftArm.xRot = Mth.lerp(s, leftArm.xRot, -0.6F);
        leftArm.yRot = Mth.lerp(s, leftArm.yRot, 0.0F);
        leftArm.zRot = Mth.lerp(s, leftArm.zRot, -0.15F);
        rightLeg.xRot = Mth.lerp(s, rightLeg.xRot, -1.45F);
        rightLeg.yRot = Mth.lerp(s, rightLeg.yRot, 0.3F);
        rightLeg.zRot = Mth.lerp(s, rightLeg.zRot, 0.0F);
        leftLeg.xRot = Mth.lerp(s, leftLeg.xRot, -1.45F);
        leftLeg.yRot = Mth.lerp(s, leftLeg.yRot, -0.3F);
        leftLeg.zRot = Mth.lerp(s, leftLeg.zRot, 0.0F);
    }

    private static void bow(float s, float e, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm) {
        float bend = (phase(e, 0.0F, 10.0F) - phase(e, 26.0F, 36.0F)) * s;
        float angle = 0.7F * bend;
        float cos = Mth.cos(angle);
        float sin = Mth.sin(angle);
        float neckY = 12.0F - 12.0F * cos;
        float neckZ = -12.0F * sin;
        body.xRot = angle;
        body.y = neckY;
        body.z = neckZ;
        head.y = neckY;
        head.z = neckZ;
        head.xRot = Mth.lerp(bend, head.xRot, 0.4F);
        rightArm.y = neckY + 2.0F * cos;
        rightArm.z = neckZ + 2.0F * sin;
        leftArm.y = rightArm.y;
        leftArm.z = rightArm.z;
        rightArm.xRot = Mth.lerp(bend, rightArm.xRot, angle);
        rightArm.zRot = Mth.lerp(bend, rightArm.zRot, 0.0F);
        leftArm.xRot = Mth.lerp(bend, leftArm.xRot, angle - 0.9F);
        leftArm.yRot = Mth.lerp(bend, leftArm.yRot, 0.6F);
        leftArm.zRot = Mth.lerp(bend, leftArm.zRot, 0.0F);
    }

    private static void shiver(float s, float t, ModelPart head, ModelPart rightArm, ModelPart leftArm) {
        float jitter = Mth.sin(t * 2.6F) * 0.05F * s;
        head.xRot = Mth.lerp(s, head.xRot, 0.3F);
        head.zRot = Mth.lerp(s, head.zRot, jitter * 1.5F);
        rightArm.xRot = Mth.lerp(s, rightArm.xRot, -1.2F + jitter);
        rightArm.yRot = Mth.lerp(s, rightArm.yRot, -0.7F);
        rightArm.zRot = Mth.lerp(s, rightArm.zRot, 0.0F);
        leftArm.xRot = Mth.lerp(s, leftArm.xRot, -1.2F - jitter);
        leftArm.yRot = Mth.lerp(s, leftArm.yRot, 0.7F);
        leftArm.zRot = Mth.lerp(s, leftArm.zRot, 0.0F);
    }

    private static void point(float s, ModelPart head, ModelPart rightArm) {
        rightArm.xRot = Mth.lerp(s, rightArm.xRot, head.xRot - Mth.HALF_PI);
        rightArm.yRot = Mth.lerp(s, rightArm.yRot, head.yRot);
        rightArm.zRot = Mth.lerp(s, rightArm.zRot, 0.0F);
    }

    private static void yawn(float s, float e, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm) {
        float stretch = (phase(e, 0.0F, 20.0F) - phase(e, 45.0F, 65.0F)) * s;
        body.xRot -= 0.12F * stretch;
        head.xRot = Mth.lerp(stretch, head.xRot, -0.55F);
        rightArm.xRot = Mth.lerp(stretch, rightArm.xRot, -2.8F);
        rightArm.yRot = Mth.lerp(stretch, rightArm.yRot, 0.0F);
        rightArm.zRot = Mth.lerp(stretch, rightArm.zRot, -0.35F);
        leftArm.xRot = Mth.lerp(stretch, leftArm.xRot, -2.8F);
        leftArm.yRot = Mth.lerp(stretch, leftArm.yRot, 0.0F);
        leftArm.zRot = Mth.lerp(stretch, leftArm.zRot, 0.35F);
    }

    private static void blowKiss(float s, float e, ModelPart head, ModelPart rightArm) {
        float toMouth = phase(e, 0.0F, 8.0F) * s;
        float smooch = phase(e, 8.0F, 12.0F) - phase(e, 14.0F, 18.0F);
        float release = phase(e, 18.0F, 23.0F);
        head.xRot = Mth.lerp(s, head.xRot, 0.15F * smooch - 0.25F * release);
        head.zRot = Mth.lerp(s, head.zRot, -0.12F * smooch);
        rightArm.xRot = Mth.lerp(toMouth, rightArm.xRot, Mth.lerp(release, -2.3F + 0.15F * smooch, -1.55F));
        rightArm.yRot = Mth.lerp(toMouth, rightArm.yRot, Mth.lerp(release, -0.75F, 0.1F));
        rightArm.zRot = Mth.lerp(toMouth, rightArm.zRot, Mth.lerp(release, 0.0F, 0.15F));
    }

    public static void blind(float s, float t, ModelPart head, ModelPart body, ModelPart rubbing, ModelPart groping, float side) {
        head.xRot = Mth.lerp(s, head.xRot, 0.15F + Mth.sin(t * 0.13F) * 0.05F);
        head.yRot = Mth.lerp(s, head.yRot, Mth.sin(t * 0.09F) * 0.7F);
        head.zRot = Mth.lerp(s, head.zRot, Mth.sin(t * 0.07F) * 0.15F);
        body.xRot += 0.06F * s;
        float rub = Mth.sin(t * 0.9F) * 0.08F;
        rubbing.xRot = Mth.lerp(s, rubbing.xRot, -2.2F + rub);
        rubbing.yRot = Mth.lerp(s, rubbing.yRot, side * (0.55F + rub));
        rubbing.zRot = Mth.lerp(s, rubbing.zRot, -side * 0.1F);
        groping.xRot = Mth.lerp(s, groping.xRot, -1.3F + Mth.sin(t * 0.11F) * 0.15F);
        groping.yRot = Mth.lerp(s, groping.yRot, Mth.sin(t * 0.17F) * 0.45F);
        groping.zRot = Mth.lerp(s, groping.zRot, 0.0F);
    }

    private static void confused(float s, float t, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float wobble = t * 0.22F;
        float sway = Mth.sin(wobble * 0.5F);
        head.xRot = Mth.lerp(s, head.xRot, 0.1F + Mth.sin(wobble) * 0.22F);
        head.zRot = Mth.lerp(s, head.zRot, Mth.cos(wobble) * 0.28F);
        head.yRot += Mth.sin(t * 0.05F) * 0.3F * s;
        body.zRot += sway * 0.09F * s;
        body.xRot += Mth.cos(wobble * 0.5F) * 0.05F * s;
        rightArm.xRot = Mth.lerp(s, rightArm.xRot, -0.2F + Mth.sin(t * 0.23F) * 0.15F);
        rightArm.zRot = Mth.lerp(s, rightArm.zRot, 0.35F + Mth.sin(t * 0.31F) * 0.2F);
        leftArm.xRot = Mth.lerp(s, leftArm.xRot, -0.2F + Mth.sin(t * 0.21F + 1.0F) * 0.15F);
        leftArm.zRot = Mth.lerp(s, leftArm.zRot, -0.35F + Mth.sin(t * 0.27F + 1.0F) * 0.2F);
        rightLeg.zRot += sway * 0.08F * s;
        leftLeg.zRot += sway * 0.08F * s;
    }

    private static void rave(float s, float beat, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float pulse = Mth.sin(beat * Mth.TWO_PI);
        float half = Mth.sin(beat * Mth.PI);
        float bounce = Math.abs(half) * 1.2F * s;
        int bar = Mth.floor(beat / 4.0F);
        boolean shuffle = Math.floorMod(bar, 4) == 3;
        boolean rightPumps = Math.floorMod(bar, 2) == 0;
        head.y += bounce;
        body.y += bounce;
        rightArm.y += bounce;
        leftArm.y += bounce;
        head.xRot = Mth.lerp(s, head.xRot, 0.1F + 0.25F * pulse);
        head.zRot = Mth.lerp(s, head.zRot, 0.08F * half);
        body.yRot = Mth.lerp(s, body.yRot, 0.2F * Mth.sin(beat * Mth.HALF_PI));
        if (shuffle) {
            float cross = Mth.sin(beat * Mth.PI);
            rightArm.xRot = Mth.lerp(s, rightArm.xRot, -0.9F);
            rightArm.yRot = Mth.lerp(s, rightArm.yRot, 0.6F * cross);
            rightArm.zRot = Mth.lerp(s, rightArm.zRot, -0.3F * cross);
            leftArm.xRot = Mth.lerp(s, leftArm.xRot, -0.9F);
            leftArm.yRot = Mth.lerp(s, leftArm.yRot, 0.6F * cross);
            leftArm.zRot = Mth.lerp(s, leftArm.zRot, -0.3F * cross);
        } else {
            ModelPart pump = rightPumps ? rightArm : leftArm;
            ModelPart swing = rightPumps ? leftArm : rightArm;
            float side = rightPumps ? 1.0F : -1.0F;
            pump.xRot = Mth.lerp(s, pump.xRot, -2.7F + 0.35F * pulse);
            pump.yRot = Mth.lerp(s, pump.yRot, 0.0F);
            pump.zRot = Mth.lerp(s, pump.zRot, side * 0.15F);
            swing.xRot = Mth.lerp(s, swing.xRot, -0.3F + 0.3F * pulse);
            swing.yRot = Mth.lerp(s, swing.yRot, 0.0F);
            swing.zRot = Mth.lerp(s, swing.zRot, -side * 0.3F);
        }
        rightLeg.xRot = Mth.lerp(s, rightLeg.xRot, 0.2F * pulse);
        leftLeg.xRot = Mth.lerp(s, leftLeg.xRot, -0.2F * pulse);
        rightLeg.zRot = Mth.lerp(s, rightLeg.zRot, 0.12F * half);
        leftLeg.zRot = Mth.lerp(s, leftLeg.zRot, -0.12F * half);
    }

    private static void shocked(float s, float t, ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        body.xRot += Mth.sin(t * 1.3F) * 0.06F * s;
        body.zRot += Mth.sin(t * 1.7F) * 0.1F * s;
        head.xRot = Mth.lerp(s, head.xRot, -0.35F + Mth.sin(t * 2.3F) * 0.2F);
        head.yRot = Mth.lerp(s, head.yRot, Mth.sin(t * 1.9F) * 0.25F);
        head.zRot += Mth.sin(t * 2.7F) * 0.25F * s;
        rightArm.xRot = Mth.lerp(s, rightArm.xRot, -0.4F + Mth.sin(t * 2.9F) * 0.3F);
        rightArm.yRot = Mth.lerp(s, rightArm.yRot, 0.0F);
        rightArm.zRot = Mth.lerp(s, rightArm.zRot, 2.2F + Mth.sin(t * 3.1F) * 0.35F);
        leftArm.xRot = Mth.lerp(s, leftArm.xRot, -0.4F + Mth.sin(t * 2.6F) * 0.3F);
        leftArm.yRot = Mth.lerp(s, leftArm.yRot, 0.0F);
        leftArm.zRot = Mth.lerp(s, leftArm.zRot, -2.2F + Mth.sin(t * 3.4F) * 0.35F);
        rightLeg.xRot = Mth.lerp(s, rightLeg.xRot, Mth.sin(t * 2.2F) * 0.2F);
        rightLeg.zRot = Mth.lerp(s, rightLeg.zRot, 0.4F + Mth.sin(t * 3.3F) * 0.15F);
        leftLeg.xRot = Mth.lerp(s, leftLeg.xRot, Mth.sin(t * 2.4F) * 0.2F);
        leftLeg.zRot = Mth.lerp(s, leftLeg.zRot, -0.4F + Mth.sin(t * 3.0F) * 0.15F);
    }
}
