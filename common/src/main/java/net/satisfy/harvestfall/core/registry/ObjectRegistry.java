package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.*;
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
import net.satisfy.harvestfall.core.item.DustwatchBootsItem;
import net.satisfy.harvestfall.core.item.DustwatchChestplateItem;
import net.satisfy.harvestfall.core.item.DustwatchHelmetItem;
import net.satisfy.harvestfall.core.item.DustwatchLeggingsItem;
import net.satisfy.harvestfall.core.util.HarvestfallUtil;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ObjectRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.BLOCK);
    public static final Registrar<Block> BLOCK_REGISTRAR = BLOCKS.getRegistrar();
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.ITEM);
    public static final Registrar<Item> ITEM_REGISTRAR = ITEMS.getRegistrar();

    public static final TreeGrower SUNSCORCHED_TREE = new TreeGrower("sunscorched_tree", Optional.empty(), Optional.of(configuredFeatureKey("sunscorched_tree")), Optional.empty());

    public static final RegistrySupplier<Block> SUNBAKED_STONE = registerBlockWithBlockItem("sunbaked_stone", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> SUNBAKED_STONE_STAIRS = registerBlockWithBlockItem("sunbaked_stone_stairs", () -> new StairBlock(SUNBAKED_STONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> SUNBAKED_STONE_SLAB = registerBlockWithBlockItem("sunbaked_stone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> SUNBAKED_STONE_WALL = registerBlockWithBlockItem("sunbaked_stone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> COBBLED_SUNBAKED_STONE = registerBlockWithBlockItem("cobbled_sunbaked_stone", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> COBBLED_SUNBAKED_STONE_STAIRS = registerBlockWithBlockItem("cobbled_sunbaked_stone_stairs", () -> new StairBlock(COBBLED_SUNBAKED_STONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> COBBLED_SUNBAKED_STONE_SLAB = registerBlockWithBlockItem("cobbled_sunbaked_stone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> COBBLED_SUNBAKED_STONE_WALL = registerBlockWithBlockItem("cobbled_sunbaked_stone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(COBBLED_SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> CHISELED_SUNBAKED_STONE = registerBlockWithBlockItem("chiseled_sunbaked_stone", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> SUNBAKED_STONE_BRICKS = registerBlockWithBlockItem("sunbaked_stone_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> SUNBAKED_STONE_BRICK_STAIRS = registerBlockWithBlockItem("sunbaked_stone_brick_stairs", () -> new StairBlock(SUNBAKED_STONE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> SUNBAKED_STONE_BRICK_SLAB = registerBlockWithBlockItem("sunbaked_stone_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE_BRICKS.get())));
    public static final RegistrySupplier<Block> SUNBAKED_STONE_BRICK_WALL = registerBlockWithBlockItem("sunbaked_stone_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE_BRICKS.get())));
    public static final RegistrySupplier<Block> CRACKED_SUNBAKED_STONE_BRICKS = registerBlockWithBlockItem("cracked_sunbaked_stone_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> POLISHED_SUNBAKED_STONE = registerBlockWithBlockItem("polished_sunbaked_stone", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE_BRICKS = registerBlockWithBlockItem("mossy_sunbaked_stone_bricks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE_BRICK_STAIRS = registerBlockWithBlockItem("mossy_sunbaked_stone_brick_stairs", () -> new StairBlock(MOSSY_SUNBAKED_STONE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE_BRICK_SLAB = registerBlockWithBlockItem("mossy_sunbaked_stone_brick_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_SUNBAKED_STONE_BRICKS.get())));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE_BRICK_WALL = registerBlockWithBlockItem("mossy_sunbaked_stone_brick_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_SUNBAKED_STONE_BRICKS.get())));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_SUNBAKED_STONE = registerBlockWithBlockItem("mossy_cobbled_sunbaked_stone", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_SUNBAKED_STONE_STAIRS = registerBlockWithBlockItem("mossy_cobbled_sunbaked_stone_stairs", () -> new StairBlock(MOSSY_SUNBAKED_STONE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_SUNBAKED_STONE_SLAB = registerBlockWithBlockItem("mossy_cobbled_sunbaked_stone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_SUNBAKED_STONE_BRICKS.get())));
    public static final RegistrySupplier<Block> MOSSY_COBBLED_SUNBAKED_STONE_WALL = registerBlockWithBlockItem("mossy_cobbled_sunbaked_stone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_SUNBAKED_STONE_BRICKS.get())));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE = registerBlockWithBlockItem("mossy_sunbaked_stone", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE_STAIRS = registerBlockWithBlockItem("mossy_sunbaked_stone_stairs", () -> new StairBlock(MOSSY_SUNBAKED_STONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(MOSSY_SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE_SLAB = registerBlockWithBlockItem("mossy_sunbaked_stone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> MOSSY_SUNBAKED_STONE_WALL = registerBlockWithBlockItem("mossy_sunbaked_stone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(MOSSY_SUNBAKED_STONE.get())));
    public static final RegistrySupplier<Block> SUNSCORCHED_LOG = registerBlockWithBlockItem("sunscorched_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> SUNSCORCHED_WOOD = registerBlockWithBlockItem("sunscorched_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> STRIPPED_SUNSCORCHED_WOOD = registerBlockWithBlockItem("stripped_sunscorched_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> STRIPPED_SUNSCORCHED_LOG = registerBlockWithBlockItem("stripped_sunscorched_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG).sound(SoundType.WOOD).strength(2.0f)));
    public static final RegistrySupplier<Block> SUNSCORCHED_PLANKS = registerBlockWithBlockItem("sunscorched_planks", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(SoundType.WOOD).strength(2.0f, 3.0f).mapColor(MapColor.COLOR_BLACK)));
    public static final RegistrySupplier<Block> SUNSCORCHED_STAIRS = registerBlockWithBlockItem("sunscorched_stairs", () -> new StairBlock(SUNSCORCHED_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)));
    public static final RegistrySupplier<Block> SUNSCORCHED_PRESSURE_PLATE = registerBlockWithBlockItem("sunscorched_pressure_plate", () -> new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().noCollission().strength(0.5f).sound(SoundType.WOOD).mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor())));
    public static final RegistrySupplier<Block> SUNSCORCHED_DOOR = registerBlockWithBlockItem("sunscorched_door", () -> new DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.WOOD).noOcclusion().mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor())));
    public static final RegistrySupplier<Block> SUNSCORCHED_FENCE_GATE = registerBlockWithBlockItem("sunscorched_fence_gate", () -> new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD).mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor())));
    public static final RegistrySupplier<Block> SUNSCORCHED_BUTTON = registerBlockWithBlockItem("sunscorched_button", () -> woodenButton(FeatureFlags.VANILLA));
    public static final RegistrySupplier<Block> SUNSCORCHED_SLAB = registerBlockWithBlockItem("sunscorched_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)));
    public static final RegistrySupplier<Block> SUNSCORCHED_TRAPDOOR = registerBlockWithBlockItem("sunscorched_trapdoor", () -> new TrapDoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)));
    public static final RegistrySupplier<Block> SUNSCORCHED_FENCE = registerBlockWithBlockItem("sunscorched_fence", () -> new FenceBlock(BlockBehaviour.Properties.of().strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> SUNSCORCHED_WINDOW_PANE = registerBlockWithBlockItem("sunscorched_window_pane", () -> new WindowBlock(BlockBehaviour.Properties.of().strength(0.2f).randomTicks().sound(SoundType.GLASS).noOcclusion().isViewBlocking((state, world, pos) -> false).isSuffocating((state, world, pos) -> false).mapColor(MapColor.GRASS).pushReaction(PushReaction.IGNORE)));
    public static final RegistrySupplier<Block> SUNSCORCHED_LEAVES = registerBlockWithBlockItem("sunscorched_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.of().strength(0.2f).randomTicks().sound(SoundType.GRASS).noOcclusion().isViewBlocking((state, world, pos) -> false).isSuffocating((state, world, pos) -> false).mapColor(MapColor.GRASS)));
    public static final RegistrySupplier<Block> SUNSCORCHED_SAPLING = registerBlockWithBlockItem("sunscorched_sapling", () -> new SaplingBlock(SUNSCORCHED_TREE, BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_SAPLING)));
    public static final RegistrySupplier<Block> HAY_PILE = registerBlockWithBlockItem("hay_pile", () -> new HayPileBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK)));
    public static final RegistrySupplier<Block> DRIED_DIRT = registerBlockWithBlockItem("dried_dirt", () -> new DriedDirtBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));
    public static final RegistrySupplier<Block> DRIED_DIRT_PATH = registerBlockWithBlockItem("dried_dirt_path", () -> new DriedDirtPathBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT_PATH)));
    public static final RegistrySupplier<Block> DRIED_FARMLAND = registerBlockWithBlockItem("dried_farmland", () -> new DriedFarmlandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FARMLAND)));
    public static final RegistrySupplier<Block> SPENT_FARMLAND = registerBlockWithBlockItem("spent_farmland", () -> new SpentFarmlandBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FARMLAND)));

    public static final RegistrySupplier<Block> MAILBOX = registerBlockWithBlockItem("mailbox", () -> new MailBoxBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final RegistrySupplier<Block> SUNTHORN_BLOSSOM = registerBlockWithBlockItem("sunthorn_blossom", () -> new TallGrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY)));
    public static final RegistrySupplier<Block> BLUFF_GRASS = registerBlockWithBlockItem("bluff_grass", () -> new TallGrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS)));
    public static final RegistrySupplier<Block> TALL_BLUFF_GRASS = registerBlockWithBlockItem("tall_bluff_grass", () -> new DoublePlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS)));
    public static final RegistrySupplier<Block> PRAERIE_GRASS = registerBlockWithBlockItem("praerie_grass", () -> new TallGrassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CORNFLOWER)));
    public static final RegistrySupplier<Block> TALL_PRAERIE_GRASS = registerBlockWithBlockItem("tall_praerie_grass", () -> new DoublePlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS)));
    public static final RegistrySupplier<Block> DUSTWATCH_BANNER = registerBlockWithBlockItem("dustwatch_banner", () -> new DustwatchBannerBlock(BlockBehaviour.Properties.of().strength(1F).instrument(NoteBlockInstrument.BASS).noCollission().sound(SoundType.WOOD)));
    public static final RegistrySupplier<Block> DUSTWATCH_WALL_BANNER = registerBlockWithoutItem("dustwatch_wall_banner", () -> new DustwatchWallBannerBlock(BlockBehaviour.Properties.of().strength(1F).instrument(NoteBlockInstrument.BASS).noCollission().sound(SoundType.WOOD)));
    public static final RegistrySupplier<Item> DUSTWATCH_HELMET = registerItem("dustwatch_helmet", () -> new DustwatchHelmetItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.DUSTWATCH), ArmorItem.Type.HELMET, getSettings().rarity(Rarity.EPIC)));
    public static final RegistrySupplier<Item> DUSTWATCH_CHESTPLATE = registerItem("dustwatch_chestplate", () -> new DustwatchChestplateItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.DUSTWATCH), ArmorItem.Type.CHESTPLATE, getSettings().rarity(Rarity.RARE)));
    public static final RegistrySupplier<Item> DUSTWATCH_LEGGINGS = registerItem("dustwatch_leggings", () -> new DustwatchLeggingsItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.DUSTWATCH), ArmorItem.Type.LEGGINGS, getSettings().rarity(Rarity.RARE)));
    public static final RegistrySupplier<Item> DUSTWATCH_BOOTS = registerItem("dustwatch_boots", () -> new DustwatchBootsItem(BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(ArmorMaterialRegistry.DUSTWATCH), ArmorItem.Type.BOOTS, getSettings().rarity(Rarity.RARE)));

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