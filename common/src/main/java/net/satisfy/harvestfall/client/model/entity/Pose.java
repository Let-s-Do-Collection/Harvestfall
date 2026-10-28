package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class Pose {
    private Pose() {
    }

    public static float seconds(AnimationState state, float ageInTicks) {
        if (!state.isStarted()) {
            return -1.0F;
        }
        state.updateTime(ageInTicks, 1.0F);
        return state.getAccumulatedTime() / 1000.0F;
    }

    public static float keys(float t, float[] times, float[] values) {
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

    public static float span(float t, float from, float to) {
        float x = Mth.clamp((t - from) / (to - from), 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    public static void rotate(ModelPart part, float t, float[] times, @Nullable float[] x, @Nullable float[] y, @Nullable float[] z) {
        if (x != null) {
            part.xRot += keys(t, times, x) * Mth.DEG_TO_RAD;
        }
        if (y != null) {
            part.yRot += keys(t, times, y) * Mth.DEG_TO_RAD;
        }
        if (z != null) {
            part.zRot += keys(t, times, z) * Mth.DEG_TO_RAD;
        }
    }

    public static void move(ModelPart part, float t, float[] times, @Nullable float[] x, @Nullable float[] y, @Nullable float[] z) {
        if (x != null) {
            part.x += keys(t, times, x);
        }
        if (y != null) {
            part.y += keys(t, times, y);
        }
        if (z != null) {
            part.z += keys(t, times, z);
        }
    }

    public static void play(HierarchicalModel<?> model, Channel[] channels, float t, float weight) {
        if (t < 0.0F || weight <= 0.0F) {
            return;
        }
        for (Channel channel : channels) {
            model.getAnyDescendantWithName(channel.bone()).ifPresent(part -> channel.apply(part, t, weight));
        }
    }

    public record Channel(String bone, boolean position, float[] times, float[] x, float[] y, float[] z, @Nullable boolean[] linear) {
        public static Channel rotation(String bone, float[] times, float[] x, float[] y, float[] z, @Nullable boolean[] linear) {
            return new Channel(bone, false, times, x, y, z, linear);
        }

        public static Channel position(String bone, float[] times, float[] x, float[] y, float[] z, @Nullable boolean[] linear) {
            return new Channel(bone, true, times, x, y, z, linear);
        }

        void apply(ModelPart part, float t, float weight) {
            float vx = curve(t, this.x) * weight;
            float vy = curve(t, this.y) * weight;
            float vz = curve(t, this.z) * weight;
            if (this.position) {
                part.x += vx;
                part.y += vy;
                part.z += vz;
            } else {
                part.xRot += vx * Mth.DEG_TO_RAD;
                part.yRot += vy * Mth.DEG_TO_RAD;
                part.zRot += vz * Mth.DEG_TO_RAD;
            }
        }

        private float curve(float t, float[] values) {
            int last = this.times.length - 1;
            if (t <= this.times[0] || last == 0) {
                return values[0];
            }
            if (t >= this.times[last]) {
                return values[last];
            }
            int i = 0;
            while (t > this.times[i + 1]) {
                i++;
            }
            float alpha = (t - this.times[i]) / (this.times[i + 1] - this.times[i]);
            if (this.linear != null && this.linear[i + 1]) {
                return Mth.lerp(alpha, values[i], values[i + 1]);
            }
            return Mth.catmullrom(alpha, values[Math.max(0, i - 1)], values[i], values[i + 1], values[Math.min(last, i + 2)]);
        }
    }
}
