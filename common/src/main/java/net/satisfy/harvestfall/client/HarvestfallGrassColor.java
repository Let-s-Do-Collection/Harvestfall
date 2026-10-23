package net.satisfy.harvestfall.client;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class HarvestfallGrassColor {
    private static final PerlinSimplexNoise NOISE = new PerlinSimplexNoise(new LegacyRandomSource(5318L), List.of(0, 1));
    private static final double SCALE = 0.018;
    private static final int BASE_COLOR = 0xE5E985;
    private static final int DRY_COLOR = 0xD2B46A;

    private HarvestfallGrassColor() {
    }

    public static int modify(int color, double x, double z) {
        double value = NOISE.getValue(x * SCALE, z * SCALE, false);
        float dryness = (float) Mth.clamp((value + 0.1) * 2.5, 0.0, 1.0);
        dryness = dryness * dryness * (3.0F - 2.0F * dryness);
        return FastColor.ARGB32.lerp(dryness, color, 0xFF000000 | DRY_COLOR) & 0xFFFFFF;
    }

    public static int plantTint(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        if (level == null || pos == null) {
            return 0xFFFFFF;
        }
        int grass = BiomeColors.getAverageGrassColor(level, pos);
        return channel(grass, 16) << 16 | channel(grass, 8) << 8 | channel(grass, 0);
    }

    private static int channel(int color, int shift) {
        int value = color >> shift & 0xFF;
        int base = BASE_COLOR >> shift & 0xFF;
        return Math.min(255, value * 255 / base);
    }
}
