package net.satisfy.harvestfall.core.registry;

import com.terraformersmc.biolith.api.biome.BiomePlacement;
import com.terraformersmc.biolith.api.biome.sub.CriterionBuilder;
import com.terraformersmc.biolith.api.biome.sub.RatioTargets;
import com.terraformersmc.biolith.api.surface.SurfaceGeneration;
import net.minecraft.tags.BiomeTags;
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
        var warmTransition = CriterionBuilder.allOf(
                CriterionBuilder.ratioMax(RatioTargets.CENTER, 0.5f),
                CriterionBuilder.anyOf(
                        CriterionBuilder.neighbor(Biomes.SAVANNA),
                        CriterionBuilder.neighbor(Biomes.SAVANNA_PLATEAU),
                        CriterionBuilder.neighbor(Biomes.SUNFLOWER_PLAINS),
                        CriterionBuilder.neighbor(Biomes.PLAINS)
                ),
                CriterionBuilder.not(CriterionBuilder.neighbor(BiomeTags.IS_RIVER)),
                CriterionBuilder.not(CriterionBuilder.neighbor(BiomeTags.IS_OCEAN)),
                CriterionBuilder.not(CriterionBuilder.neighbor(BiomeTags.IS_BEACH)),
                CriterionBuilder.not(CriterionBuilder.neighbor(BiomeTags.IS_TAIGA))
        );

        BiomePlacement.addSubOverworld(Biomes.PLAINS, HarvestfallBiomeKeys.HARVESTFALL, warmTransition);
        BiomePlacement.addSubOverworld(Biomes.SUNFLOWER_PLAINS, HarvestfallBiomeKeys.HARVESTFALL, warmTransition);
        BiomePlacement.addSubOverworld(Biomes.SAVANNA, HarvestfallBiomeKeys.HARVESTFALL, warmTransition);
        BiomePlacement.addSubOverworld(Biomes.SAVANNA_PLATEAU, HarvestfallBiomeKeys.HARVESTFALL, warmTransition);
        BiomePlacement.addSubOverworld(Biomes.WINDSWEPT_SAVANNA, HarvestfallBiomeKeys.HARVESTFALL, warmTransition);
    }

    private static void registerSurfaceRules() {
        SurfaceGeneration.addSurfaceBuilder(
                Harvestfall.identifier("harvestfall_surface"),
                new HarvestfallSurfaceBuilder().setBiomeKey(HarvestfallBiomeKeys.HARVESTFALL)
        );
    }
}
