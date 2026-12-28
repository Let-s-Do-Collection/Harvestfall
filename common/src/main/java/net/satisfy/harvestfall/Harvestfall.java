package net.satisfy.harvestfall;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.hooks.item.tool.AxeItemHooks;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.satisfy.foundation.rarity.FoundationRarities;
import net.satisfy.foundation.rarity.FoundationRarity;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.emote.Emotes;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.entity.ai.BreakShutterGoal;
import net.satisfy.harvestfall.core.entity.ai.HorseDrinkFromTroughGoal;
import net.satisfy.harvestfall.core.network.HarvestfallNetwork;
import net.satisfy.harvestfall.core.redstone.AlarmSequence;
import net.satisfy.harvestfall.core.registry.*;
import net.satisfy.harvestfall.core.util.CompatLoot;
import net.satisfy.harvestfall.core.ward.Wards;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.satisfy.harvestfall.core.world.spawner.HarvesterSpawner;
import net.satisfy.harvestfall.core.world.spawner.MineSpawner;
import net.satisfy.harvestfall.core.world.spawner.RaiderSpawner;
import net.satisfy.harvestfall.core.world.structure.MineFootprints;
import net.satisfy.harvestfall.core.world.structure.MineTracker;
import net.satisfy.harvestfall.core.world.structure.PlaceTracker;
import net.satisfy.harvestfall.core.world.weather.DustDevilSpawner;
import net.satisfy.harvestfall.core.world.weather.DustStorm;
import net.satisfy.harvestfall.core.world.weather.TumbleweedSpawner;
import net.satisfy.harvestfall.mixin.MobAccessor;

public final class Harvestfall {
    public static final String MOD_ID = "harvestfall";

