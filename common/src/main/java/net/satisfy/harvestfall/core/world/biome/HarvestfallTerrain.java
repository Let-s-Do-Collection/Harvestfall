package net.satisfy.harvestfall.core.world.biome;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

// wraps the vanilla density function and blends it towards a flat surface inside regions. outside it just passes the original through.
// hacky but there is no other way to get flat cave-free farmland without replacing the whole noise settings
public final class HarvestfallTerrain implements DensityFunction {
    public static final double BASE_HEIGHT = 70.0D;
    public static final double SOLID_DEPTH = 24.0D;
    public static final double CAVE_FADE = 16.0D;
    public static final double GRADIENT = 16.0D;
    public static final double CAVE_FREE_RAMP = 4.0D;
    public static final double CAVELESS_THRESHOLD = 0.390625D;
    public static final double OCEAN_EDGE = -0.19D;
    public static final double OCEAN_FADE = 0.25D;
    public static final int SCAN_TOP = 320;
    public static final int SCAN_BOTTOM = 0;
    public static final int SCAN_STEP = 4;
    public static final int CACHE_SIZE = 1024;
    public static final int GRID = 4;
    // terraces on the ramp: instead of one long slope the target height goes in steps, flat for TERRACE_FLAT of each step
    // and then a short riser. step height wobbles with noise. strongest in the middle of the ramp, 0 at both ends so
    // it still meets vanilla at the biome edge and the flat part inside
    public static final double TERRACE_STEP = 7.0D;
    public static final double TERRACE_STEP_WOBBLE = 2.5D;
    public static final double TERRACE_FLAT = 0.45D;
    public static final double TERRACE_STRENGTH = 1.0D;
    public static final double TERRACE_MIN_DROP = 12.0D;

