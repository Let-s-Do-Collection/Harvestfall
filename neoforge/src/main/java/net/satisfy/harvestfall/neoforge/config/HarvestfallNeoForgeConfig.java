package net.satisfy.harvestfall.neoforge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class HarvestfallNeoForgeConfig {
    public static final ModConfigSpec COMMON_CONFIG;
    public static final ModConfigSpec.DoubleValue WINDMILL_SPEED_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ENABLE_WEATHER_WIND;
    public static final ModConfigSpec.BooleanValue ENABLE_RAIDER_PATROLS;
    public static final ModConfigSpec.BooleanValue ENABLE_RAIDER_AMBUSHES;
    public static final ModConfigSpec.IntValue RAIDER_SPAWN_INTERVAL;
    public static final ModConfigSpec.IntValue RAIDER_CRITICAL_CHANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_HARVESTERS;
    public static final ModConfigSpec.BooleanValue ENABLE_HARVESTER_REMAINS;
    public static final ModConfigSpec.IntValue HARVESTER_AGGRESSIVE_CHANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_HAY_PILE_AMBUSHES;
    public static final ModConfigSpec.BooleanValue SHOW_SETTLERS_BOWL_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_WINDMILL_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_WATER_PUMP_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_CELLAR_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_MAILBOX_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_WATER_TANK_INFO;
    public static final ModConfigSpec.BooleanValue ENABLE_FIREFLIES;

    public static double windmillSpeedMultiplier = 1.0;
    public static boolean enableWeatherWind = true;
    public static boolean enableRaiderPatrols = true;
    public static boolean enableRaiderAmbushes = true;
    public static int raiderSpawnInterval = 1200;
    public static int raiderCriticalChance = 20;
    public static boolean enableHarvesters = true;
    public static boolean enableHarvesterRemains = true;
    public static int harvesterAggressiveChance = 80;
    public static boolean enableHayPileAmbushes = true;
    public static boolean showSettlersBowlInfo = true;
    public static boolean showWindmillInfo = true;
    public static boolean showWaterPumpInfo = true;
    public static boolean showCellarInfo = true;
    public static boolean showMailboxInfo = true;
    public static boolean showWaterTankInfo = true;
    public static boolean enableFireflies = true;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("How windmills turn in the wind.").push("Windmill");
        WINDMILL_SPEED_MULTIPLIER = builder.comment("How fast windmills turn. 1.0 = normal speed, 2.0 = twice as fast.").defineInRange("windmillSpeedMultiplier", 1.0, 0.1, 5.0);
        ENABLE_WEATHER_WIND = builder.comment("Windmills turn faster while it rains and fastest during thunderstorms.").define("enableWeatherWind", true);
        builder.pop();

        builder.comment("Raiders roaming the prairie and lurking around farmsteads.").push("Raiders");
        ENABLE_RAIDER_PATROLS = builder.comment("Raiders patrol the roads in groups of two or three.").define("enableRaiderPatrols", true);
        ENABLE_RAIDER_AMBUSHES = builder.comment("Invisible Raiders lie in wait around farmsteads and attack once they are spotted.").define("enableRaiderAmbushes", true);
        RAIDER_SPAWN_INTERVAL = builder.comment("Every how many ticks Raiders may appear near players in the Harvestfall biome. 20 ticks = 1 second.").defineInRange("raiderSpawnInterval", 1200, 200, 24000);
        RAIDER_CRITICAL_CHANCE = builder.comment("Chance in percent that a Raider attack is a critical hit that deals extra damage and causes Bleeding.").defineInRange("raiderCriticalChance", 20, 0, 100);
        builder.pop();

        builder.comment("Harvesters working the crop fields.").push("Harvesters");
        ENABLE_HARVESTERS = builder.comment("Harvesters roam the crop fields and never leave them.").define("enableHarvesters", true);
        ENABLE_HARVESTER_REMAINS = builder.comment("Broken Harvesters lie on the crop fields and never despawn.").define("enableHarvesterRemains", true);
        HARVESTER_AGGRESSIVE_CHANCE = builder.comment("Chance in percent that a Harvester attacks on sight. The others only fight back when hit.").defineInRange("harvesterAggressiveChance", 80, 0, 100);
        builder.pop();

        builder.comment("Strawlurkers hiding inside hay piles.").push("Strawlurkers");
        ENABLE_HAY_PILE_AMBUSHES = builder.comment("Some hay piles rustle and shed straw. A Strawlurker leaps out when you come close.").define("enableHayPileAmbushes", true);
        builder.pop();

        builder.comment("Info panels shown when looking at a block. Only affects your own screen.").push("Info Tooltips");
        SHOW_SETTLERS_BOWL_INFO = builder.comment("Shows the ingredients and stirring progress of the Settler's Bowl.").define("showSettlersBowlInfo", true);
        SHOW_WINDMILL_INFO = builder.comment("Shows how many sails are attached to a Windmill Bearing and whether it is turning.").define("showWindmillInfo", true);
        SHOW_WATER_PUMP_INFO = builder.comment("Shows whether a Water Pump has pipes in water and an open pipe end to pump into.").define("showWaterPumpInfo", true);
        SHOW_WATER_TANK_INFO = builder.comment("Shows how much water is stored in a Water Tank.").define("showWaterTankInfo", true);
        SHOW_CELLAR_INFO = builder.comment("Shows whether a Cellar is locked and how to open it.").define("showCellarInfo", true);
        SHOW_MAILBOX_INFO = builder.comment("Shows what lies in an open Mailbox and how to open, empty or close it.").define("showMailboxInfo", true);
        builder.pop();

        builder.comment("Everything that does not fit anywhere else.").push("Misc");
        ENABLE_FIREFLIES = builder.comment("Fireflies swirl around Sunthorn Blossoms at night when it is not raining.").define("enableFireflies", true);
        builder.pop();
        COMMON_CONFIG = builder.build();
    }

    public static void sync() {
        windmillSpeedMultiplier = WINDMILL_SPEED_MULTIPLIER.get();
        enableWeatherWind = ENABLE_WEATHER_WIND.get();
        enableRaiderPatrols = ENABLE_RAIDER_PATROLS.get();
        enableRaiderAmbushes = ENABLE_RAIDER_AMBUSHES.get();
        raiderSpawnInterval = RAIDER_SPAWN_INTERVAL.get();
        raiderCriticalChance = RAIDER_CRITICAL_CHANCE.get();
        enableHarvesters = ENABLE_HARVESTERS.get();
        enableHarvesterRemains = ENABLE_HARVESTER_REMAINS.get();
        harvesterAggressiveChance = HARVESTER_AGGRESSIVE_CHANCE.get();
        enableHayPileAmbushes = ENABLE_HAY_PILE_AMBUSHES.get();
        showSettlersBowlInfo = SHOW_SETTLERS_BOWL_INFO.get();
        showWindmillInfo = SHOW_WINDMILL_INFO.get();
        showWaterPumpInfo = SHOW_WATER_PUMP_INFO.get();
        showWaterTankInfo = SHOW_WATER_TANK_INFO.get();
        showCellarInfo = SHOW_CELLAR_INFO.get();
        showMailboxInfo = SHOW_MAILBOX_INFO.get();
        enableFireflies = ENABLE_FIREFLIES.get();
    }
}
