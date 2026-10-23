package net.satisfy.harvestfall.core.world;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

public final class HarvestfallTerrain implements DensityFunction {
    public static final double BASE_HEIGHT = 70.0D;
    public static final double SOLID_DEPTH = 24.0D;
    public static final double CAVE_FADE = 16.0D;
    public static final double GRADIENT = 16.0D;
    public static final double CAVELESS_THRESHOLD = 0.390625D;
    public static final double OCEAN_EDGE = -0.3D;
    public static final double OCEAN_FADE = 0.1D;

    private final DensityFunction original;
    private final DensityFunction continents;
    private final double surfaceThreshold;
    private final DensityFunction caveless;
    private final ThreadLocal<Column> column = ThreadLocal.withInitial(Column::new);

    public HarvestfallTerrain(DensityFunction original, DensityFunction continents, double surfaceThreshold, DensityFunction caveless) {
        this.original = original;
        this.continents = continents;
        this.surfaceThreshold = surfaceThreshold;
        this.caveless = caveless;
    }

    @Override
    public double compute(FunctionContext context) {
        Column sample = column(context.blockX(), context.blockZ());
        double base = original.compute(context);
        if (sample.weight <= 0.0D) {
            return base;
        }
        int y = context.blockY();
        if (caveless != null && y >= sample.height - SOLID_DEPTH - CAVE_FADE) {
            base = Math.max(base, caveless.compute(context) - CAVELESS_THRESHOLD);
        }
        double flat = Mth.clamp((sample.height - y) / GRADIENT + surfaceThreshold, -1.0D, 1.0D + surfaceThreshold);
        double depth = Mth.clamp((y - (sample.height - SOLID_DEPTH - CAVE_FADE)) / CAVE_FADE, 0.0D, 1.0D);
        double target = Mth.lerp(depth, base, flat);
        return Mth.lerp(sample.weight, base, target);
    }

    private Column column(int blockX, int blockZ) {
        Column sample = column.get();
        if (!sample.valid || sample.x != blockX || sample.z != blockZ) {
            sample.x = blockX;
            sample.z = blockZ;
            sample.valid = true;
            double influence = HarvestfallRegions.influence(blockX, blockZ);
            if (influence > 0.0D) {
                double land = Mth.clamp((continents.compute(new SinglePointContext(blockX, 0, blockZ)) - OCEAN_EDGE) / OCEAN_FADE, 0.0D, 1.0D);
                sample.weight = Mth.smoothstep(influence) * land;
            } else {
                sample.weight = 0.0D;
            }
            sample.height = sample.weight > 0.0D ? BASE_HEIGHT + undulation(blockX, blockZ) : BASE_HEIGHT;
        }
        return sample;
    }

    private static double undulation(int blockX, int blockZ) {
        return valueNoise(blockX / 160.0D, blockZ / 160.0D, 0x51A7L) * 2.5D + valueNoise(blockX / 48.0D, blockZ / 48.0D, 0x9E37L) * 0.6D;
    }

    private static double valueNoise(double x, double z, long salt) {
        int x0 = Mth.floor(x);
        int z0 = Mth.floor(z);
        double fx = x - x0;
        double fz = z - z0;
        double sx = fx * fx * (3.0D - 2.0D * fx);
        double sz = fz * fz * (3.0D - 2.0D * fz);
        double a = corner(x0, z0, salt);
        double b = corner(x0 + 1, z0, salt);
        double c = corner(x0, z0 + 1, salt);
        double d = corner(x0 + 1, z0 + 1, salt);
        return Mth.lerp(sz, Mth.lerp(sx, a, b), Mth.lerp(sx, c, d));
    }

    private static double corner(int x, int z, long salt) {
        long hash = HarvestfallRegions.hash(x, z, salt);
        return ((hash >>> 11) * 0x1.0p-53) * 2.0D - 1.0D;
    }

    @Override
    public void fillArray(double[] values, ContextProvider provider) {
        provider.fillAllDirectly(values, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new HarvestfallTerrain(original.mapAll(visitor), continents.mapAll(visitor), surfaceThreshold, caveless == null ? null : caveless.mapAll(visitor)));
    }

    @Override
    public double minValue() {
        return Math.min(original.minValue(), -1.0D);
    }

    @Override
    public double maxValue() {
        return Math.max(original.maxValue(), 1.0D + surfaceThreshold);
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KeyDispatchDataCodec.of(MapCodec.unit(this));
    }

    private static final class Column {
        private boolean valid;
        private int x;
        private int z;
        private double weight;
        private double height;
    }
}
