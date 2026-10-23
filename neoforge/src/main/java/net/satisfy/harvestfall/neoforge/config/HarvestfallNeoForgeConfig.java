package net.satisfy.harvestfall.neoforge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class HarvestfallNeoForgeConfig {
    public static final ModConfigSpec COMMON_CONFIG;
    public static final ModConfigSpec STARTUP_CONFIG;
    public static final ModConfigSpec.DoubleValue WINDMILL_SPEED_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ENABLE_WEATHER_WIND;
    public static final ModConfigSpec.BooleanValue ENABLE_RAIDER_PATROLS;
    public static final ModConfigSpec.BooleanValue ENABLE_RAIDER_AMBUSHES;
    public static final ModConfigSpec.BooleanValue ENABLE_RAIDER_PROWLERS;
    public static final ModConfigSpec.IntValue RAIDER_SPAWN_INTERVAL;
    public static final ModConfigSpec.IntValue RAIDER_MAX_NEARBY;
    public static final ModConfigSpec.IntValue RAIDER_CRITICAL_CHANCE;
    public static final ModConfigSpec.IntValue CINDERRAIDER_CHANCE;
    public static final ModConfigSpec.IntValue CINDERRAIDER_HEALER_CHANCE;
    public static final ModConfigSpec.IntValue CINDERRAIDER_BOLT_DAMAGE;
    public static final ModConfigSpec.IntValue CINDERRAIDER_RING_DAMAGE;
    public static final ModConfigSpec.BooleanValue ENABLE_HARROWER_ALARM;
    public static final ModConfigSpec.IntValue HARROWER_ALARM_COOLDOWN;
    public static final ModConfigSpec.BooleanValue ENABLE_HARVESTERS;
    public static final ModConfigSpec.BooleanValue ENABLE_HARVESTER_REMAINS;
    public static final ModConfigSpec.IntValue HARVESTER_AGGRESSIVE_CHANCE;
    public static final ModConfigSpec.IntValue HARVESTER_CRITICAL_DAMAGE;
    public static final ModConfigSpec.IntValue HARVESTER_KICK_DAMAGE;
    public static final ModConfigSpec.IntValue HARVESTER_COMPANION_DURATION;
    public static final ModConfigSpec.BooleanValue ENABLE_HAY_PILE_AMBUSHES;
    public static final ModConfigSpec.IntValue STRAWLURKER_CRITICAL_CHANCE;
    public static final ModConfigSpec.IntValue STRAWLURKER_CRITICAL_DAMAGE;
    public static final ModConfigSpec.IntValue STRAWLURKER_SLAM_DAMAGE;
    public static final ModConfigSpec.BooleanValue ENABLE_DUST_STORMS;
    public static final ModConfigSpec.BooleanValue ENABLE_DUST_STORM_CROP_DAMAGE;
    public static final ModConfigSpec.IntValue DUST_STORM_CROP_DAMAGE_CHANCE;
    public static final ModConfigSpec.IntValue RAIDER_HEALTH;
    public static final ModConfigSpec.IntValue RAIDER_ATTACK_DAMAGE;
    public static final ModConfigSpec.IntValue RAIDER_ARMOR;
    public static final ModConfigSpec.IntValue CINDERRAIDER_HEALTH;
    public static final ModConfigSpec.IntValue CINDERRAIDER_ATTACK_DAMAGE;
    public static final ModConfigSpec.IntValue HARROWER_HEALTH;
    public static final ModConfigSpec.IntValue HARVESTER_HEALTH;
    public static final ModConfigSpec.IntValue HARVESTER_ATTACK_DAMAGE;
    public static final ModConfigSpec.IntValue HARVESTER_ARMOR;
    public static final ModConfigSpec.IntValue STRAWLURKER_HEALTH;
    public static final ModConfigSpec.IntValue STRAWLURKER_ATTACK_DAMAGE;
    public static final ModConfigSpec.IntValue STRAWLURKER_ARMOR;
    public static final ModConfigSpec.BooleanValue SHOW_SETTLERS_BOWL_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_WINDMILL_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_WATER_PUMP_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_WATER_TANK_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_CELLAR_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_MAILBOX_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_HARVESTER_INFO;
    public static final ModConfigSpec.IntValue BLEEDING_EFFECT_DURATION;
    public static final ModConfigSpec.IntValue BLEEDING_EFFECT_INTERVAL;
    public static final ModConfigSpec.IntValue BLEEDING_EFFECT_DAMAGE;
    public static final ModConfigSpec.BooleanValue ENABLE_FIREFLIES;
    public static final ModConfigSpec.IntValue HARVESTFALL_STEW_NUTRITION;
    public static final ModConfigSpec.DoubleValue HARVESTFALL_STEW_SATURATION;

    public static double windmillSpeedMultiplier = 1.0;
    public static boolean enableWeatherWind = true;
    public static boolean enableRaiderPatrols = true;
    public static boolean enableRaiderAmbushes = true;
    public static boolean enableRaiderProwlers = true;
    public static int raiderSpawnInterval = 1200;
    public static int raiderMaxNearby = 8;
    public static int raiderCriticalChance = 20;
    public static int cinderraiderChance = 40;
    public static int cinderraiderHealerChance = 30;
    public static int cinderraiderBoltDamage = 5;
    public static int cinderraiderRingDamage = 4;
    public static boolean enableHarrowerAlarm = true;
    public static int harrowerAlarmCooldown = 1800;
    public static boolean enableHarvesters = true;
    public static boolean enableHarvesterRemains = true;
    public static int harvesterAggressiveChance = 80;
    public static int harvesterCriticalDamage = 8;
    public static int harvesterKickDamage = 4;
    public static int harvesterCompanionDuration = 1800;
    public static boolean enableHayPileAmbushes = true;
    public static int strawlurkerCriticalChance = 25;
    public static int strawlurkerCriticalDamage = 9;
    public static int strawlurkerSlamDamage = 6;
    public static boolean enableDustStorms = true;
    public static boolean enableDustStormCropDamage = true;
    public static int dustStormCropDamageChance = 10;
    public static boolean showSettlersBowlInfo = true;
    public static boolean showWindmillInfo = true;
    public static boolean showWaterPumpInfo = true;
    public static boolean showWaterTankInfo = true;
    public static boolean showCellarInfo = true;
    public static boolean showMailboxInfo = true;
    public static boolean showHarvesterInfo = true;
    public static int bleedingEffectDuration = 180;
    public static int bleedingEffectInterval = 30;
    public static int bleedingEffectDamage = 1;
    public static boolean enableFireflies = true;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ModConfigSpec.Builder startup = new ModConfigSpec.Builder();
        builder.comment("How windmills turn in the wind.").push("Windmill");
        WINDMILL_SPEED_MULTIPLIER = builder.comment("How fast windmills turn. 1.0 = normal speed, 2.0 = twice as fast.").defineInRange("windmillSpeedMultiplier", 1.0, 0.1, 5.0);
        ENABLE_WEATHER_WIND = builder.comment("Windmills turn faster while it rains and fastest during thunderstorms.").define("enableWeatherWind", true);
        builder.pop();

        builder.comment("Raiders roaming the prairie and lurking around farmsteads.").push("Raiders");
        ENABLE_RAIDER_PATROLS = builder.comment("Raiders patrol the roads in groups of two or three.").define("enableRaiderPatrols", true);
        ENABLE_RAIDER_AMBUSHES = builder.comment("Invisible Raiders lie in wait around farmsteads and attack once they are spotted.").define("enableRaiderAmbushes", true);
        ENABLE_RAIDER_PROWLERS = builder.comment("Invisible Raiders prowl through the fields and attack once they are spotted.").define("enableRaiderProwlers", true);
        RAIDER_SPAWN_INTERVAL = builder.comment("Every how many ticks Raiders may appear near players in the Harvestfall biome. 20 ticks = 1 second.").defineInRange("raiderSpawnInterval", 1200, 200, 24000);
        RAIDER_MAX_NEARBY = builder.comment("How many Raiders may be around a player before no more appear. Twice as many at night.").defineInRange("raiderMaxNearby", 8, 1, 64);
        RAIDER_CRITICAL_CHANCE = builder.comment("Chance in percent that a Raider attack is a critical hit that deals extra damage and causes Bleeding.").defineInRange("raiderCriticalChance", 20, 0, 100);
        builder.pop();

        builder.comment("Cinderraiders that join Raider patrols and cast fire.").push("Cinderraiders");
        CINDERRAIDER_CHANCE = builder.comment("Chance in percent that a Cinderraider joins a Raider patrol or squad.").defineInRange("cinderraiderChance", 40, 0, 100);
        CINDERRAIDER_HEALER_CHANCE = builder.comment("Chance in percent that a Cinderraider heals other Raiders instead of casting fire bolts.").defineInRange("cinderraiderHealerChance", 30, 0, 100);
        CINDERRAIDER_BOLT_DAMAGE = builder.comment("Damage of a Cinderraider fire bolt in health points. 2 points = 1 heart.").defineInRange("cinderraiderBoltDamage", 5, 0, 100);
        CINDERRAIDER_RING_DAMAGE = builder.comment("Damage of the fire ring a Cinderraider casts around itself in health points. 2 points = 1 heart.").defineInRange("cinderraiderRingDamage", 4, 0, 100);
        builder.pop();

        builder.comment("Harrowers guarding the Raider camps.").push("Harrowers");
        ENABLE_HARROWER_ALARM = builder.comment("Harrowers blow their horn when they spot you and call Raiders for help.").define("enableHarrowerAlarm", true);
        HARROWER_ALARM_COOLDOWN = builder.comment("How many ticks a Harrower waits before it can blow its horn again. 20 ticks = 1 second.").defineInRange("harrowerAlarmCooldown", 1800, 200, 24000);
        builder.pop();

        builder.comment("Harvesters working the crop fields.").push("Harvesters");
        ENABLE_HARVESTERS = builder.comment("Harvesters roam the crop fields and never leave them.").define("enableHarvesters", true);
        ENABLE_HARVESTER_REMAINS = builder.comment("Broken Harvesters lie on the crop fields and never despawn.").define("enableHarvesterRemains", true);
        HARVESTER_AGGRESSIVE_CHANCE = builder.comment("Chance in percent that a Harvester attacks on sight. The others only fight back when hit.").defineInRange("harvesterAggressiveChance", 80, 0, 100);
        HARVESTER_CRITICAL_DAMAGE = builder.comment("Damage of a Harvester critical hit in health points. 2 points = 1 heart.").defineInRange("harvesterCriticalDamage", 8, 0, 100);
        HARVESTER_KICK_DAMAGE = builder.comment("Damage of a Harvester kick in health points. 2 points = 1 heart.").defineInRange("harvesterKickDamage", 4, 0, 100);
        HARVESTER_COMPANION_DURATION = builder.comment("How many ticks a repaired Harvester fights for you. 20 ticks = 1 second.").defineInRange("harvesterCompanionDuration", 1800, 200, 24000);
        builder.pop();

        builder.comment("Strawlurkers hiding inside hay piles.").push("Strawlurkers");
        ENABLE_HAY_PILE_AMBUSHES = builder.comment("Some hay piles rustle and shed straw. A Strawlurker leaps out when you come close.").define("enableHayPileAmbushes", true);
        STRAWLURKER_CRITICAL_CHANCE = builder.comment("Chance in percent that a Strawlurker attack is a critical hit that knocks you back.").defineInRange("strawlurkerCriticalChance", 25, 0, 100);
        STRAWLURKER_CRITICAL_DAMAGE = builder.comment("Damage of a Strawlurker critical hit in health points. 2 points = 1 heart.").defineInRange("strawlurkerCriticalDamage", 9, 0, 100);
        STRAWLURKER_SLAM_DAMAGE = builder.comment("Damage a Strawlurker deals when it lands on you after leaping out of a hay pile, in health points. 2 points = 1 heart.").defineInRange("strawlurkerSlamDamage", 6, 0, 100);
        builder.pop();

        builder.comment("Dust storms that sweep over the Harvestfall biome instead of rain.").push("Dust Storms");
        ENABLE_DUST_STORMS = builder.comment("Rain turns into a dust storm in the Harvestfall biome. Wearing a Raider Mask helps you see.").define("enableDustStorms", true);
        ENABLE_DUST_STORM_CROP_DAMAGE = builder.comment("Dust storms set back the growth of crops that stand under the open sky.").define("enableDustStormCropDamage", true);
        DUST_STORM_CROP_DAMAGE_CHANCE = builder.comment("Chance in percent that an exposed crop near a player loses one growth stage when the storm hits it.").defineInRange("dustStormCropDamageChance", 10, 0, 100);
        builder.pop();

        startup.comment("Health, damage and armor of the creatures. Changes need a game restart.").push("Mob Stats");
        RAIDER_HEALTH = startup.comment("Health points of a Raider. 2 points = 1 heart. Changes need a game restart.").defineInRange("raiderHealth", 24, 1, 1024);
        RAIDER_ATTACK_DAMAGE = startup.comment("Damage of a normal Raider attack in health points. 2 points = 1 heart. Changes need a game restart.").defineInRange("raiderAttackDamage", 5, 0, 100);
        RAIDER_ARMOR = startup.comment("Armor points of a Raider. Changes need a game restart.").defineInRange("raiderArmor", 2, 0, 30);
        CINDERRAIDER_HEALTH = startup.comment("Health points of a Cinderraider. 2 points = 1 heart. Changes need a game restart.").defineInRange("cinderraiderHealth", 20, 1, 1024);
        CINDERRAIDER_ATTACK_DAMAGE = startup.comment("Damage of a normal Cinderraider attack in health points. 2 points = 1 heart. Changes need a game restart.").defineInRange("cinderraiderAttackDamage", 3, 0, 100);
        HARROWER_HEALTH = startup.comment("Health points of a Harrower. 2 points = 1 heart. Changes need a game restart.").defineInRange("harrowerHealth", 24, 1, 1024);
        HARVESTER_HEALTH = startup.comment("Health points of a Harvester. 2 points = 1 heart. Changes need a game restart.").defineInRange("harvesterHealth", 60, 1, 1024);
        HARVESTER_ATTACK_DAMAGE = startup.comment("Damage of a normal Harvester attack in health points. 2 points = 1 heart. Changes need a game restart.").defineInRange("harvesterAttackDamage", 14, 0, 100);
        HARVESTER_ARMOR = startup.comment("Armor points of a Harvester. Changes need a game restart.").defineInRange("harvesterArmor", 6, 0, 30);
        STRAWLURKER_HEALTH = startup.comment("Health points of a Strawlurker. 2 points = 1 heart. Changes need a game restart.").defineInRange("strawlurkerHealth", 22, 1, 1024);
        STRAWLURKER_ATTACK_DAMAGE = startup.comment("Damage of a normal Strawlurker attack in health points. 2 points = 1 heart. Changes need a game restart.").defineInRange("strawlurkerAttackDamage", 4, 0, 100);
        STRAWLURKER_ARMOR = startup.comment("Armor points of a Strawlurker. Changes need a game restart.").defineInRange("strawlurkerArmor", 2, 0, 30);
        startup.pop();

        builder.comment("Info panels shown when looking at a block. Only affects your own screen.").push("Info Tooltips");
        SHOW_SETTLERS_BOWL_INFO = builder.comment("Shows the ingredients and stirring progress of the Settler's Bowl.").define("showSettlersBowlInfo", true);
        SHOW_WINDMILL_INFO = builder.comment("Shows how many sails are attached to a Windmill Bearing and whether it is turning.").define("showWindmillInfo", true);
        SHOW_WATER_PUMP_INFO = builder.comment("Shows whether a Water Pump has pipes in water and an open pipe end to pump into.").define("showWaterPumpInfo", true);
        SHOW_WATER_TANK_INFO = builder.comment("Shows how much water is stored in a Water Tank.").define("showWaterTankInfo", true);
        SHOW_CELLAR_INFO = builder.comment("Shows whether a Cellar is locked and how to open it.").define("showCellarInfo", true);
        SHOW_MAILBOX_INFO = builder.comment("Shows what lies in an open Mailbox and how to open, empty or close it.").define("showMailboxInfo", true);
        SHOW_HARVESTER_INFO = builder.comment("Shows what a broken Harvester needs to be repaired and how long a repaired one keeps fighting for you.").define("showHarvesterInfo", true);
        builder.pop();

        builder.comment("Fine-tuning of the effects.").push("Effects");
        builder.comment("Bleeding from Raider critical hits and the Battered Axe.").push("Bleeding Effect");
        BLEEDING_EFFECT_DURATION = builder.comment("How many ticks Bleeding lasts. 20 ticks = 1 second.").defineInRange("bleedingEffectDuration", 180, 20, 1200);
        BLEEDING_EFFECT_INTERVAL = builder.comment("Every how many ticks Bleeding hurts you. 20 ticks = 1 second.").defineInRange("bleedingEffectInterval", 30, 10, 200);
        BLEEDING_EFFECT_DAMAGE = builder.comment("Health points lost each time. 2 points = 1 heart.").defineInRange("bleedingEffectDamage", 1, 1, 10);
        builder.pop();
        builder.pop();

        builder.comment("Everything that does not fit anywhere else.").push("Misc");
        ENABLE_FIREFLIES = builder.comment("Fireflies swirl around Sunthorn Blossoms at night when it is not raining.").define("enableFireflies", true);
        builder.pop();

        startup.comment("Hunger and saturation of the food items. Changes need a game restart.").push("Food");
        HARVESTFALL_STEW_NUTRITION = startup.comment("Hunger points restored by Harvestfall Stew. 2 points = 1 drumstick.").defineInRange("harvestfallStewNutrition", 14, 0, 20);
        HARVESTFALL_STEW_SATURATION = startup.comment("Saturation given by Harvestfall Stew, multiplied with its hunger points.").defineInRange("harvestfallStewSaturation", 1.0, 0.0, 2.0);
        startup.pop();

        COMMON_CONFIG = builder.build();
        STARTUP_CONFIG = startup.build();
    }

    public static void sync() {
        windmillSpeedMultiplier = WINDMILL_SPEED_MULTIPLIER.get();
        enableWeatherWind = ENABLE_WEATHER_WIND.get();
        enableRaiderPatrols = ENABLE_RAIDER_PATROLS.get();
        enableRaiderAmbushes = ENABLE_RAIDER_AMBUSHES.get();
        enableRaiderProwlers = ENABLE_RAIDER_PROWLERS.get();
        raiderSpawnInterval = RAIDER_SPAWN_INTERVAL.get();
        raiderMaxNearby = RAIDER_MAX_NEARBY.get();
        raiderCriticalChance = RAIDER_CRITICAL_CHANCE.get();
        cinderraiderChance = CINDERRAIDER_CHANCE.get();
        cinderraiderHealerChance = CINDERRAIDER_HEALER_CHANCE.get();
        cinderraiderBoltDamage = CINDERRAIDER_BOLT_DAMAGE.get();
        cinderraiderRingDamage = CINDERRAIDER_RING_DAMAGE.get();
        enableHarrowerAlarm = ENABLE_HARROWER_ALARM.get();
        harrowerAlarmCooldown = HARROWER_ALARM_COOLDOWN.get();
        enableHarvesters = ENABLE_HARVESTERS.get();
        enableHarvesterRemains = ENABLE_HARVESTER_REMAINS.get();
        harvesterAggressiveChance = HARVESTER_AGGRESSIVE_CHANCE.get();
        harvesterCriticalDamage = HARVESTER_CRITICAL_DAMAGE.get();
        harvesterKickDamage = HARVESTER_KICK_DAMAGE.get();
        harvesterCompanionDuration = HARVESTER_COMPANION_DURATION.get();
        enableHayPileAmbushes = ENABLE_HAY_PILE_AMBUSHES.get();
        strawlurkerCriticalChance = STRAWLURKER_CRITICAL_CHANCE.get();
        strawlurkerCriticalDamage = STRAWLURKER_CRITICAL_DAMAGE.get();
        strawlurkerSlamDamage = STRAWLURKER_SLAM_DAMAGE.get();
        enableDustStorms = ENABLE_DUST_STORMS.get();
        enableDustStormCropDamage = ENABLE_DUST_STORM_CROP_DAMAGE.get();
        dustStormCropDamageChance = DUST_STORM_CROP_DAMAGE_CHANCE.get();
        showSettlersBowlInfo = SHOW_SETTLERS_BOWL_INFO.get();
        showWindmillInfo = SHOW_WINDMILL_INFO.get();
        showWaterPumpInfo = SHOW_WATER_PUMP_INFO.get();
        showWaterTankInfo = SHOW_WATER_TANK_INFO.get();
        showCellarInfo = SHOW_CELLAR_INFO.get();
        showMailboxInfo = SHOW_MAILBOX_INFO.get();
        showHarvesterInfo = SHOW_HARVESTER_INFO.get();
        bleedingEffectDuration = BLEEDING_EFFECT_DURATION.get();
        bleedingEffectInterval = BLEEDING_EFFECT_INTERVAL.get();
        bleedingEffectDamage = BLEEDING_EFFECT_DAMAGE.get();
        enableFireflies = ENABLE_FIREFLIES.get();
    }
}
