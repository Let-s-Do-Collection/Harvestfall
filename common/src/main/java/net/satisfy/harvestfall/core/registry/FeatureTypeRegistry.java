package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.world.placers.ScorchedFoliagePlacer;

public class FeatureTypeRegistry {
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACER_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.FOLIAGE_PLACER_TYPE);
    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATOR_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.TREE_DECORATOR_TYPE);

    public static final RegistrySupplier<FoliagePlacerType<ScorchedFoliagePlacer>> SCORCHED_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("scorched_foliage_placer", () -> new FoliagePlacerType<>(ScorchedFoliagePlacer.CODEC));

    public static void init() {
        FOLIAGE_PLACER_TYPES.register();
        TREE_DECORATOR_TYPES.register();
    }
}