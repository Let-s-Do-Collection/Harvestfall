package net.satisfy.harvestfall.mixin.worldgen;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegionBiomes;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegionSource;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.teamabnormals.blueprint.common.world.modification.ModdedBiomeSource")
public abstract class BlueprintBiomeSourceMixin implements HarvestfallRegionSource {
    @Unique
    private volatile boolean harvestfall$regionSource;

    @Override
    public void harvestfall$markRegionSource() {
        harvestfall$regionSource = true;
    }

    @Override
    public boolean harvestfall$isRegionSource() {
        return harvestfall$regionSource;
    }

    @ModifyReturnValue(method = "getNoiseBiome", at = @At("RETURN"), remap = false, require = 0)
    private Holder<Biome> harvestfall$forceRegion(Holder<Biome> original, int x, int y, int z, Climate.Sampler sampler) {
        Holder<Biome> harvestfall = HarvestfallRegions.biome();
        if (!harvestfall$regionSource || harvestfall == null || HarvestfallRegionBiomes.isBypassed() || original.is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
            return original;
        }
        return HarvestfallRegionBiomes.apply(original, harvestfall, HarvestfallRegions.river(), x, y, z);
    }
}