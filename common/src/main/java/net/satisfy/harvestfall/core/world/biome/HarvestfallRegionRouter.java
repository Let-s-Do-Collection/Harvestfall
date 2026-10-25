package net.satisfy.harvestfall.core.world.biome;

// duck interface on RandomState. ChunkMapMixin calls this for the real overworld only, so other dimensions with overworld noise settings stay untouched
public interface HarvestfallRegionRouter {
    void harvestfall$flattenRegions();
}
