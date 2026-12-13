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
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.world.feature.CalicheCairnFeature;
import net.satisfy.harvestfall.core.world.feature.FarmBuildingFeature;
import net.satisfy.harvestfall.core.world.feature.FarmMailboxFeature;
import net.satisfy.harvestfall.core.world.feature.FieldHayPileFeature;
import net.satisfy.harvestfall.core.world.feature.RoadWallFeature;
import net.satisfy.harvestfall.core.world.feature.StreetLampConfiguration;
import net.satisfy.harvestfall.core.world.feature.StreetLampFeature;
import net.satisfy.harvestfall.core.world.feature.TownStackFeature;
import net.satisfy.harvestfall.core.world.feature.WindbreakFeature;
import net.satisfy.harvestfall.core.world.placement.GroveNoisePlacement;
import net.satisfy.harvestfall.core.world.placers.ScorchedFoliagePlacer;
import net.satisfy.harvestfall.core.world.placers.MesquiteTrunkPlacer;
import net.satisfy.harvestfall.core.world.structure.KeepGroundProcessor;
import net.satisfy.harvestfall.core.world.structure.MineDecorationProcessor;
import net.satisfy.harvestfall.core.world.structure.MineLevelProcessor;
import net.satisfy.harvestfall.core.world.structure.MineOreVeinProcessor;
import net.satisfy.harvestfall.core.world.structure.MinePaletteProcessor;
import net.satisfy.harvestfall.core.world.structure.MineStructure;
import net.satisfy.harvestfall.core.world.structure.SpotlightAimProcessor;

public class FeatureTypeRegistry {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.FEATURE);
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACER_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.FOLIAGE_PLACER_TYPE);
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACER_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.TRUNK_PLACER_TYPE);
    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATOR_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.TREE_DECORATOR_TYPE);
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.PLACEMENT_MODIFIER_TYPE);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.STRUCTURE_TYPE);
    public static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSOR_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.STRUCTURE_PROCESSOR);

    public static final RegistrySupplier<FoliagePlacerType<ScorchedFoliagePlacer>> SCORCHED_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("scorched_foliage_placer", () -> new FoliagePlacerType<>(ScorchedFoliagePlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<MesquiteTrunkPlacer>> MESQUITE_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("mesquite_trunk_placer", () -> new TrunkPlacerType<>(MesquiteTrunkPlacer.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ROAD_WALL = FEATURES.register("road_wall", () -> new RoadWallFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<StreetLampConfiguration>> STREET_LAMP = FEATURES.register("street_lamp", () -> new StreetLampFeature(StreetLampConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FARM_MAILBOX = FEATURES.register("farm_mailbox", () -> new FarmMailboxFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FIELD_HAY_PILE = FEATURES.register("field_hay_pile", () -> new FieldHayPileFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CALICHE_CAIRN = FEATURES.register("caliche_cairn", () -> new CalicheCairnFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> WINDBREAK = FEATURES.register("windbreak", () -> new WindbreakFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FARM_BUILDING = FEATURES.register("farm_building", () -> new FarmBuildingFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> TOWN_STACK = FEATURES.register("town_stack", () -> new TownStackFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<PlacementModifierType<GroveNoisePlacement>> GROVE_NOISE = PLACEMENT_MODIFIER_TYPES.register("grove_noise", () -> () -> GroveNoisePlacement.CODEC);
    public static final RegistrySupplier<StructureType<MineStructure>> MINE = STRUCTURE_TYPES.register("the_hollow_seam", () -> () -> MineStructure.CODEC);
    public static final RegistrySupplier<StructureProcessorType<MineDecorationProcessor>> MINE_DECORATION = STRUCTURE_PROCESSOR_TYPES.register("mine_decoration", () -> () -> MineDecorationProcessor.CODEC);
    public static final RegistrySupplier<StructureProcessorType<MineOreVeinProcessor>> MINE_ORE_VEIN = STRUCTURE_PROCESSOR_TYPES.register("mine_ore_vein", () -> () -> MineOreVeinProcessor.CODEC);
    public static final RegistrySupplier<StructureProcessorType<MinePaletteProcessor>> MINE_PALETTE = STRUCTURE_PROCESSOR_TYPES.register("mine_palette", () -> () -> MinePaletteProcessor.CODEC);
    public static final RegistrySupplier<StructureProcessorType<MineLevelProcessor>> MINE_LEVEL = STRUCTURE_PROCESSOR_TYPES.register("mine_level", () -> () -> MineLevelProcessor.CODEC);
    public static final RegistrySupplier<StructureProcessorType<SpotlightAimProcessor>> SPOTLIGHT_AIM = STRUCTURE_PROCESSOR_TYPES.register("spotlight_aim", () -> () -> SpotlightAimProcessor.CODEC);
    public static final RegistrySupplier<StructureProcessorType<KeepGroundProcessor>> KEEP_GROUND = STRUCTURE_PROCESSOR_TYPES.register("keep_ground", () -> () -> KeepGroundProcessor.CODEC);

    public static void init() {
        FEATURES.register();
        FOLIAGE_PLACER_TYPES.register();
        TRUNK_PLACER_TYPES.register();
        TREE_DECORATOR_TYPES.register();
        PLACEMENT_MODIFIER_TYPES.register();
        STRUCTURE_TYPES.register();
        STRUCTURE_PROCESSOR_TYPES.register();
    }
}