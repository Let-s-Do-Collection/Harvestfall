package net.satisfy.harvestfall.core.world.biome;

// duck interface on MultiNoiseBiomeSource. ChunkMapMixin marks the biome source of the real overworld, only marked sources get the biome stamped in
public interface HarvestfallRegionSource {
    void harvestfall$markRegionSource();

    boolean harvestfall$isRegionSource();
}
