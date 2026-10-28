package net.satisfy.harvestfall.core.world.biome;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

public interface HarvestfallBiomeSource {
    Holder<Biome> harvestfall$biome();

    Holder<Biome> harvestfall$river();
}
