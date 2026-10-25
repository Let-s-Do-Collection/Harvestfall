package net.satisfy.harvestfall.core.world.biome;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

// pushes aquifer floodedness to -1 inside regions, otherwise random water lakes pop up in the middle of the dry fields
public final class HarvestfallDryRegions implements DensityFunction {
    private static final double DRY_VALUE = -1.0D;

    private final DensityFunction original;

    public HarvestfallDryRegions(DensityFunction original) {
        this.original = original;
    }

    @Override
    public double compute(FunctionContext context) {
        double base = original.compute(context);
        double influence = HarvestfallRegions.influence(context.blockX(), context.blockZ());
        if (influence > 0.0D) {
            influence *= HarvestfallRegions.riverFactor(context.blockX(), context.blockZ());
        }
        return influence <= 0.0D ? base : Mth.lerp(Mth.smoothstep(influence), base, DRY_VALUE);
    }

    @Override
    public void fillArray(double[] values, ContextProvider provider) {
        provider.fillAllDirectly(values, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new HarvestfallDryRegions(original.mapAll(visitor)));
    }

    @Override
    public double minValue() {
        return Math.min(original.minValue(), DRY_VALUE);
    }

    @Override
    public double maxValue() {
        return original.maxValue();
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KeyDispatchDataCodec.of(MapCodec.unit(this));
    }
}
