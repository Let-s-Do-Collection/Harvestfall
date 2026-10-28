package net.satisfy.harvestfall.core.registry;

import net.satisfy.foundation.compostable.FoundationCompostables;

import static net.satisfy.harvestfall.core.registry.ObjectRegistry.*;

public class CompostableRegistry {
    public static void init() {
        FoundationCompostables.low(MESQUITE_LEAVES, SAGEBRUSH, MESQUITE_SAPLING, GRAMA_GRASS, PARCHED_BULRUSH, BUFFALO_GRASS, HAY_PILE_CARPET);
        FoundationCompostables.medium(TALL_GRAMA_GRASS, TALL_PARCHED_BULRUSH, TALL_BUFFALO_GRASS);
        FoundationCompostables.high(SUNTHORN_BLOSSOM, STRAWFLOWER, DUSTBLOOM);
        FoundationCompostables.veryHigh(HAY_PILE, HAY_PILE_BLOCK);
    }
}
