package net.satisfy.harvestfall.core.registry;

import net.satisfy.harvestfall.core.item.StewRecipeItem;
import dev.architectury.platform.Platform;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.item.TornJournalPageItem;
import org.jetbrains.annotations.Nullable;

public class TabRegistry {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> HARVESTFALL_TAB = CREATIVE_MODE_TABS.register(Harvestfall.MOD_ID, () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(ObjectRegistry.RAIDER_MASK.get()))
            .title(Component.translatable("creativetab.harvestfall.tab"))
            .displayItems((parameters, output) -> {
                acceptWorld(output);
                acceptHomestead(output);
                acceptSpoils(parameters.holders(), output);
                acceptSpawnEggs(output);
            })
            .build());

    public static void acceptWorld(CreativeModeTab.Output output) {
        output.accept(ObjectRegistry.PARCHED_DIRT.get());
        output.accept(ObjectRegistry.COARSE_PARCHED_DIRT.get());
        output.accept(ObjectRegistry.PARCHED_LOAM.get());
        output.accept(ObjectRegistry.PARCHED_DIRT_SLAB.get());
        output.accept(ObjectRegistry.PARCHED_DIRT_PATH.get());
        output.accept(ObjectRegistry.PARCHED_DIRT_PATH_SLAB.get());
        output.accept(ObjectRegistry.PARCHED_FARMLAND.get());
        output.accept(ObjectRegistry.SPENT_FARMLAND.get());
        output.accept(ObjectRegistry.HAY_PILE.get());
        output.accept(ObjectRegistry.HAY_PILE_BLOCK.get());
        output.accept(ObjectRegistry.HAY_PILE_CARPET.get());

        output.accept(ObjectRegistry.GRAMA_GRASS.get());
        output.accept(ObjectRegistry.TALL_GRAMA_GRASS.get());
        output.accept(ObjectRegistry.BUFFALO_GRASS.get());
        output.accept(ObjectRegistry.TALL_BUFFALO_GRASS.get());
        output.accept(ObjectRegistry.PARCHED_BULRUSH.get());
        output.accept(ObjectRegistry.TALL_PARCHED_BULRUSH.get());
        output.accept(ObjectRegistry.SUNTHORN_BLOSSOM.get());
        output.accept(ObjectRegistry.STRAWFLOWER.get());
        output.accept(ObjectRegistry.DUSTBLOOM.get());

        output.accept(ObjectRegistry.MESQUITE_SAPLING.get());
        output.accept(ObjectRegistry.MESQUITE_LEAVES.get());
        output.accept(ObjectRegistry.SAGEBRUSH.get());
        output.accept(ObjectRegistry.MESQUITE_LOG.get());
        output.accept(ObjectRegistry.MESQUITE_WOOD.get());
        output.accept(ObjectRegistry.STRIPPED_MESQUITE_LOG.get());
        output.accept(ObjectRegistry.STRIPPED_MESQUITE_WOOD.get());
        output.accept(ObjectRegistry.MESQUITE_PLANKS.get());
        output.accept(ObjectRegistry.MESQUITE_STAIRS.get());
        output.accept(ObjectRegistry.MESQUITE_SLAB.get());
        output.accept(ObjectRegistry.MESQUITE_FENCE.get());
        output.accept(ObjectRegistry.MESQUITE_FENCE_GATE.get());
        output.accept(ObjectRegistry.MESQUITE_DOOR.get());
        output.accept(ObjectRegistry.MESQUITE_TRAPDOOR.get());
        output.accept(ObjectRegistry.MESQUITE_PRESSURE_PLATE.get());
        output.accept(ObjectRegistry.MESQUITE_BUTTON.get());
        output.accept(ObjectRegistry.MESQUITE_SIGN_ITEM.get());
        output.accept(ObjectRegistry.MESQUITE_HANGING_SIGN_ITEM.get());
        output.accept(ObjectRegistry.MESQUITE_BOAT.get());
        output.accept(ObjectRegistry.MESQUITE_CHEST_BOAT.get());

        output.accept(ObjectRegistry.CALICHE.get());
        output.accept(ObjectRegistry.CALICHE_STAIRS.get());
        output.accept(ObjectRegistry.CALICHE_SLAB.get());
        output.accept(ObjectRegistry.CALICHE_WALL.get());
        output.accept(ObjectRegistry.COBBLED_CALICHE.get());
        output.accept(ObjectRegistry.COBBLED_CALICHE_STAIRS.get());
        output.accept(ObjectRegistry.COBBLED_CALICHE_SLAB.get());
        output.accept(ObjectRegistry.COBBLED_CALICHE_WALL.get());
        output.accept(ObjectRegistry.MOSSY_COBBLED_CALICHE.get());
        output.accept(ObjectRegistry.MOSSY_COBBLED_CALICHE_STAIRS.get());
        output.accept(ObjectRegistry.MOSSY_COBBLED_CALICHE_SLAB.get());
        output.accept(ObjectRegistry.MOSSY_COBBLED_CALICHE_WALL.get());
        output.accept(ObjectRegistry.CALICHE_BRICKS.get());
        output.accept(ObjectRegistry.CALICHE_BRICK_STAIRS.get());
        output.accept(ObjectRegistry.CALICHE_BRICK_SLAB.get());
        output.accept(ObjectRegistry.CALICHE_BRICK_WALL.get());
        output.accept(ObjectRegistry.MOSSY_CALICHE_BRICKS.get());
        output.accept(ObjectRegistry.MOSSY_CALICHE_BRICK_STAIRS.get());
        output.accept(ObjectRegistry.MOSSY_CALICHE_BRICK_SLAB.get());
        output.accept(ObjectRegistry.MOSSY_CALICHE_BRICK_WALL.get());
        output.accept(ObjectRegistry.CRACKED_CALICHE_BRICKS.get());
        output.accept(ObjectRegistry.CHISELED_CALICHE.get());
        output.accept(ObjectRegistry.POLISHED_CALICHE.get());
        output.accept(ObjectRegistry.CALICHE_RUBBLE.get());
        output.accept(ObjectRegistry.CALICHE_RUBBLE_STAIRS.get());
        output.accept(ObjectRegistry.CALICHE_RUBBLE_SLAB.get());
        output.accept(ObjectRegistry.CALICHE_RUBBLE_WALL.get());
        output.accept(ObjectRegistry.CALICHE_RUBBLE_FOUNDATION.get());

        output.accept(ObjectRegistry.PARCHED_LOAM_BALL.get());
        output.accept(ObjectRegistry.DUSTCLAY_BRICK.get());
        output.accept(ObjectRegistry.DUSTCLAY_BRICKS.get());
        output.accept(ObjectRegistry.DUSTCLAY_BRICK_STAIRS.get());
        output.accept(ObjectRegistry.DUSTCLAY_BRICK_SLAB.get());
        output.accept(ObjectRegistry.DUSTCLAY_BRICK_WALL.get());
        output.accept(ObjectRegistry.DUSTCLAY_BRICK_FOUNDATION.get());
        output.accept(ObjectRegistry.POLISHED_DUSTCLAY_BRICKS.get());
        output.accept(ObjectRegistry.POLISHED_DUSTCLAY_BRICK_STAIRS.get());
        output.accept(ObjectRegistry.POLISHED_DUSTCLAY_BRICK_SLAB.get());
        output.accept(ObjectRegistry.POLISHED_DUSTCLAY_BRICK_WALL.get());

        output.accept(ObjectRegistry.PARCHED_PLASTER.get());
        output.accept(ObjectRegistry.CROSS_TIMBERED_PARCHED_PLASTER.get());
        output.accept(ObjectRegistry.DIAGONAL_TIMBERED_PARCHED_PLASTER.get());
        output.accept(ObjectRegistry.GRID_TIMBERED_PARCHED_PLASTER.get());
        output.accept(ObjectRegistry.FRAMED_PARCHED_PLASTER.get());
        output.accept(ObjectRegistry.PARCHED_SHINGLES.get());
        output.accept(ObjectRegistry.PARCHED_SHINGLE_STAIRS.get());
        output.accept(ObjectRegistry.PARCHED_SHINGLE_SLAB.get());

        output.accept(ObjectRegistry.RUSTY_METAL_BLOCK.get());
        output.accept(ObjectRegistry.CUT_RUSTY_METAL.get());
        output.accept(ObjectRegistry.CUT_RUSTY_METAL_STAIRS.get());
        output.accept(ObjectRegistry.CUT_RUSTY_METAL_SLAB.get());
        output.accept(ObjectRegistry.RUSTY_METAL_FENCE.get());
        output.accept(ObjectRegistry.RUST_BANDED_DOOR.get());
        output.accept(ObjectRegistry.RUSTY_METAL_DOOR.get());
        output.accept(ObjectRegistry.SLIDING_BARN_DOOR.get());
        output.accept(ObjectRegistry.SLIDING_GLASS_DOOR.get());
    }

    public static void acceptHomestead(CreativeModeTab.Output output) {
        output.accept(ObjectRegistry.SETTLERS_BED.get());
        output.accept(ObjectRegistry.MESQUITE_CHAIR.get());
        output.accept(ObjectRegistry.MESQUITE_TABLE.get());
        output.accept(ObjectRegistry.MESQUITE_DRESSER.get());
        output.accept(ObjectRegistry.MESQUITE_CABINET.get());
        output.accept(ObjectRegistry.MESQUITE_BAR.get());
        output.accept(ObjectRegistry.MESQUITE_WARDROBE.get());
        output.accept(ObjectRegistry.SADDLE_RACK.get());
        output.accept(ObjectRegistry.WEATHERED_SMOKEHOUSE.get());

        output.accept(ObjectRegistry.MAILBOX.get());
        output.accept(ObjectRegistry.WINDOWSILL_LEDGE.get());
        output.accept(ObjectRegistry.WIND_VANE.get());
        output.accept(ObjectRegistry.CANDLELIT_LANTERN.get());
        output.accept(ObjectRegistry.CANDELABRA.get());
        output.accept(ObjectRegistry.PAPER_STACK.get());
        output.accept(ObjectRegistry.HARVEST_BELL.get());
        output.accept(ObjectRegistry.HOEDOWN_FLOOR.get());
        output.accept(ObjectRegistry.DISCO_BALL.get());
        output.accept(ObjectRegistry.SPOTLIGHT.get());
        output.accept(ObjectRegistry.WARNING_LIGHT.get());

        output.accept(ObjectRegistry.MESQUITE_PILLAR.get());
        output.accept(ObjectRegistry.MESQUITE_SUPPORT.get());
        output.accept(ObjectRegistry.MESQUITE_BEAM.get());
        output.accept(ObjectRegistry.MESQUITE_BOARD.get());
        output.accept(ObjectRegistry.MESQUITE_RAILING.get());
        output.accept(ObjectRegistry.MESQUITE_SHUTTER.get());
        output.accept(ObjectRegistry.MESQUITE_WINDOW_PANE.get());
        output.accept(ObjectRegistry.RUSTY_ARCHED_WINDOW.get());
        output.accept(ObjectRegistry.RUSTY_LADDER.get());

        output.accept(ObjectRegistry.TRANSFORMER.get());
        output.accept(ObjectRegistry.REDSTONE_CABLE.get());
        output.accept(ObjectRegistry.STEAM_GRATE.get());
        output.accept(ObjectRegistry.PIPE.get());
        output.accept(ObjectRegistry.PIPE_CLAMP.get());
        output.accept(ObjectRegistry.PIPE_SUPPORT.get());
        output.accept(ObjectRegistry.WATER_PUMP.get());
        output.accept(ObjectRegistry.WATER_TANK.get());
        output.accept(ObjectRegistry.WATER_TROUGH.get());
        output.accept(ObjectRegistry.WINDMILL_BEARING.get());
        output.accept(ObjectRegistry.WINDMILL_SAIL.get());
        output.accept(ObjectRegistry.RAID_DECK.get());
        output.accept(ObjectRegistry.TERMINAL.get());
        output.accept(ObjectRegistry.WARD_BEACON.get());
        output.accept(ObjectRegistry.BIG_RED_BUTTON.get());
        output.accept(ObjectRegistry.BIG_BLUE_BUTTON.get());
    }

    public static void acceptSpoils(@Nullable HolderLookup.Provider registries, CreativeModeTab.Output output) {
        output.accept(ObjectRegistry.HOMESTONE.get());
        output.accept(ObjectRegistry.HARVESTFALL_COMPASS.get());
        output.accept(ObjectRegistry.WEATHERED_CLUE.get());
        output.accept(ObjectRegistry.TORN_CLUE_LEFT.get());
        output.accept(ObjectRegistry.TORN_CLUE_RIGHT.get());
        output.accept(ObjectRegistry.RIDDLE_CLUE.get());
        output.accept(ObjectRegistry.CRUMPLED_LETTER.get());
        output.accept(TornJournalPageItem.withPage(ObjectRegistry.TORN_JOURNAL_PAGE.get(), 1));
        output.accept(ObjectRegistry.MYSTERIOUS_TICKET.get());
        output.accept(ObjectRegistry.CELLAR_KEY.get());

        output.accept(ObjectRegistry.RAIDER_TORCH.get());
        output.accept(ObjectRegistry.FLARE_GUN.get());
        output.accept(ObjectRegistry.BATTERED_AXE.get());
        output.accept(ObjectRegistry.BATTERED_HELMET.get());
        output.accept(ObjectRegistry.BATTERED_CHESTPLATE.get());
        output.accept(ObjectRegistry.BATTERED_LEGGINGS.get());
        output.accept(ObjectRegistry.BATTERED_BOOTS.get());
        output.accept(ObjectRegistry.RAIDER_MASK.get());
        output.accept(ObjectRegistry.TRUESIGHT_GOGGLES.get());
        output.accept(ObjectRegistry.BATTERED_HORSE_ARMOR.get());
        output.accept(ObjectRegistry.SHOCKED_ARROW.get());
        output.accept(ObjectRegistry.DUST_CHARGE.get());

        output.accept(ObjectRegistry.SETTLERS_BOWL.get());
        output.accept(ObjectRegistry.HARVESTFALL_STEW.get());
        if (Platform.isModLoaded(StewRecipeItem.REQUIRED_MOD)) {
            output.accept(ObjectRegistry.HARVESTFALL_STEW_RECIPE.get());
        }
        output.accept(ObjectRegistry.CHAMPAGNE_BOTTLE.get());
        
        output.accept(ObjectRegistry.REAVERS_MARK.get());
        output.accept(ObjectRegistry.RUSTY_PLATES.get());
        output.accept(ObjectRegistry.BATTERED_BANNER.get());

        if (registries != null) {
            output.accept(ObjectRegistry.SUNDERING_RUNESTONE.get().create(registries, 3));
            output.accept(ObjectRegistry.GEARBREAKER_RUNESTONE.get().create(registries, 5));
            output.accept(ObjectRegistry.RAIDBREAKER_RUNESTONE.get().create(registries, 5));
        }

        output.accept(ObjectRegistry.MUSIC_DISC_BASSAGEDDON.get());
        output.accept(ObjectRegistry.MUSIC_DISC_BAD_OMEN.get());
    }

    public static void acceptSpawnEggs(CreativeModeTab.Output output) {
        output.accept(ObjectRegistry.OUTLAW_SPAWN_EGG.get());
        output.accept(ObjectRegistry.CINDERRAIDER_SPAWN_EGG.get());
        output.accept(ObjectRegistry.IRONWARDEN_SPAWN_EGG.get());
        output.accept(ObjectRegistry.COURIER_SPAWN_EGG.get());
        output.accept(ObjectRegistry.HARROWER_SPAWN_EGG.get());
        output.accept(ObjectRegistry.STRAWLURKER_SPAWN_EGG.get());
        output.accept(ObjectRegistry.BIG_CHEESE_SPAWN_EGG.get());
        output.accept(ObjectRegistry.RAVING_PILLAGER_SPAWN_EGG.get());
        output.accept(ObjectRegistry.HARVESTER_SPAWN_EGG.get());
        output.accept(ObjectRegistry.DUST_DEVIL_SPAWN_EGG.get());
        output.accept(ObjectRegistry.SPEAKER_SPAWN_EGG.get());
    }

    public static void init() {
        CREATIVE_MODE_TABS.register();
    }
}