    public static ResourceLocation identifier(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        SoundEventRegistry.init();
        MobEffectRegistry.init();
        HarvestfallNetwork.init();
        ParticleTypeRegistry.init();
        ObjectRegistry.init();
        TabRegistry.init();
        EntityTypeRegistry.init();
        FeatureTypeRegistry.init();
        ArmorSetRegistry.init();
        RaiderSpawner.init();
        AlarmSequence.init();
        HarvesterSpawner.init();
        MineTracker.init();
        MineFootprints.init();
        PlaceTracker.init();
        MineSpawner.init();
        HarvestBrawlStars.init();
        Emotes.init();
        DustStorm.init();
        TumbleweedSpawner.init();
        DustDevilSpawner.init();
        LifecycleEvent.SETUP.register(Harvestfall::setupSerial);
        LifecycleEvent.SETUP.register(Harvestfall::registerRarities);
        LifecycleEvent.SERVER_BEFORE_START.register(server -> {
            long seed = server.getWorldData().worldGenOptions().seed();
            HarvestfallRoadLayer.setWorldSeed(seed);
            HarvestfallRegions.setSeed(seed);
            HarvestfallRegions.setBiome(server.registryAccess().registryOrThrow(Registries.BIOME).getHolder(HarvestfallBiomeKeys.HARVESTFALL).orElse(null));
            HarvestfallRegions.setRiver(server.registryAccess().registryOrThrow(Registries.BIOME).getHolder(HarvestfallBiomeKeys.HARVESTFALL_RIVER).orElse(null));
        });
        LifecycleEvent.SERVER_STOPPED.register(server -> {
            HarvestfallRegions.setBiome(null);
            HarvestfallRegions.setRiver(null);
            HarvestfallRegions.clear();
            AlarmSequence.clear();
            RaiderSpawner.clear();
            Emotes.clear();
            SpotlightBlockEntity.clearAiming();
        });
        EntityEvent.LIVING_CHECK_SPAWN.register((entity, level, x, y, z, type, spawner) -> BigCheese.keepsQuiet(level, x, y, z, type) || RaiderSpawner.isTreeSpawn(level, x, y, z, type) ? EventResult.interruptFalse() : EventResult.pass());
        EntityEvent.ADD.register((entity, level) -> {
            if (!level.isClientSide && (entity instanceof Horse || entity instanceof Donkey || entity instanceof Mule)) {
                ((MobAccessor) entity).harvestfall$getGoalSelector().addGoal(4, new HorseDrinkFromTroughGoal((AbstractHorse) entity));
            }
            if (!level.isClientSide && entity instanceof PathfinderMob mob && HarvestBrawlStars.breaksShutters(entity)) {
                ((MobAccessor) mob).harvestfall$getGoalSelector().addGoal(2, new BreakShutterGoal(mob));
            }
            return EventResult.pass();
        });
        Wards.init();
        CompatLoot.init();
        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer serverPlayer && SpotlightBlockEntity.confirmAim(serverPlayer, pos) ? EventResult.interruptTrue() : EventResult.pass());
        InteractionEvent.RIGHT_CLICK_ITEM.register((player, hand) -> hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer serverPlayer && SpotlightBlockEntity.confirmAim(serverPlayer, null) ? CompoundEventResult.interruptTrue(player.getItemInHand(hand)) : CompoundEventResult.pass());
    }

    private static void setupSerial() {
        FlammableBlockRegistry.init();
        CompostableRegistry.init();
        AxeItemHooks.addStrippable(ObjectRegistry.MESQUITE_LOG.get(), ObjectRegistry.STRIPPED_MESQUITE_LOG.get());
        AxeItemHooks.addStrippable(ObjectRegistry.MESQUITE_WOOD.get(), ObjectRegistry.STRIPPED_MESQUITE_WOOD.get());
    }

    private static void registerRarities() {
        registerRarity(FoundationRarity.UNCOMMON,
                ObjectRegistry.SUNTHORN_BLOSSOM, ObjectRegistry.STRAWFLOWER, ObjectRegistry.DUSTBLOOM, ObjectRegistry.MESQUITE_SAPLING,
                ObjectRegistry.HAY_PILE, ObjectRegistry.HAY_PILE_CARPET, ObjectRegistry.HAY_PILE_BLOCK, ObjectRegistry.PARCHED_FARMLAND, ObjectRegistry.SPENT_FARMLAND, ObjectRegistry.CELLAR_KEY, ObjectRegistry.TORN_CLUE_LEFT, ObjectRegistry.TORN_CLUE_RIGHT,
                ObjectRegistry.RAIDER_TORCH, ObjectRegistry.REAVERS_MARK, ObjectRegistry.RUSTY_PLATES, ObjectRegistry.SETTLERS_BOWL);
        registerRarity(FoundationRarity.RARE, ObjectRegistry.MAILBOX, ObjectRegistry.BATTERED_HELMET, ObjectRegistry.BATTERED_BOOTS, ObjectRegistry.BATTERED_HORSE_ARMOR, ObjectRegistry.RAIDER_MASK, ObjectRegistry.WEATHERED_CLUE, ObjectRegistry.RIDDLE_CLUE, ObjectRegistry.FLARE_GUN, ObjectRegistry.CHAMPAGNE_BOTTLE, ObjectRegistry.TORN_JOURNAL_PAGE, ObjectRegistry.HARVESTFALL_STEW, ObjectRegistry.HARVESTFALL_STEW_RECIPE,
                ObjectRegistry.DUST_CHARGE, ObjectRegistry.MUSIC_DISC_BAD_OMEN, ObjectRegistry.HARVESTFALL_COMPASS);
        registerRarity(FoundationRarity.EPIC,
                ObjectRegistry.BATTERED_CHESTPLATE, ObjectRegistry.BATTERED_LEGGINGS, ObjectRegistry.BATTERED_AXE, ObjectRegistry.SUNDERING_RUNESTONE, ObjectRegistry.GEARBREAKER_RUNESTONE, ObjectRegistry.TRUESIGHT_GOGGLES, ObjectRegistry.RAIDBREAKER_RUNESTONE,
                ObjectRegistry.SHOCKED_ARROW, ObjectRegistry.MUSIC_DISC_BASSAGEDDON, ObjectRegistry.HOMESTONE, ObjectRegistry.SEALED_HIGH_ORDER_LETTER, ObjectRegistry.HIGH_ORDER_LETTER, ObjectRegistry.I_WIN_BUTTON,
                ObjectRegistry.HARVESTER_SPAWN_EGG, ObjectRegistry.STRAWLURKER_SPAWN_EGG, ObjectRegistry.CINDERRAIDER_SPAWN_EGG, ObjectRegistry.IRONWARDEN_SPAWN_EGG, ObjectRegistry.COURIER_SPAWN_EGG, ObjectRegistry.HARROWER_SPAWN_EGG, ObjectRegistry.OUTLAW_SPAWN_EGG, ObjectRegistry.BIG_CHEESE_SPAWN_EGG, ObjectRegistry.RAVING_PILLAGER_SPAWN_EGG, ObjectRegistry.SPEAKER_SPAWN_EGG, ObjectRegistry.DUST_DEVIL_SPAWN_EGG);
        registerRarity(FoundationRarity.LEGENDARY, ObjectRegistry.BATTERED_BANNER, ObjectRegistry.MYSTERIOUS_TICKET);
        registerRarity(FoundationRarity.ETERNAL, ObjectRegistry.WARD_BEACON, ObjectRegistry.RAID_DECK, ObjectRegistry.TERMINAL, ObjectRegistry.BIG_RED_BUTTON, ObjectRegistry.BIG_BLUE_BUTTON);
        for (Item item : BuiltInRegistries.ITEM) {
            if (MOD_ID.equals(BuiltInRegistries.ITEM.getKey(item).getNamespace()) && FoundationRarities.get(new ItemStack(item)) == null) {
                FoundationRarities.register(item, FoundationRarity.COMMON);
            }
        }
    }

    @SafeVarargs
    private static void registerRarity(FoundationRarity rarity, RegistrySupplier<? extends ItemLike>... entries) {
        for (RegistrySupplier<? extends ItemLike> entry : entries) {
            FoundationRarities.register(entry.get(), rarity);
        }
    }
}