    private final DensityFunction original;
    private final DensityFunction continents;
    private final double surfaceThreshold;
    private final DensityFunction caveless;
    // cache per thread, worldgen runs on many threads and computing the column height is expensive
    private final ThreadLocal<Column[]> columns = ThreadLocal.withInitial(() -> new Column[CACHE_SIZE]);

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
        double clean = base;
        double ramp = Math.min(1.0D, sample.weight * CAVE_FREE_RAMP);
        if (caveless != null && y >= sample.height - SOLID_DEPTH - CAVE_FADE) {
            clean = caveless.compute(context) - CAVELESS_THRESHOLD;
            // fill up caves/valleys near the surface, but fade it in with the weight.
            // used to be a hard max() which kicked in at weight 0.0001 and made vertical walls at the outer edge of the transition
            base = Mth.lerp(ramp, base, Math.max(base, clean));
        }
        double flat = Mth.clamp((sample.height - y) / GRADIENT + surfaceThreshold, -1.0D, 1.0D + surfaceThreshold);
        double depth = Mth.clamp((y - (sample.height - SOLID_DEPTH - CAVE_FADE)) / CAVE_FADE, 0.0D, 1.0D);
        // blend straight from the real terrain to flat. flat already aims at the blended target height.
        // mixing clean in here pulled the surface down to the preliminary height (clean has way bigger values), that was the moat
        double surface = caveless != null
                ? Mth.lerp(ramp, base, flat)
                : Mth.lerp(sample.weight, base, flat);
        return Mth.lerp(depth, base, surface);
    }

    private Column column(int blockX, int blockZ) {
        Column sample = slot(blockX, blockZ, false);
        if (!sample.valid || sample.corner || sample.x != blockX || sample.z != blockZ) {
            int x0 = Math.floorDiv(blockX, GRID) * GRID;
            int z0 = Math.floorDiv(blockZ, GRID) * GRID;
            double fx = (blockX - x0) / (double) GRID;
            double fz = (blockZ - z0) / (double) GRID;
            Column a = corner(x0, z0);
            double weightA = a.weight;
            double heightA = a.height;
            Column b = corner(x0 + GRID, z0);
            double weightB = b.weight;
            double heightB = b.height;
            Column c = corner(x0, z0 + GRID);
            double weightC = c.weight;
            double heightC = c.height;
            Column d = corner(x0 + GRID, z0 + GRID);
            double weightD = d.weight;
            double heightD = d.height;
            boolean active = weightA > 0.0D || weightB > 0.0D || weightC > 0.0D || weightD > 0.0D;
            if (active) {
                heightA = Double.isNaN(heightA) ? originalHeight(x0, z0, BASE_HEIGHT) : heightA;
                heightB = Double.isNaN(heightB) ? originalHeight(x0 + GRID, z0, BASE_HEIGHT) : heightB;
                heightC = Double.isNaN(heightC) ? originalHeight(x0, z0 + GRID, BASE_HEIGHT) : heightC;
                heightD = Double.isNaN(heightD) ? originalHeight(x0 + GRID, z0 + GRID, BASE_HEIGHT) : heightD;
            }
            sample = slot(blockX, blockZ, false);
            sample.x = blockX;
            sample.z = blockZ;
            sample.corner = false;
            sample.valid = true;
            sample.weight = Mth.lerp(fz, Mth.lerp(fx, weightA, weightB), Mth.lerp(fx, weightC, weightD));
            sample.height = active ? Mth.lerp(fz, Mth.lerp(fx, heightA, heightB), Mth.lerp(fx, heightC, heightD)) : BASE_HEIGHT;
        }
        return sample;
    }

    private Column slot(int blockX, int blockZ, boolean corner) {
        Column[] cache = columns.get();
        int index = (int) (HarvestfallRegions.hash(blockX, blockZ, corner ? 0x3C6EL : 0x7F4AL) & (CACHE_SIZE - 1));
        Column sample = cache[index];
        if (sample == null) {
            sample = new Column();
            cache[index] = sample;
        }
        return sample;
    }

    private Column corner(int blockX, int blockZ) {
        Column sample = slot(blockX, blockZ, true);
        if (!sample.valid || !sample.corner || sample.x != blockX || sample.z != blockZ) {
            sample.x = blockX;
            sample.z = blockZ;
            sample.corner = true;
            sample.valid = true;
            double influence = HarvestfallRegions.terrainInfluence(blockX, blockZ);
            double land = 0.0D;
            if (influence > 0.0D) {
                land = influence >= 1.0D ? 1.0D : Mth.smoothstep(Mth.clamp((continents.compute(new SinglePointContext(blockX, 0, blockZ)) - OCEAN_EDGE) / OCEAN_FADE, 0.0D, 1.0D));
                sample.weight = Mth.smoothstep(influence) * land * Mth.smoothstep(HarvestfallRegions.riverFactor(blockX, blockZ));
            } else {
                sample.weight = 0.0D;
            }
            double flat = BASE_HEIGHT + undulation(blockX, blockZ);
            if (sample.weight <= 0.0D) {
                sample.height = Double.NaN;
            } else {
                if (sample.weight >= 1.0D) {
                    sample.height = flat;
                } else {
                    double vanilla = originalHeight(blockX, blockZ, flat);
                    sample.height = terrace(Mth.lerp(sample.weight, vanilla, flat), sample.weight, Math.abs(flat - vanilla), blockX, blockZ);
                }
            }
        }
        return sample;
    }

    private double originalHeight(int blockX, int blockZ, double fallback) {
        // measure the real surface of the function we wrap. this used to scan caveless (initialDensityWithoutJaggedness),
        // which sits 5-9 blocks below the real terrain, so the transition dug a moat around every region
        DensityFunction source = original;
        double threshold = surfaceThreshold;
        for (int y = SCAN_TOP; y >= SCAN_BOTTOM; y -= SCAN_STEP) {
            if (source.compute(new SinglePointContext(blockX, y, blockZ)) > threshold) {
                double below = source.compute(new SinglePointContext(blockX, y, blockZ)) - threshold;
                for (int fine = y + 1; fine < y + SCAN_STEP; fine++) {
                    double above = source.compute(new SinglePointContext(blockX, fine, blockZ)) - threshold;
                    if (above <= 0.0D) {
                        return fine - 1 + below / (below - above);
                    }
                    below = above;
                }
                return y + SCAN_STEP - 1;
            }
        }
        return fallback;
    }

    private static double terrace(double height, double weight, double drop, int blockX, int blockZ) {
        // only some patches of the ramp get plateaus, the rest stays a normal slope. otherwise every hill gets the same
        // contour rings and it looks man made
        double patch = Mth.smoothstep(Mth.clamp(valueNoise(blockX / 140.0D, blockZ / 140.0D, 0x3E91L) * 1.5D + 0.25D, 0.0D, 1.0D));
        // only where a real mountain gets blended down. on coasts and low land the ramp only climbs a few blocks,
        // terraces there turned the shore into dirt steps right at the water
        double tall = Mth.clamp((drop - TERRACE_MIN_DROP) / TERRACE_MIN_DROP, 0.0D, 1.0D);
        double amount = Mth.clamp(4.0D * weight * (1.0D - weight) * TERRACE_STRENGTH, 0.0D, 1.0D) * patch * tall;
        if (amount <= 0.0D) {
            return height;
        }
        double step = TERRACE_STEP + valueNoise(blockX / 96.0D, blockZ / 96.0D, 0x7A3DL) * TERRACE_STEP_WOBBLE;
        // shift the step boundaries around so the plateau edges dont follow the contour lines all the way round
        double scaled = height / step + valueNoise(blockX / 36.0D, blockZ / 36.0D, 0x58C7L) * 0.45D;
        double floor = Math.floor(scaled);
        double rise = Mth.smoothstep(Mth.clamp((scaled - floor - TERRACE_FLAT) / (1.0D - TERRACE_FLAT), 0.0D, 1.0D));
        double offset = valueNoise(blockX / 36.0D, blockZ / 36.0D, 0x58C7L) * 0.45D;
        return Mth.lerp(amount, height, (floor + rise - offset) * step);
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
        private boolean corner;
        private int x;
        private int z;
        private double weight;
        private double height;
    }
}
