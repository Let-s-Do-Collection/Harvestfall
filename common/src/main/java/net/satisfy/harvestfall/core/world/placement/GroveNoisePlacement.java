package net.satisfy.harvestfall.core.world.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;

import java.util.stream.Stream;

public class GroveNoisePlacement extends PlacementModifier {
    public static final MapCodec<GroveNoisePlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.DOUBLE.fieldOf("scale").forGetter(placement -> placement.scale),
            Codec.DOUBLE.fieldOf("threshold").forGetter(placement -> placement.threshold),
            Codec.DOUBLE.fieldOf("grove_chance").forGetter(placement -> placement.groveChance),
            Codec.DOUBLE.fieldOf("sparse_chance").forGetter(placement -> placement.sparseChance)
    ).apply(instance, GroveNoisePlacement::new));
    private static final double BLEND = 0.15D;
    private static final long SALT = 0x6A09E667F3BCC909L;
    private static volatile long cachedSeed;
    private static volatile SimplexNoise cachedNoise;

    private final double scale;
    private final double threshold;
    private final double groveChance;
    private final double sparseChance;

    public GroveNoisePlacement(double scale, double threshold, double groveChance, double sparseChance) {
        this.scale = scale;
        this.threshold = threshold;
        this.groveChance = groveChance;
        this.sparseChance = sparseChance;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        SimplexNoise noise = noise(context.getLevel().getSeed());
        double x = pos.getX() * scale;
        double z = pos.getZ() * scale;
        double value = noise.getValue(x, z) * 0.7D + noise.getValue(x * 2.3D + 31.7D, z * 2.3D - 17.3D) * 0.3D;
        double t = Mth.clamp((value - threshold + BLEND) / (BLEND * 2.0D), 0.0D, 1.0D);
        double chance = Mth.lerp(t * t * (3.0D - 2.0D * t), sparseChance, groveChance);
        return random.nextDouble() < chance ? Stream.of(pos) : Stream.empty();
    }

    private static SimplexNoise noise(long seed) {
        SimplexNoise noise = cachedNoise;
        if (noise == null || cachedSeed != seed) {
            noise = new SimplexNoise(new LegacyRandomSource(seed ^ SALT));
            cachedSeed = seed;
            cachedNoise = noise;
        }
        return noise;
    }

    @Override
    public PlacementModifierType<?> type() {
        return FeatureTypeRegistry.GROVE_NOISE.get();
    }
}
