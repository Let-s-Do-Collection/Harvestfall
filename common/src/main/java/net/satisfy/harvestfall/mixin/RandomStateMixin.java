package net.satisfy.harvestfall.mixin;

import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.satisfy.harvestfall.core.world.HarvestfallDryRegions;
import net.satisfy.harvestfall.core.world.HarvestfallRegions;
import net.satisfy.harvestfall.core.world.HarvestfallTerrain;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomState.class)
public abstract class RandomStateMixin {
    @Shadow
    @Final
    @Mutable
    private NoiseRouter router;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void harvestfall$flattenRegions(NoiseGeneratorSettings settings, HolderGetter<NormalNoise.NoiseParameters> noises, long seed, CallbackInfo ci) {
        if (settings.noiseSettings().minY() != -64 || !settings.aquifersEnabled()) {
            return;
        }
        NoiseRouter current = router;
        if (seed == HarvestfallRegions.seed()) {
            HarvestfallRegions.setClimate(current.temperature(), current.vegetation(), current.continents(), current.erosion());
        }
        router = new NoiseRouter(
                current.barrierNoise(),
                new HarvestfallDryRegions(current.fluidLevelFloodednessNoise()),
                current.fluidLevelSpreadNoise(),
                current.lavaNoise(),
                current.temperature(),
                current.vegetation(),
                current.continents(),
                current.erosion(),
                current.depth(),
                current.ridges(),
                new HarvestfallTerrain(current.initialDensityWithoutJaggedness(), current.continents(), HarvestfallTerrain.CAVELESS_THRESHOLD, null),
                new HarvestfallTerrain(current.finalDensity(), current.continents(), 0.0D, current.initialDensityWithoutJaggedness()),
                current.veinToggle(),
                current.veinRidged(),
                current.veinGap()
        );
    }
}
