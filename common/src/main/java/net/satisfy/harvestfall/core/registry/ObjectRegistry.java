package net.satisfy.harvestfall.core.registry;

import net.satisfy.harvestfall.platform.PlatformHelper;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.*;

import net.satisfy.harvestfall.core.item.HarvestfallCompassItem;
import net.satisfy.harvestfall.core.item.BatteredHorseArmorItem;
import net.satisfy.harvestfall.core.item.BatteredAxeItem;
import net.satisfy.harvestfall.core.item.ChampagneBottleItem;
import net.satisfy.harvestfall.core.item.HarvestfallStewItem;
import net.satisfy.harvestfall.core.item.RunestoneItem;
import net.satisfy.harvestfall.core.item.TruesightGogglesItem;
import net.satisfy.harvestfall.core.item.ClueItem;
import net.satisfy.harvestfall.core.item.IWinButtonItem;
import net.satisfy.harvestfall.core.item.FlareGunItem;
import net.satisfy.harvestfall.core.item.ShockedArrowItem;
import net.satisfy.harvestfall.core.item.HomestoneItem;
import net.satisfy.harvestfall.core.item.RaiderTorchItem;
import net.satisfy.harvestfall.core.item.HighOrderLetterItem;
import net.satisfy.harvestfall.core.item.TornJournalPageItem;
import net.satisfy.harvestfall.core.util.HarvestfallUtil;
import net.satisfy.harvestfall.core.util.HarvestfallWoodType;
import net.satisfy.foundation.armor.TexturedArmorItem;
import net.satisfy.foundation.block.CabinetBlock;
import net.satisfy.foundation.block.DresserBlock;
import net.satisfy.foundation.block.WardrobeBlock;
import net.satisfy.foundation.wood.WoodBoatItem;
import net.satisfy.foundation.wood.WoodCeilingHangingSignBlock;
import net.satisfy.foundation.wood.WoodStandingSignBlock;
import net.satisfy.foundation.wood.WoodWallHangingSignBlock;
import net.satisfy.foundation.wood.WoodWallSignBlock;
import dev.architectury.core.item.ArchitecturySpawnEggItem;
import net.satisfy.harvestfall.core.item.DustChargeItem;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ObjectRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.BLOCK);
    public static final Registrar<Block> BLOCK_REGISTRAR = BLOCKS.getRegistrar();
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.ITEM);
    public static final Registrar<Item> ITEM_REGISTRAR = ITEMS.getRegistrar();

    public static final TreeGrower MESQUITE_TREE = new TreeGrower("mesquite_tree", Optional.empty(), Optional.of(configuredFeatureKey("mesquite_tree")), Optional.empty());

    public static final RegistrySupplier<Block> CALICHE = registerBlockWithBlockItem("caliche", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> CALICHE_STAIRS = registerBlockWithBlockItem("caliche_stairs", () -> new StairBlock(CALICHE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CALICHE.get())));
    public static final RegistrySupplier<Block> CALICHE_SLAB = registerBlockWithBlockItem("caliche_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CALICHE.get())));
    public static final RegistrySupplier<Block> CALICHE_WALL = registerBlockWithBlockItem("caliche_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CALICHE.get())));
    public static final RegistrySupplier<Block> COBBLED_CALICHE = registerBlockWithBlockItem("cobbled_caliche", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> COBBLED_CALICHE_STAIRS = registerBlockWithBlockItem("cobbled_caliche_stairs", () -> new StairBlock(COBBLED_CALICHE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CALICHE.get())));
    public static final RegistrySupplier<Block> COBBLED_CALICHE_SLAB = registerBlockWithBlockItem("cobbled_caliche_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_CALICHE.get())));
    public static final RegistrySupplier<Block> COBBLED_CALICHE_WALL = registerBlockWithBlockItem("cobbled_caliche_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_CALICHE.get())));
    public static final RegistrySupplier<Block> CHISELED_CALICHE = registerBlockWithBlockItem("chiseled_caliche", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> CALICHE_BRICKS = registerBlockWithBlockItem("caliche_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> CALICHE_BRICK_STAIRS = registerBlockWithBlockItem("caliche_brick_stairs", () -> new StairBlock(CALICHE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CALICHE.get())));
    public static final RegistrySupplier<Block> CALICHE_BRICK_SLAB = registerBlockWithBlockItem("caliche_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CALICHE_BRICKS.get())));
    public static final RegistrySupplier<Block> CALICHE_BRICK_WALL = registerBlockWithBlockItem("caliche_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CALICHE_BRICKS.get())));
    public static final RegistrySupplier<Block> CRACKED_CALICHE_BRICKS = registerBlockWithBlockItem("cracked_caliche_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> POLISHED_CALICHE = registerBlockWithBlockItem("polished_caliche", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> PARCHED_PLASTER = registerBlockWithBlockItem("parched_plaster", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> CROSS_TIMBERED_PARCHED_PLASTER = registerBlockWithBlockItem("cross_timbered_parched_plaster", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> DIAGONAL_TIMBERED_PARCHED_PLASTER = registerBlockWithBlockItem("diagonal_timbered_parched_plaster", () -> new GlazedTerracottaBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> GRID_TIMBERED_PARCHED_PLASTER = registerBlockWithBlockItem("grid_timbered_parched_plaster", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> FRAMED_PARCHED_PLASTER = registerBlockWithBlockItem("framed_parched_plaster", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> CALICHE_RUBBLE = registerBlockWithBlockItem("caliche_rubble", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)));
    public static final RegistrySupplier<Block> CALICHE_RUBBLE_FOUNDATION = registerBlockWithBlockItem("caliche_rubble_foundation", () -> new FoundationBlock(CALICHE_RUBBLE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).noOcclusion()));
    public static final RegistrySupplier<Block> CALICHE_RUBBLE_STAIRS = registerBlockWithBlockItem("caliche_rubble_stairs", () -> new StairBlock(CALICHE_RUBBLE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CALICHE_RUBBLE.get())));
    public static final RegistrySupplier<Block> CALICHE_RUBBLE_SLAB = registerBlockWithBlockItem("caliche_rubble_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CALICHE_RUBBLE.get())));
    public static final RegistrySupplier<Block> CALICHE_RUBBLE_WALL = registerBlockWithBlockItem("caliche_rubble_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(CALICHE_RUBBLE.get())));
    public static final RegistrySupplier<Block> PARCHED_SHINGLES = registerBlockWithBlockItem("parched_shingles", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(SoundType.WOOD).strength(2.0f, 3.0f).mapColor(MapColor.SAND)));
    public static final RegistrySupplier<Block> PARCHED_SHINGLE_STAIRS = registerBlockWithBlockItem("parched_shingle_stairs", () -> new StairBlock(PARCHED_SHINGLES.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)));
    public static final RegistrySupplier<Block> PARCHED_SHINGLE_SLAB = registerBlockWithBlockItem("parched_shingle_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)));
    public static final RegistrySupplier<Block> DUSTCLAY_BRICKS = registerBlockWithBlockItem("dustclay_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> POLISHED_DUSTCLAY_BRICKS = registerBlockWithBlockItem("polished_dustclay_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> POLISHED_DUSTCLAY_BRICK_STAIRS = registerBlockWithBlockItem("polished_dustclay_brick_stairs", () -> new StairBlock(POLISHED_DUSTCLAY_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> DUSTCLAY_BRICK_STAIRS = registerBlockWithBlockItem("dustclay_brick_stairs", () -> new StairBlock(DUSTCLAY_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> DUSTCLAY_BRICK_SLAB = registerBlockWithBlockItem("dustclay_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> DUSTCLAY_BRICK_FOUNDATION = registerBlockWithBlockItem("dustclay_brick_foundation", () -> new FoundationBlock(DUSTCLAY_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS).noOcclusion()));
    public static final RegistrySupplier<Block> DUSTCLAY_BRICK_WALL = registerBlockWithBlockItem("dustclay_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> POLISHED_DUSTCLAY_BRICK_SLAB = registerBlockWithBlockItem("polished_dustclay_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> POLISHED_DUSTCLAY_BRICK_WALL = registerBlockWithBlockItem("polished_dustclay_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> LOCKED_DUSTCLAY_BRICKS = registerBlockWithBlockItem("locked_dustclay_bricks", () -> new Block(locked(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> LOCKED_POLISHED_DUSTCLAY_BRICKS = registerBlockWithBlockItem("locked_polished_dustclay_bricks", () -> new Block(locked(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> LOCKED_DUSTCLAY_BRICK_SLAB = registerBlockWithBlockItem("locked_dustclay_brick_slab", () -> new SlabBlock(locked(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> LOCKED_DUSTCLAY_BRICK_WALL = registerBlockWithBlockItem("locked_dustclay_brick_wall", () -> new WallBlock(locked(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> LOCKED_POLISHED_DUSTCLAY_BRICK_SLAB = registerBlockWithBlockItem("locked_polished_dustclay_brick_slab", () -> new SlabBlock(locked(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> LOCKED_POLISHED_DUSTCLAY_BRICK_WALL = registerBlockWithBlockItem("locked_polished_dustclay_brick_wall", () -> new WallBlock(locked(Blocks.DEEPSLATE_BRICKS)));
    public static final RegistrySupplier<Block> RUSTY_METAL_BLOCK = registerBlockWithBlockItem("rusty_metal_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final RegistrySupplier<Block> CUT_RUSTY_METAL = registerBlockWithBlockItem("cut_rusty_metal", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final RegistrySupplier<Block> CUT_RUSTY_METAL_STAIRS = registerBlockWithBlockItem("cut_rusty_metal_stairs", () -> new StairBlock(CUT_RUSTY_METAL.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CUT_RUSTY_METAL.get())));
    public static final RegistrySupplier<Block> CUT_RUSTY_METAL_SLAB = registerBlockWithBlockItem("cut_rusty_metal_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(CUT_RUSTY_METAL.get())));
    public static final RegistrySupplier<Block> RUSTY_METAL_FENCE = registerBlockWithBlockItem("rusty_metal_fence", () -> new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).strength(5.0f, 6.0f).sound(SoundType.COPPER_GRATE).requiresCorrectToolForDrops()));
    public static final RegistrySupplier<Block> MOSSY_CALICHE_BRICKS = registerBlockWithBlockItem("mossy_caliche_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> MOSSY_CALICHE_BRICK_STAIRS = registerBlockWithBlockItem("mossy_caliche_brick_stairs", () -> new StairBlock(MOSSY_CALICHE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CALICHE.get())));
    public static final RegistrySupplier<Block> MOSSY_CALICHE_BRICK_SLAB = registerBlockWithBlockItem("mossy_caliche_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_CALICHE_BRICKS.get())));
    public static final RegistrySupplier<Block> MOSSY_CALICHE_BRICK_WALL = registerBlockWithBlockItem("mossy_caliche_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_CALICHE_BRICKS.get())));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_CALICHE = registerBlockWithBlockItem("mossy_cobbled_caliche", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_CALICHE_STAIRS = registerBlockWithBlockItem("mossy_cobbled_caliche_stairs", () -> new StairBlock(MOSSY_CALICHE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(CALICHE.get())));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_CALICHE_SLAB = registerBlockWithBlockItem("mossy_cobbled_caliche_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_CALICHE_BRICKS.get())));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_CALICHE_WALL = registerBlockWithBlockItem("mossy_cobbled_caliche_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_CALICHE_BRICKS.get())));
    public static final RegistrySupplier<Block> MESQUITE_LOG = registerBlockWithBlockItem("mesquite_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> MESQUITE_WOOD = registerBlockWithBlockItem("mesquite_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> STRIPPED_MESQUITE_WOOD = registerBlockWithBlockItem("stripped_mesquite_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> STRIPPED_MESQUITE_LOG = registerBlockWithBlockItem("stripped_mesquite_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> MESQUITE_PLANKS = registerBlockWithBlockItem("mesquite_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(SoundType.WOOD).strength(2.0f, 3.0f).mapColor(MapColor.COLOR_BLACK)));
    public static final RegistrySupplier<Block> MESQUITE_STAIRS = registerBlockWithBlockItem("mesquite_stairs", () -> new StairBlock(MESQUITE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)));
    public static final RegistrySupplier<Block> MESQUITE_PRESSURE_PLATE = registerBlockWithBlockItem("mesquite_pressure_plate", () -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().noCollission().strength(0.5f).sound(SoundType.WOOD).mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor())));
    public static final RegistrySupplier<Block> MESQUITE_DOOR = registerBlockWithBlockItem("mesquite_door", () -> new DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.WOOD).noOcclusion().mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor())));
    public static final RegistrySupplier<Block> MESQUITE_FENCE_GATE = registerBlockWithBlockItem("mesquite_fence_gate", () -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD).mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor())));
    public static final RegistrySupplier<Block> MESQUITE_BUTTON = registerBlockWithBlockItem("mesquite_button", () -> woodenButton(FeatureFlags.VANILLA));
    public static final RegistrySupplier<Block> MESQUITE_SLAB = registerBlockWithBlockItem("mesquite_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)));
    public static final RegistrySupplier<Block> MESQUITE_TRAPDOOR = registerBlockWithBlockItem("mesquite_trapdoor", () -> new TrapDoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)));
    public static final RegistrySupplier<Block> MESQUITE_FENCE = registerBlockWithBlockItem("mesquite_fence", () -> new FenceBlock(BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MESQUITE_BEAM = registerBlockWithBlockItem("mesquite_beam", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> MESQUITE_BOARD = registerBlockWithBlockItem("mesquite_board", () -> new WoodenBoardBlock());
    public static final RegistrySupplier<Block> MESQUITE_PILLAR = registerBlockWithBlockItem("mesquite_pillar", () -> new PillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final RegistrySupplier<Block> MESQUITE_RAILING = registerBlockWithBlockItem("mesquite_railing", () -> new RailingBlock(MESQUITE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));
    public static final RegistrySupplier<Block> MESQUITE_SUPPORT = registerBlockWithBlockItem("mesquite_support", () -> new SupportBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final RegistrySupplier<Block> RUSTY_LADDER = registerBlockWithBlockItem("rusty_ladder", () -> new RustyLadderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LADDER).sound(SoundType.METAL).strength(1.0F)));
    public static final RegistrySupplier<Block> MESQUITE_SIGN = registerBlockWithoutItem("mesquite_sign", () -> new WoodStandingSignBlock(HarvestfallWoodType.MESQUITE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN), EntityTypeRegistry.MOD_SIGN));
    public static final RegistrySupplier<Block> MESQUITE_WALL_SIGN = registerBlockWithoutItem("mesquite_wall_sign", () -> new WoodWallSignBlock(HarvestfallWoodType.MESQUITE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN), EntityTypeRegistry.MOD_SIGN));
    public static final RegistrySupplier<Block> MESQUITE_HANGING_SIGN = registerBlockWithoutItem("mesquite_hanging_sign", () -> new WoodCeilingHangingSignBlock(HarvestfallWoodType.MESQUITE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN), EntityTypeRegistry.MOD_HANGING_SIGN));
    public static final RegistrySupplier<Block> MESQUITE_WALL_HANGING_SIGN = registerBlockWithoutItem("mesquite_wall_hanging_sign", () -> new WoodWallHangingSignBlock(HarvestfallWoodType.MESQUITE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN), EntityTypeRegistry.MOD_HANGING_SIGN));
    public static final RegistrySupplier<Block> MESQUITE_WINDOW_PANE = registerBlockWithBlockItem("mesquite_window_pane", () -> new WindowBlock(BlockBehaviour.Properties.of().strength(0.2f).randomTicks().sound(SoundType.GLASS).noOcclusion().isViewBlocking((state, world, pos) -> false).isSuffocating((state, world, pos) -> false).mapColor(MapColor.GRASS).pushReaction(PushReaction.IGNORE)));
    public static final RegistrySupplier<Block> RUSTY_ARCHED_WINDOW = registerBlockWithBlockItem("rusty_arched_window", () -> new RustyArchedWindowBlock(BlockBehaviour.Properties.of().strength(0.3f).sound(SoundType.GLASS).noOcclusion().isViewBlocking((state, world, pos) -> false).isSuffocating((state, world, pos) -> false).mapColor(MapColor.STONE).pushReaction(PushReaction.IGNORE)));
    public static final RegistrySupplier<Block> MESQUITE_LEAVES = registerBlockWithBlockItem("mesquite_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.of().strength(0.2f).randomTicks().sound(SoundType.GRASS).noOcclusion().isViewBlocking((state, world, pos) -> false).isSuffocating((state, world, pos) -> false).mapColor(MapColor.GRASS)));
    public static final RegistrySupplier<Block> SAGEBRUSH = registerBlockWithBlockItem("sagebrush", () -> new SagebrushBlock(BlockBehaviour.Properties.of().strength(0.2f).randomTicks().sound(SoundType.GRASS).noOcclusion().isViewBlocking((state, world, pos) -> false).isSuffocating((state, world, pos) -> false).mapColor(MapColor.GRASS)));
    public static final RegistrySupplier<Block> MESQUITE_SAPLING = registerBlockWithBlockItem("mesquite_sapling", () -> new SaplingBlock(MESQUITE_TREE, BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_SAPLING)));
    public static final RegistrySupplier<Block> HAY_PILE = registerBlockWithBlockItem("hay_pile", () -> new HayPileBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK)));
    public static final RegistrySupplier<Block> HAY_PILE_CARPET = registerBlockWithBlockItem("hay_pile_carpet", () -> new HayPileCarpetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK)));
    public static final RegistrySupplier<Block> HAY_PILE_BLOCK = registerBlockWithBlockItem("hay_pile_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK).sound(SoundType.GRASS)));
    public static final RegistrySupplier<Block> PAPER_STACK = registerBlockWithBlockItem("paper_stack", () -> new PaperStackBlock(BlockBehaviour.Properties.of().instabreak().noOcclusion().mapColor(MapColor.WOOL).ignitedByLava().pushReaction(PushReaction.DESTROY).sound(new SoundType(1.0F, 1.0F, SoundEventRegistry.PAPER_STACK_BREAK.get(), SoundEvents.WOOL_STEP, SoundEvents.WOOL_PLACE, SoundEvents.WOOL_HIT, SoundEvents.WOOL_FALL))));
    public static final RegistrySupplier<Block> PIPE = registerBlockWithBlockItem("pipe", () -> new WaterPipeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion()));
    public static final RegistrySupplier<Block> PIPE_CLAMP = registerBlockWithBlockItem("pipe_clamp", () -> new PipeClampBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion()));
    public static final RegistrySupplier<Block> PIPE_SUPPORT = registerBlockWithBlockItem("pipe_support", () -> new PipeSupportBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion()));
    public static final RegistrySupplier<Block> WATER_PUMP = registerBlockWithBlockItem("water_pump", () -> new WaterPumpBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion()));
    public static final RegistrySupplier<Block> WATER_TANK = registerBlockWithBlockItem("water_tank", () -> new WaterTankBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final RegistrySupplier<Block> WATER_TROUGH = registerBlockWithBlockItem("water_trough", () -> new WaterTroughBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));
    public static final RegistrySupplier<Block> PARCHED_DIRT = registerBlockWithBlockItem("parched_dirt", () -> new ParchedDirtBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));
    public static final RegistrySupplier<Block> COARSE_PARCHED_DIRT = registerBlockWithBlockItem("coarse_parched_dirt", () -> new CoarseParchedDirtBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COARSE_DIRT)));
    public static final RegistrySupplier<Block> PARCHED_LOAM = registerBlockWithBlockItem("parched_loam", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY)));
    public static final RegistrySupplier<Block> PARCHED_DIRT_PATH = registerBlockWithBlockItem("parched_dirt_path", () -> new ParchedDirtPathBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT_PATH)));
    public static final RegistrySupplier<Block> PARCHED_DIRT_SLAB = registerBlockWithBlockItem("parched_dirt_slab", () -> new ParchedDirtSlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));
    public static final RegistrySupplier<Block> PARCHED_DIRT_PATH_SLAB = registerBlockWithBlockItem("parched_dirt_path_slab", () -> new ParchedDirtPathSlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT_PATH).isViewBlocking((blockState, blockGetter, blockPos) -> false).isSuffocating((blockState, blockGetter, blockPos) -> false)));
    public static final RegistrySupplier<Block> PARCHED_FARMLAND = registerBlockWithBlockItem("parched_farmland", () -> new ParchedFarmlandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FARMLAND)));
    public static final RegistrySupplier<Block> SPENT_FARMLAND = registerBlockWithBlockItem("spent_farmland", () -> new SpentFarmlandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FARMLAND)));

    public static final RegistrySupplier<Block> WEATHERED_SMOKEHOUSE = registerBlockWithBlockItem("weathered_smokehouse", () -> new WeatheredSmokehouseBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMOKER)));
    public static final RegistrySupplier<Block> WINDOWSILL_LEDGE = registerBlockWithBlockItem("windowsill_ledge", () -> new WindowsillLedgeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1.5F, 3.0F).noOcclusion()));
    public static final RegistrySupplier<Block> MAILBOX = registerBlockWithBlockItem("mailbox", () -> new MailBoxBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final RegistrySupplier<Block> MESQUITE_TABLE = registerBlockWithBlockItem("mesquite_table", () -> new TableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).pushReaction(PushReaction.IGNORE)));
    public static final RegistrySupplier<Block> SADDLE_RACK = registerBlockWithBlockItem("saddle_rack", () -> new SaddleRackBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().pushReaction(PushReaction.IGNORE)));
    public static final RegistrySupplier<Block> MESQUITE_CHAIR = registerBlockWithBlockItem("mesquite_chair", () -> new MesquiteChairBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).pushReaction(PushReaction.IGNORE)));
    public static final RegistrySupplier<Block> MESQUITE_CABINET = registerBlockWithBlockItem("mesquite_cabinet", () -> new CabinetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS), EntityTypeRegistry.CABINET, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundEvents.WOODEN_TRAPDOOR_CLOSE));
    public static final RegistrySupplier<Block> MESQUITE_BAR = registerBlockWithBlockItem("mesquite_bar", () -> new BarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS), EntityTypeRegistry.CABINET, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundEvents.WOODEN_TRAPDOOR_CLOSE));
    public static final RegistrySupplier<Block> MESQUITE_WARDROBE = registerBlockWithBlockItem("mesquite_wardrobe", () -> new WardrobeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(SoundType.WOOD), EntityTypeRegistry.WARDROBE));
    public static final RegistrySupplier<Block> SETTLERS_BED = registerBlockWithBlockItem("settlers_bed", () -> new SettlersBedBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.YELLOW_BED).sound(SoundType.GRASS).noOcclusion()));
    public static final RegistrySupplier<Block> MESQUITE_SIDEBOARD = registerBlockWithBlockItem("mesquite_sideboard", () -> new DresserBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.0F, 3.0F), EntityTypeRegistry.CABINET, () -> SoundEvents.WOODEN_TRAPDOOR_OPEN, () -> SoundEvents.WOODEN_TRAPDOOR_CLOSE));
    public static final RegistrySupplier<Block> HARVEST_BELL = registerBlockWithBlockItem("harvest_bell", () -> new HarvestBellBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BELL).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final RegistrySupplier<Block> WINDMILL_BEARING = registerBlockWithBlockItem("windmill_bearing", () -> new WindmillBearingBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.5F)));
    public static final RegistrySupplier<Block> WINDMILL_SAIL = registerBlockWithBlockItem("windmill_sail", () -> new WindmillSailBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(0.8F).noOcclusion()));
    public static final RegistrySupplier<Block> RAID_DECK = registerBlockWithBlockItem("raid_deck", () -> new RaidDeckBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JUKEBOX).strength(-1.0F, 3600000.0F).noLootTable().noOcclusion()));
    public static final RegistrySupplier<Block> WIND_VANE = registerBlockWithBlockItem("wind_vane", () -> new WindVaneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).strength(2.0F, 6.0F).noOcclusion()));
    public static final RegistrySupplier<Block> HOEDOWN_FLOOR = registerBlockWithBlockItem("hoedown_floor", () -> new HoedownFloorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final RegistrySupplier<Block> SPOTLIGHT = registerBlockWithBlockItem("spotlight", () -> new SpotlightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F).noOcclusion().lightLevel(state -> 6)));
    public static final RegistrySupplier<Block> WARNING_LIGHT = registerBlockWithBlockItem("warning_light", () -> new WarningLightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F).noOcclusion().lightLevel(state -> !state.getValue(WarningLightBlock.LIT) ? 0 : state.getValue(WarningLightBlock.FLASH) ? 15 : 6)));
    public static final RegistrySupplier<Block> CANDELABRA = registerBlockWithBlockItem("candelabra", () -> new CandelabraBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).strength(2.0F, 6.0F).noOcclusion().lightLevel(CandelabraBlock::lightLevel)));
    public static final RegistrySupplier<Block> CANDLELIT_LANTERN = registerBlockWithBlockItem("candlelit_lantern", () -> new CandlelitLanternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).noOcclusion().lightLevel(CandlelitLanternBlock::lightLevel)));
    public static final RegistrySupplier<Block> TRANSFORMER = registerBlockWithBlockItem("transformer", () -> new TransformerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F).noOcclusion().lightLevel(state -> state.getValue(TransformerBlock.ACTIVE) ? 4 : 0)));
    public static final RegistrySupplier<Block> WARD_BEACON = registerBlockWithBlockItem("ward_beacon", () -> new WardBeaconBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEACON).strength(-1.0F, 3600000.0F).noLootTable().lightLevel(state -> 12)));
    public static final RegistrySupplier<Block> BIG_RED_BUTTON = registerBlockWithBlockItem("big_red_button", () -> new BigRedButtonBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F).noLootTable().noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(state -> state.getValue(BigRedButtonBlock.POWERED) ? 7 : 3)));
    public static final RegistrySupplier<Block> BIG_BLUE_BUTTON = registerBlockWithBlockItem("big_blue_button", () -> new BigBlueButtonBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F).noLootTable().noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(state -> state.getValue(BigBlueButtonBlock.POWERED) ? 7 : 3)));
    public static final RegistrySupplier<Block> RAPPEL_ANCHOR = registerBlockWithBlockItem("rappel_anchor", () -> new RappelAnchorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHAIN).noLootTable().noOcclusion()));
    public static final RegistrySupplier<Block> RAPPEL_TRIGGER = registerBlockWithBlockItem("rappel_trigger", () -> new RappelTriggerBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().noOcclusion().strength(-1.0F, 3600000.0F).pushReaction(PushReaction.BLOCK)));
    public static final RegistrySupplier<Block> RAPPEL_ROPE = registerBlockWithoutItem("rappel_rope", () -> new RappelRopeBlock(BlockBehaviour.Properties.of().noCollission().noLootTable().noOcclusion().instabreak().sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)));
    public static final RegistrySupplier<Block> CAVE_IN_TRIGGER = registerBlockWithBlockItem("cave_in_trigger", () -> new CaveInTriggerBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().noOcclusion().strength(-1.0F, 3600000.0F).pushReaction(PushReaction.BLOCK)));
    public static final RegistrySupplier<Block> AMBUSH_TRIGGER = registerBlockWithBlockItem("ambush_trigger", () -> new AmbushTriggerBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().noOcclusion().strength(-1.0F, 3600000.0F).pushReaction(PushReaction.BLOCK)));
    public static final RegistrySupplier<Block> IRONWARDEN_SPAWN = registerBlockWithBlockItem("ironwarden_spawn", () -> new IronwardenSpawnBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().noOcclusion().strength(-1.0F, 3600000.0F).pushReaction(PushReaction.BLOCK)));
    public static final RegistrySupplier<Block> TERMINAL = registerBlockWithBlockItem("terminal", () -> new TerminalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().lightLevel(state -> 6)));
    public static final RegistrySupplier<Block> REDSTONE_CABLE = registerBlockWithBlockItem("redstone_cable", () -> new RedstoneCableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_WIRE).sound(SoundType.WOOL)));
    public static final RegistrySupplier<Block> MOUNTED_REDSTONE_CABLE = registerBlockWithoutItem("mounted_redstone_cable", () -> new MountedRedstoneCableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_WIRE).sound(SoundType.WOOL)));
    public static final RegistrySupplier<Block> DISCO_BALL = registerBlockWithBlockItem("disco_ball", () -> new DiscoBallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.5F, 3.0F).sound(SoundType.GLASS).noOcclusion()));
    public static final RegistrySupplier<Block> SLIDING_GLASS_DOOR = registerBlockWithBlockItem("sliding_glass_door", () -> new SlidingGlassDoorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_DOOR).strength(5.0F, 6.0F).sound(SoundType.GLASS).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final RegistrySupplier<Block> MESQUITE_SHUTTER = registerBlockWithBlockItem("mesquite_shutter", () -> new ShutterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR).strength(2.0F, 3.0F).noOcclusion()));
    public static final RegistrySupplier<Block> SLIDING_BARN_DOOR = registerBlockWithBlockItem("sliding_barn_door", () -> new SlidingBarnDoorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR).strength(2.0F, 3.0F).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final RegistrySupplier<Block> STEAM_GRATE = registerBlockWithBlockItem("steam_grate", () -> new SteamGrateBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F).noOcclusion().sound(SoundType.COPPER_GRATE)));
    public static final RegistrySupplier<Block> RUST_BANDED_DOOR = registerBlockWithBlockItem("rust_banded_door", () -> new DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR).noOcclusion()));
    public static final RegistrySupplier<Block> LOCKED_RUST_BANDED_DOOR = registerBlockWithBlockItem("locked_rust_banded_door", () -> new LockedRustBandedDoorBlock(locked(Blocks.OAK_DOOR).noOcclusion()));
    public static final RegistrySupplier<Block> RUSTY_METAL_DOOR = registerBlockWithBlockItem("rusty_metal_door", () -> new DoorBlock(BlockSetType.COPPER, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_DOOR).noOcclusion()));
    public static final RegistrySupplier<Block> SETTLERS_BOWL = registerBlockWithBlockItem("settlers_bowl", () -> new SettlersBowlBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(0.5F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Block> SUNTHORN_BLOSSOM = registerBlockWithBlockItem("sunthorn_blossom", () -> new TallGrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY)));
    public static final RegistrySupplier<Block> STRAWFLOWER = registerBlockWithBlockItem("strawflower", () -> new FlowerBlock(MobEffects.REGENERATION, 8.0F, BlockBehaviour.Properties.ofFullCopy(Blocks.OXEYE_DAISY)));
    public static final RegistrySupplier<Block> DUSTBLOOM = registerBlockWithBlockItem("dustbloom", () -> new FlowerBlock(MobEffects.FIRE_RESISTANCE, 4.0F, BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY)));
    public static final RegistrySupplier<Block> POTTED_SUNTHORN_BLOSSOM = registerBlockWithoutItem("potted_sunthorn_blossom", () -> new FlowerPotBlock(SUNTHORN_BLOSSOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_FERN)));
    public static final RegistrySupplier<Block> POTTED_STRAWFLOWER = registerBlockWithoutItem("potted_strawflower", () -> new FlowerPotBlock(STRAWFLOWER.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OXEYE_DAISY)));
    public static final RegistrySupplier<Block> POTTED_DUSTBLOOM = registerBlockWithoutItem("potted_dustbloom", () -> new FlowerPotBlock(DUSTBLOOM.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY)));
    public static final RegistrySupplier<Block> POTTED_MESQUITE_SAPLING = registerBlockWithoutItem("potted_mesquite_sapling", () -> new FlowerPotBlock(MESQUITE_SAPLING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_SPRUCE_SAPLING)));
    public static final RegistrySupplier<Block> GRAMA_GRASS = registerBlockWithBlockItem("grama_grass", () -> new TallGrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS)));
    public static final RegistrySupplier<Block> TALL_GRAMA_GRASS = registerBlockWithBlockItem("tall_grama_grass", () -> new DoublePlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS)));
    public static final RegistrySupplier<Block> PARCHED_BULRUSH = registerBlockWithBlockItem("parched_bulrush", () -> new ParchedBulrushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS)));
    public static final RegistrySupplier<Block> TALL_PARCHED_BULRUSH = registerBlockWithBlockItem("tall_parched_bulrush", () -> new TallParchedBulrushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS)));
    public static final RegistrySupplier<Block> BUFFALO_GRASS = registerBlockWithBlockItem("buffalo_grass", () -> new TallGrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CORNFLOWER)));
    public static final RegistrySupplier<Block> TALL_BUFFALO_GRASS = registerBlockWithBlockItem("tall_buffalo_grass", () -> new DoublePlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS)));
    public static final RegistrySupplier<Block> BATTERED_BANNER = registerBlockWithBlockItem("battered_banner", () -> new BatteredBannerBlock(BlockBehaviour.Properties.of().strength(1F).instrument(NoteBlockInstrument.BASS).noCollission().sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> BATTERED_WALL_BANNER = registerBlockWithoutItem("battered_wall_banner", () -> new BatteredWallBannerBlock(BlockBehaviour.Properties.of().strength(1F).instrument(NoteBlockInstrument.BASS).noCollission().sound(SoundType.WOOD)));
    public static final RegistrySupplier<Item> BATTERED_HELMET = registerItem("battered_helmet", () -> new TexturedArmorItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.BATTERED), ArmorItem.Type.HELMET, getSettings().durability(ArmorItem.Type.HELMET.getDurability(20)), Harvestfall.identifier("textures/models/armor/battered.png")));
    public static final RegistrySupplier<Item> BATTERED_CHESTPLATE = registerItem("battered_chestplate", () -> new TexturedArmorItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.BATTERED), ArmorItem.Type.CHESTPLATE, getSettings().durability(ArmorItem.Type.CHESTPLATE.getDurability(20)), Harvestfall.identifier("textures/models/armor/battered.png")));
    public static final RegistrySupplier<Item> BATTERED_LEGGINGS = registerItem("battered_leggings", () -> new TexturedArmorItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.BATTERED), ArmorItem.Type.LEGGINGS, getSettings().durability(ArmorItem.Type.LEGGINGS.getDurability(20)), Harvestfall.identifier("textures/models/armor/battered.png")));
    public static final RegistrySupplier<Item> BATTERED_BOOTS = registerItem("battered_boots", () -> new TexturedArmorItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.BATTERED), ArmorItem.Type.BOOTS, getSettings().durability(ArmorItem.Type.BOOTS.getDurability(20)), Harvestfall.identifier("textures/models/armor/battered.png")));
    public static final RegistrySupplier<Item> BATTERED_HORSE_ARMOR = registerItem("battered_horse_armor", () -> new BatteredHorseArmorItem(getSettings().stacksTo(1)));
    public static final RegistrySupplier<ClueItem> WEATHERED_CLUE = registerItem("weathered_clue", () -> new ClueItem(4, 2, getSettings().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistrySupplier<ClueItem> TORN_CLUE_LEFT = registerItem("torn_clue_left", () -> new ClueItem(0, 1, getSettings().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistrySupplier<ClueItem> TORN_CLUE_RIGHT = registerItem("torn_clue_right", () -> new ClueItem(1, 1, getSettings().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistrySupplier<ClueItem> RIDDLE_CLUE = registerItem("riddle_clue", () -> new ClueItem(0, 4, getSettings().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistrySupplier<Item> TORN_JOURNAL_PAGE = registerItem("torn_journal_page", () -> new TornJournalPageItem(getSettings().stacksTo(16)));
    public static final RegistrySupplier<Item> CRUMPLED_LETTER = registerItem("crumpled_letter", () -> new Item(getSettings().stacksTo(16)));
    public static final RegistrySupplier<Item> SEALED_HIGH_ORDER_LETTER = registerItem("sealed_high_order_letter", () -> new HighOrderLetterItem(true, getSettings().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistrySupplier<Item> HIGH_ORDER_LETTER = registerItem("high_order_letter", () -> new HighOrderLetterItem(false, getSettings().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistrySupplier<Item> RUSTY_PLATES = registerItem("rusty_plates", () -> new Item(getSettings()));
    public static final RegistrySupplier<Item> PARCHED_LOAM_BALL = registerItem("parched_loam_ball", () -> new Item(getSettings()));
    public static final RegistrySupplier<Item> DUSTCLAY_BRICK = registerItem("dustclay_brick", () -> new Item(getSettings()));
    public static final RegistrySupplier<Item> CELLAR_KEY = registerItem("cellar_key", () -> new Item(getSettings().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistrySupplier<Item> REAVERS_MARK = registerItem("reavers_mark", () -> new Item(getSettings().rarity(Rarity.EPIC)));
    public static final RegistrySupplier<Item> RAIDER_MASK = registerItem("raider_mask", () -> new TexturedArmorItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.RAIDER), ArmorItem.Type.HELMET, getSettings().durability(ArmorItem.Type.HELMET.getDurability(15)), Harvestfall.identifier("textures/models/armor/raider_mask.png")));
    public static final RegistrySupplier<Item> RAIDER_TORCH = registerItem("raider_torch", () -> new RaiderTorchItem(getSettings().stacksTo(16)));
    public static final RegistrySupplier<Item> SHOCKED_ARROW = registerItem("shocked_arrow", () -> new ShockedArrowItem(getSettings()));
    public static final RegistrySupplier<Item> FLARE_GUN = registerItem("flare_gun", () -> new FlareGunItem(getSettings().durability(8)));
    public static final RegistrySupplier<Item> HOMESTONE = registerItem("homestone", () -> new HomestoneItem(getSettings().durability(5).rarity(Rarity.EPIC)));
    public static final RegistrySupplier<Item> HARVESTFALL_COMPASS = registerItem("harvestfall_compass", () -> new HarvestfallCompassItem(getSettings().stacksTo(1)));
    public static final RegistrySupplier<Block> DROPPED_RAIDER_TORCH = registerBlockWithoutItem("dropped_raider_torch", () -> new DroppedRaiderTorchBlock(BlockBehaviour.Properties.of().noCollission().instabreak().sound(SoundType.WOOD).lightLevel(state -> 12).pushReaction(PushReaction.DESTROY)));
    public static final RegistrySupplier<Block> TORCH_LIGHT = registerBlockWithoutItem("torch_light", () -> new TorchLightBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().air().lightLevel(state -> 14).pushReaction(PushReaction.DESTROY)));
    public static final RegistrySupplier<Item> BATTERED_AXE = registerItem("battered_axe", () -> new BatteredAxeItem(getSettings()));
    public static final RegistrySupplier<RunestoneItem> SUNDERING_RUNESTONE = registerItem("sundering_runestone", () -> new RunestoneItem(EnchantmentRegistry.SUNDERING, getSettings().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistrySupplier<RunestoneItem> GEARBREAKER_RUNESTONE = registerItem("gearbreaker_runestone", () -> new RunestoneItem(EnchantmentRegistry.GEARBREAKER, getSettings().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistrySupplier<TruesightGogglesItem> TRUESIGHT_GOGGLES = registerItem("truesight_goggles", () -> new TruesightGogglesItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.TRUESIGHT_GOGGLES), getSettings().durability(ArmorItem.Type.HELMET.getDurability(15)).rarity(Rarity.EPIC), Harvestfall.identifier("textures/models/armor/truesight_goggles.png")));
    public static final RegistrySupplier<RunestoneItem> RAIDBREAKER_RUNESTONE = registerItem("raidbreaker_runestone", () -> new RunestoneItem(EnchantmentRegistry.RAIDBREAKER, getSettings().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistrySupplier<Item> HARVESTER_SPAWN_EGG = registerItem("harvester_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.HARVESTER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> STRAWLURKER_SPAWN_EGG = registerItem("strawlurker_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.STRAWLURKER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> CINDERRAIDER_SPAWN_EGG = registerItem("cinderraider_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.CINDERRAIDER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> IRONWARDEN_SPAWN_EGG = registerItem("ironwarden_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.IRONWARDEN, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> COURIER_SPAWN_EGG = registerItem("courier_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.COURIER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> HARROWER_SPAWN_EGG = registerItem("harrower_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.HARROWER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> RAIDER_SPAWN_EGG = registerItem("raider_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.RAIDER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> BIG_CHEESE_SPAWN_EGG = registerItem("big_cheese_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.BIG_CHEESE, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> RAVING_PILLAGER_SPAWN_EGG = registerItem("raving_pillager_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.RAVING_PILLAGER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> SPEAKER_SPAWN_EGG = registerItem("speaker_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.SPEAKER, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> DUST_CHARGE = registerItem("dust_charge", () -> new DustChargeItem(getSettings()));
    public static final RegistrySupplier<Item> DUST_DEVIL_SPAWN_EGG = registerItem("dust_devil_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.DUST_DEVIL, -1, -1, getSettings()));
    public static final RegistrySupplier<Item> HARVESTFALL_STEW = registerItem("harvestfall_stew", () -> new HarvestfallStewItem(getSettings().food(new FoodProperties.Builder().nutrition(PlatformHelper.getHarvestfallStewNutrition()).saturationModifier((float) PlatformHelper.getHarvestfallStewSaturation()).build())));
    public static final RegistrySupplier<Item> CHAMPAGNE_BOTTLE = registerItem("champagne_bottle", () -> new ChampagneBottleItem(getSettings().stacksTo(16)));
    public static final RegistrySupplier<Item> MUSIC_DISC_BASSAGEDDON = registerItem("music_disc_bassageddon", () -> new Item(getSettings().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, Harvestfall.identifier("bassageddon")))));
    public static final RegistrySupplier<Item> MUSIC_DISC_BAD_OMEN = registerItem("music_disc_bad_omen", () -> new Item(getSettings().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, Harvestfall.identifier("bad_omen")))));
    public static final RegistrySupplier<Item> MYSTERIOUS_TICKET = registerItem("mysterious_ticket", () -> new Item(getSettings().rarity(Rarity.EPIC)));
    public static final RegistrySupplier<Item> I_WIN_BUTTON = registerItem("i_win_button", () -> new IWinButtonItem(getSettings().stacksTo(1).rarity(Rarity.EPIC).craftRemainder(Items.DIAMOND)));
    public static final RegistrySupplier<Item> MESQUITE_SIGN_ITEM = registerItem("mesquite_sign", () -> new SignItem(getSettings().stacksTo(16), MESQUITE_SIGN.get(), MESQUITE_WALL_SIGN.get()));
    public static final RegistrySupplier<Item> MESQUITE_HANGING_SIGN_ITEM = registerItem("mesquite_hanging_sign", () -> new HangingSignItem(MESQUITE_HANGING_SIGN.get(), MESQUITE_WALL_HANGING_SIGN.get(), getSettings().stacksTo(16)));
    public static final RegistrySupplier<Item> MESQUITE_BOAT = registerItem("mesquite_boat", () -> new WoodBoatItem(EntityTypeRegistry.MESQUITE_BOAT, HarvestfallWoodType.MESQUITE_ID, getSettings().stacksTo(1)));
    public static final RegistrySupplier<Item> MESQUITE_CHEST_BOAT = registerItem("mesquite_chest_boat", () -> new WoodBoatItem(EntityTypeRegistry.MESQUITE_CHEST_BOAT, HarvestfallWoodType.MESQUITE_ID, getSettings().stacksTo(1)));

    public static void init() {
        BLOCKS.register();
        ITEMS.register();
    }

    public static Item.Properties getSettings(Consumer<Item.Properties> consumer) {
        Item.Properties settings = new Item.Properties();
        consumer.accept(settings);
        return settings;
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> configuredFeatureKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(Harvestfall.MOD_ID, name));
    }

    private static ButtonBlock woodenButton(FeatureFlag... featureFlags) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().noCollission().strength(0.5F).pushReaction(PushReaction.DESTROY);
        if (featureFlags.length > 0) {
            properties = properties.requiredFeatures(featureFlags);
        }

        return new ButtonBlock(BlockSetType.OAK, 30, properties);
    }

    private static BlockBehaviour.Properties locked(Block base) {
        return BlockBehaviour.Properties.ofFullCopy(base).strength(-1.0F, 3600000.0F).noLootTable().pushReaction(PushReaction.BLOCK);
    }

    public static Item.Properties getSettings() {
        return getSettings(settings -> {
        });
    }

    public static <T extends Item> RegistrySupplier<T> registerItem(String path, Supplier<T> itemSupplier) {
        return HarvestfallUtil.abstractItemRegistration(ITEMS, ITEM_REGISTRAR, Harvestfall.identifier(path), itemSupplier);
    }

    public static <T extends Block> RegistrySupplier<T> registerBlockWithoutItem(String path, Supplier<T> block) {
        return HarvestfallUtil.abstractBlockWithoutItemRegistration(BLOCKS, BLOCK_REGISTRAR, Harvestfall.identifier(path), block);
    }

    public static <T extends Block> RegistrySupplier<T> registerBlockWithBlockItem(String name, Supplier<T> block) {
        return HarvestfallUtil.abstractBlockItemRegistration(BLOCKS, BLOCK_REGISTRAR, ITEMS, ITEM_REGISTRAR, Harvestfall.identifier(name), block);
    }
}