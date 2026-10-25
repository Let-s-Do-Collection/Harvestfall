package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.world.feature.CalicheCairnFeature;
import net.satisfy.harvestfall.core.world.feature.FarmBuildingFeature;
import net.satisfy.harvestfall.core.world.feature.FarmMailboxFeature;
import net.satisfy.harvestfall.core.world.feature.FieldHayPileFeature;
import net.satisfy.harvestfall.core.world.feature.RoadWallFeature;
import net.satisfy.harvestfall.core.world.feature.WindbreakFeature;
import net.satisfy.harvestfall.core.world.placement.GroveNoisePlacement;
import net.satisfy.harvestfall.core.world.placers.ScorchedFoliagePlacer;
import net.satisfy.harvestfall.core.world.placers.MesquiteTrunkPlacer;

public class FeatureTypeRegistry {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.FEATURE);
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACER_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.FOLIAGE_PLACER_TYPE);
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACER_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.TRUNK_PLACER_TYPE);
    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATOR_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.TREE_DECORATOR_TYPE);
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.PLACEMENT_MODIFIER_TYPE);

    public static final RegistrySupplier<FoliagePlacerType<ScorchedFoliagePlacer>> SCORCHED_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("scorched_foliage_placer", () -> new FoliagePlacerType<>(ScorchedFoliagePlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<MesquiteTrunkPlacer>> MESQUITE_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("mesquite_trunk_placer", () -> new TrunkPlacerType<>(MesquiteTrunkPlacer.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ROAD_WALL = FEATURES.register("road_wall", () -> new RoadWallFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FARM_MAILBOX = FEATURES.register("farm_mailbox", () -> new FarmMailboxFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FIELD_HAY_PILE = FEATURES.register("field_hay_pile", () -> new FieldHayPileFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CALICHE_CAIRN = FEATURES.register("caliche_cairn", () -> new CalicheCairnFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> WINDBREAK = FEATURES.register("windbreak", () -> new WindbreakFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FARM_BUILDING = FEATURES.register("farm_building", () -> new FarmBuildingFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<PlacementModifierType<GroveNoisePlacement>> GROVE_NOISE = PLACEMENT_MODIFIER_TYPES.register("grove_noise", () -> () -> GroveNoisePlacement.CODEC);

    public static void init() {
        FEATURES.register();
        FOLIAGE_PLACER_TYPES.register();
        TRUNK_PLACER_TYPES.register();
        TREE_DECORATOR_TYPES.register();
        PLACEMENT_MODIFIER_TYPES.register();
    }
}