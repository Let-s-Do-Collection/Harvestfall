package net.satisfy.harvestfall.core.registry;

import com.terraformersmc.biolith.api.biome.BiomePlacement;
import com.terraformersmc.biolith.api.surface.SurfaceGeneration;
import net.minecraft.world.level.biome.Biomes;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.world.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.surface.HarvestfallSurfaceBuilder;

public final class WorldgenRegistry {

    public static void init() {
        registerPlacement();
        registerSurfaceRules();
    }

    private static void registerPlacement() {
        BiomePlacement.replaceOverworld(Biomes.SAVANNA, HarvestfallBiomeKeys.HARVESTFALL, 0.325D);
        BiomePlacement.replaceOverworld(Biomes.PLAINS, HarvestfallBiomeKeys.HARVESTFALL, 0.225D);
    }

    private static void registerSurfaceRules() {
        SurfaceGeneration.addSurfaceBuilder(
                Harvestfall.identifier("harvestfall_surface"),
                new HarvestfallSurfaceBuilder().setBiomeKey(HarvestfallBiomeKeys.HARVESTFALL)
        );
    }
}