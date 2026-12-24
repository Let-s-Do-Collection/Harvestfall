package net.satisfy.harvestfall.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class HarvestfallLeavesColor {
    private static final PerlinSimplexNoise NOISE = new PerlinSimplexNoise(new LegacyRandomSource(7741L), List.of(0));
    private static final double SCALE = 0.022;
    private static final int YELLOW = 0xFFFFE1A5;
    private static final int OCHRE = 0xFFFFCD91;
    private static final int RUST = 0xFFFFAF87;

    private HarvestfallLeavesColor() {
    }

    public static int tint(@Nullable BlockPos pos) {
        ClientLevel level = Minecraft.getInstance().level;
        if (pos == null || level == null || !isHarvestfall(level.getBiome(pos))) {
            return 0xFFFFFF;
        }
        return colorAt(pos.getX(), pos.getZ());
    }

    private static boolean isHarvestfall(Holder<Biome> biome) {
        return biome.is(HarvestfallBiomeKeys.HARVESTFALL) || biome.is(HarvestfallBiomeKeys.HARVESTFALL_RIVER);
    }

    static int colorAt(double x, double z) {
        double value = NOISE.getValue(x * SCALE, z * SCALE, false);
        float redness = (float) Mth.clamp((value + 0.2) * 1.25, 0.0, 1.0);
        int color = redness < 0.5F
                ? FastColor.ARGB32.lerp(redness * 2.0F, YELLOW, OCHRE)
                : FastColor.ARGB32.lerp(redness * 2.0F - 1.0F, OCHRE, RUST);
        return color & 0xFFFFFF;
    }
}
