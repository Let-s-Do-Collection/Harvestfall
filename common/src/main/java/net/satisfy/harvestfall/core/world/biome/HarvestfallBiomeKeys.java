package net.satisfy.harvestfall.core.world.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.satisfy.harvestfall.Harvestfall;

public final class HarvestfallBiomeKeys {
    public static final ResourceKey<Biome> HARVESTFALL = ResourceKey.create(Registries.BIOME, Harvestfall.identifier("harvestfall"));

    private HarvestfallBiomeKeys() {
    }
}
