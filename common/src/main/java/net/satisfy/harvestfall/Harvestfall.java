package net.satisfy.harvestfall;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.hooks.item.tool.AxeItemHooks;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.satisfy.harvestfall.core.registry.*;
import net.satisfy.harvestfall.core.world.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.HarvestfallRegions;
import net.satisfy.harvestfall.core.world.spawner.HarvesterSpawner;
import net.satisfy.harvestfall.core.world.spawner.RaiderSpawner;
import net.satisfy.harvestfall.core.world.skirmish.NightSkirmish;
import net.satisfy.harvestfall.core.world.weather.DustStorm;
import net.satisfy.harvestfall.core.world.surface.HarvestfallRoadLayer;
import net.satisfy.foundation.rarity.FoundationRarities;
import net.satisfy.foundation.rarity.FoundationRarity;
import net.satisfy.harvestfall.core.network.HarvestfallNetwork;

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
        HarvesterSpawner.init();
        NightSkirmish.init();
        DustStorm.init();
        LifecycleEvent.SETUP.register(Harvestfall::setupSerial);
        LifecycleEvent.SETUP.register(Harvestfall::registerRarities);
        LifecycleEvent.SERVER_BEFORE_START.register(server -> {
            long seed = server.getWorldData().worldGenOptions().seed();
            HarvestfallRoadLayer.setWorldSeed(seed);
            HarvestfallRegions.setSeed(seed);
            HarvestfallRegions.setBiome(server.registryAccess().registryOrThrow(Registries.BIOME).getHolder(HarvestfallBiomeKeys.HARVESTFALL).orElse(null));
        });
        LifecycleEvent.SERVER_STOPPED.register(server -> HarvestfallRegions.setBiome(null));
    }

    private static void setupSerial() {
        FlammableBlockRegistry.init();
        AxeItemHooks.addStrippable(ObjectRegistry.MESQUITE_LOG.get(), ObjectRegistry.STRIPPED_MESQUITE_LOG.get());
        AxeItemHooks.addStrippable(ObjectRegistry.MESQUITE_WOOD.get(), ObjectRegistry.STRIPPED_MESQUITE_WOOD.get());
    }

    private static void registerRarities() {
        registerRarity(FoundationRarity.UNCOMMON,
                ObjectRegistry.SUNTHORN_BLOSSOM, ObjectRegistry.STRAWFLOWER, ObjectRegistry.DUSTBLOOM, ObjectRegistry.MESQUITE_SAPLING,
                ObjectRegistry.HAY_PILE, ObjectRegistry.PARCHED_FARMLAND, ObjectRegistry.SPENT_FARMLAND, ObjectRegistry.CELLAR_KEY, ObjectRegistry.TORN_CLUE_LEFT, ObjectRegistry.TORN_CLUE_RIGHT,
                ObjectRegistry.TORCH, ObjectRegistry.REAVERS_MARK, ObjectRegistry.RUSTY_PLATES, ObjectRegistry.SETTLERS_BOWL);
        registerRarity(FoundationRarity.RARE, ObjectRegistry.MAILBOX, ObjectRegistry.BATTERED_HELMET, ObjectRegistry.BATTERED_BOOTS, ObjectRegistry.RAIDER_MASK, ObjectRegistry.WEATHERED_CLUE, ObjectRegistry.RIDDLE_CLUE, ObjectRegistry.FLARE_GUN, ObjectRegistry.TORN_JOURNAL_PAGE, ObjectRegistry.HARVESTFALL_STEW);
        registerRarity(FoundationRarity.EPIC,
                ObjectRegistry.BATTERED_CHESTPLATE, ObjectRegistry.BATTERED_LEGGINGS, ObjectRegistry.BATTERED_AXE, ObjectRegistry.SUNDERING_RUNESTONE, ObjectRegistry.GEARBREAKER_RUNESTONE,
                ObjectRegistry.HARVESTER_SPAWN_EGG, ObjectRegistry.STRAWLURKER_SPAWN_EGG, ObjectRegistry.CINDERRAIDER_SPAWN_EGG, ObjectRegistry.HARROWER_SPAWN_EGG, ObjectRegistry.RAIDER_SPAWN_EGG);
        registerRarity(FoundationRarity.LEGENDARY, ObjectRegistry.BATTERED_BANNER);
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
