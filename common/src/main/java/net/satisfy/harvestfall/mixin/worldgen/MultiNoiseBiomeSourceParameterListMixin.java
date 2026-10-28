package net.satisfy.harvestfall.mixin.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiNoiseBiomeSourceParameterList.class)
public abstract class MultiNoiseBiomeSourceParameterListMixin implements HarvestfallBiomeSource {
    @Unique
    private HolderGetter<Biome> harvestfall$biomes;

    @Unique
    private Holder<Biome> harvestfall$biome;

    @Unique
    private Holder<Biome> harvestfall$river;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void harvestfall$captureBiomes(MultiNoiseBiomeSourceParameterList.Preset preset, HolderGetter<Biome> biomes, CallbackInfo ci) {
        if (preset == MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD) {
            harvestfall$biomes = biomes;
        }
    }

    @Override
    public Holder<Biome> harvestfall$biome() {
        if (harvestfall$biome == null && harvestfall$biomes != null) {
            try {
                harvestfall$biome = harvestfall$biomes.get(HarvestfallBiomeKeys.HARVESTFALL).filter(Holder::isBound).orElse(null);
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        return harvestfall$biome;
    }

    @Override
    public Holder<Biome> harvestfall$river() {
        if (harvestfall$river == null && harvestfall$biomes != null) {
            try {
                harvestfall$river = harvestfall$biomes.get(HarvestfallBiomeKeys.HARVESTFALL_RIVER).filter(Holder::isBound).orElse(null);
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        return harvestfall$river;
    }
}
