package net.satisfy.harvestfall.core.world.biome;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

// duck interface, gets slapped onto MultiNoiseBiomeSourceParameterList by mixin so we can get our biome holder from there
public interface HarvestfallBiomeSource {
    Holder<Biome> harvestfall$biome();
}
