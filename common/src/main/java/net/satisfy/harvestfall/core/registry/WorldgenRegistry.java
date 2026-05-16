package net.satisfy.harvestfall.core.registry;

import com.terraformersmc.biolith.api.biome.BiomePlacement;
import com.terraformersmc.biolith.api.surface.SurfaceGeneration;
import net.minecraft.world.level.biome.Climate;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.world.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.surface.HarvestfallSurfaceBuilder;

public final class WorldgenRegistry {

    public static void init() {
        registerPlacement();
        registerSurfaceRules();
    }

    private static void registerPlacement() {
        BiomePlacement.addOverworld(
                HarvestfallBiomeKeys.HARVESTFALL,
                Climate.parameters(
                        Climate.Parameter.span(0.35F, 0.82F),
                        Climate.Parameter.span(-0.20F, 0.20F),
                        Climate.Parameter.span(0.22F, 0.88F),
                        Climate.Parameter.span(0.62F, 1.00F),
                        Climate.Parameter.point(0.0F),
                        Climate.Parameter.span(-0.40F, 0.40F),
                        0.0F
                )
        );

        BiomePlacement.addOverworld(
                HarvestfallBiomeKeys.HARVESTFALL,
                Climate.parameters(
                        Climate.Parameter.span(0.40F, 0.90F),
                        Climate.Parameter.span(-0.35F, 0.10F),
                        Climate.Parameter.span(0.30F, 0.95F),
                        Climate.Parameter.span(0.55F, 0.92F),
                        Climate.Parameter.point(0.0F),
                        Climate.Parameter.span(-0.30F, 0.30F),
                        0.0F
                )
        );
    }

    private static void registerSurfaceRules() {
        SurfaceGeneration.addSurfaceBuilder(
                Harvestfall.identifier("harvestfall_surface"),
                new HarvestfallSurfaceBuilder().setBiomeKey(HarvestfallBiomeKeys.HARVESTFALL)
        );
    }
}