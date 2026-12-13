package net.satisfy.harvestfall.platform.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import net.satisfy.harvestfall.fabric.config.HarvestfallFabricConfig;

public class PlatformHelperImpl {
    private static HarvestfallFabricConfig config() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig();
    }

    public static double getWindmillSpeedMultiplier() {
        return config().windmill.windmillSpeedMultiplier;
    }

    public static boolean isWeatherWindEnabled() {
        return config().windmill.enableWeatherWind;
    }

    public static boolean isRaiderPatrolsEnabled() {
        return config().mobs.raiders.enableRaiderPatrols;
    }

    public static boolean isRaiderAmbushesEnabled() {
        return config().mobs.raiders.enableRaiderAmbushes;
    }

    public static boolean isRaiderProwlersEnabled() {
        return config().mobs.raiders.enableRaiderProwlers;
    }

    public static int getRaiderSpawnInterval() {
        return config().mobs.raiders.raiderSpawnInterval;
    }

    public static int getRaiderMaxNearby() {
        return config().mobs.raiders.raiderMaxNearby;
    }

    public static float getOutlawCriticalChance() {
        return config().mobs.raiders.outlawCriticalChance / 100.0F;
    }

    public static int getRaiderReinforcementRange() {
        return config().mobs.raiders.raiderReinforcementRange;
    }

    public static int getRaiderReinforcementMaxNearby() {
        return config().mobs.raiders.raiderReinforcementMaxNearby;
    }

    public static float getCinderraiderChance() {
        return config().mobs.cinderraiders.cinderraiderChance / 100.0F;
    }

    public static float getCinderraiderHealerChance() {
        return config().mobs.cinderraiders.cinderraiderHealerChance / 100.0F;
    }

    public static int getCinderraiderBoltDamage() {
        return config().mobs.cinderraiders.cinderraiderBoltDamage;
    }

    public static int getCinderraiderRingDamage() {
        return config().mobs.cinderraiders.cinderraiderRingDamage;
    }

    public static boolean isHarrowerSpawnsEnabled() {
        return config().mobs.harrowers.enableHarrowerSpawns;
    }

    public static boolean isHarrowerAlarmEnabled() {
        return config().mobs.harrowers.enableHarrowerAlarm;
    }

    public static int getHarrowerAlarmCooldown() {
        return config().mobs.harrowers.harrowerAlarmCooldown;
    }

    public static int getBigCheeseWarningTime() {
        return config().mobs.bigCheese.bigCheeseWarningTime;
    }

    public static int getBigCheeseSteamDamage() {
        return config().mobs.bigCheese.bigCheeseSteamDamage;
    }

    public static int getBigCheeseSprayInterval() {
        return config().mobs.bigCheese.bigCheeseSprayInterval;
    }

    public static int getBigCheeseSprayDamage() {
        return config().mobs.bigCheese.bigCheeseSprayDamage;
    }

    public static int getBigCheeseMinRavingPillagers() {
        return config().mobs.bigCheese.bigCheeseMinRavingPillagers;
    }

    public static int getBigCheeseMaxRavingPillagers() {
        return config().mobs.bigCheese.bigCheeseMaxRavingPillagers;
    }

    public static int getBigCheeseAfterhourHealth() {
        return config().mobs.bigCheese.bigCheeseAfterhourHealth;
    }

    public static int getBigCheeseShockDamage() {
        return config().mobs.bigCheese.bigCheeseShockDamage;
    }

    public static int getBigCheeseShockDuration() {
        return config().mobs.bigCheese.bigCheeseShockDuration;
    }

    public static int getBigCheeseSpeakerDamage() {
        return config().mobs.bigCheese.bigCheeseSpeakerDamage;
    }

    public static boolean isHarvestersEnabled() {
        return config().mobs.harvesters.enableHarvesters;
    }

    public static boolean isHarvesterRemainsEnabled() {
        return config().mobs.harvesters.enableHarvesterRemains;
    }

    public static float getHarvesterAggressiveChance() {
        return config().mobs.harvesters.harvesterAggressiveChance / 100.0F;
    }

    public static int getHarvesterCriticalDamage() {
        return config().mobs.harvesters.harvesterCriticalDamage;
    }

    public static int getHarvesterKickDamage() {
        return config().mobs.harvesters.harvesterKickDamage;
    }

    public static int getHarvesterCompanionDuration() {
        return config().mobs.harvesters.harvesterCompanionDuration;
    }

    public static int getHarvesterArrowChargeCost() {
        return config().mobs.harvesters.harvesterArrowChargeCost;
    }

    public static int getShockedArrowDuration() {
        return config().mobs.harvesters.shockedArrowDuration;
    }

    public static boolean isHayPileAmbushesEnabled() {
        return config().mobs.strawlurkers.enableHayPileAmbushes;
    }

    public static float getStrawlurkerCriticalChance() {
        return config().mobs.strawlurkers.strawlurkerCriticalChance / 100.0F;
    }

    public static int getStrawlurkerCriticalDamage() {
        return config().mobs.strawlurkers.strawlurkerCriticalDamage;
    }

    public static int getStrawlurkerSlamDamage() {
        return config().mobs.strawlurkers.strawlurkerSlamDamage;
    }

    public static boolean isDustDevilsEnabled() {
        return config().mobs.dustDevils.enableDustDevils;
    }

    public static float getDustDevilSpawnChance() {
        return config().mobs.dustDevils.dustDevilSpawnChance / 100.0F;
    }

    public static int getDustDevilMaxNearby() {
        return config().mobs.dustDevils.dustDevilMaxNearby;
    }

    public static int getDustDevilNightMaxNearby() {
        return config().mobs.dustDevils.dustDevilNightMaxNearby;
    }

    public static float getDustDevilStormSpawnChance() {
        return config().mobs.dustDevils.dustDevilStormSpawnChance / 100.0F;
    }

    public static int getDustDevilStormMaxNearby() {
        return config().mobs.dustDevils.dustDevilStormMaxNearby;
    }

    public static boolean isDustStormsEnabled() {
        return config().dustStorms.enableDustStorms;
    }

    public static boolean isDustStormCropDamageEnabled() {
        return config().dustStorms.enableDustStormCropDamage;
    }

    public static float getDustStormCropDamageChance() {
        return config().dustStorms.dustStormCropDamageChance / 100.0F;
    }

    public static int getOutlawHealth() {
        return config().mobStats.outlawHealth;
    }

    public static int getOutlawAttackDamage() {
        return config().mobStats.outlawAttackDamage;
    }

    public static int getOutlawArmor() {
        return config().mobStats.outlawArmor;
    }

    public static float getIronwardenPatrolChance() {
        return config().mobs.ironwardens.ironwardenPatrolChance / 100.0F;
    }

    public static float getIronwardenBlockChance() {
        return config().mobs.ironwardens.ironwardenBlockChance / 100.0F;
    }

    public static int getIronwardenHealth() {
        return config().mobStats.ironwardenHealth;
    }

    public static int getIronwardenAttackDamage() {
        return config().mobStats.ironwardenAttackDamage;
    }

    public static int getIronwardenArmor() {
        return config().mobStats.ironwardenArmor;
    }

    public static int getCinderraiderHealth() {
        return config().mobStats.cinderraiderHealth;
    }

    public static int getCinderraiderAttackDamage() {
        return config().mobStats.cinderraiderAttackDamage;
    }

    public static int getHarrowerHealth() {
        return config().mobStats.harrowerHealth;
    }

    public static int getHarvesterHealth() {
        return config().mobStats.harvesterHealth;
    }

    public static int getHarvesterAttackDamage() {
        return config().mobStats.harvesterAttackDamage;
    }

    public static int getHarvesterArmor() {
        return config().mobStats.harvesterArmor;
    }

    public static int getStrawlurkerHealth() {
        return config().mobStats.strawlurkerHealth;
    }

    public static int getStrawlurkerAttackDamage() {
        return config().mobStats.strawlurkerAttackDamage;
    }

    public static int getStrawlurkerArmor() {
        return config().mobStats.strawlurkerArmor;
    }

    public static int getBigCheeseHealth() {
        return config().mobStats.bigCheeseHealth;
    }

    public static int getBigCheeseArmor() {
        return config().mobStats.bigCheeseArmor;
    }

    public static int getSpeakerHealth() {
        return config().mobStats.speakerHealth;
    }

    public static int getCourierHealth() {
        return config().mobStats.courierHealth;
    }

    public static int getRavingPillagerHealth() {
        return config().mobStats.ravingPillagerHealth;
    }

    public static int getDustDevilHealth() {
        return config().mobStats.dustDevilHealth;
    }

    public static boolean isRavingPillagerDamageEnabled() {
        return config().mobStats.enableRavingPillagerDamage;
    }

    public static boolean showSettlersBowlInfo() {
        return config().infoTooltips.showSettlersBowlInfo;
    }

    public static boolean showWindmillInfo() {
        return config().infoTooltips.showWindmillInfo;
    }

    public static boolean showWindVaneInfo() {
        return config().infoTooltips.showWindVaneInfo;
    }

    public static boolean showRaidDeckInfo() {
        return config().infoTooltips.showRaidDeckInfo;
    }

    public static boolean showWaterPumpInfo() {
        return config().infoTooltips.showWaterPumpInfo;
    }

    public static boolean showWaterTankInfo() {
        return config().infoTooltips.showWaterTankInfo;
    }

    public static boolean showCellarInfo() {
        return config().infoTooltips.showCellarInfo;
    }

    public static boolean showMailboxInfo() {
        return config().infoTooltips.showMailboxInfo;
    }

    public static boolean showWardrobeInfo() {
        return config().infoTooltips.showWardrobeInfo;
    }

    public static boolean showSaddleRackInfo() {
        return config().infoTooltips.showSaddleRackInfo;
    }

    public static boolean isPlaceNamesEnabled() {
        return config().placeNames.enablePlaceNames;
    }

    public static double getPlaceNameSizeMultiplier() {
        return config().placeNames.placeNameSizeMultiplier;
    }

    public static int getPlaceNameOffsetX() {
        return config().placeNames.placeNameOffsetX;
    }

    public static int getPlaceNameOffsetY() {
        return config().placeNames.placeNameOffsetY;
    }

    public static int getPlaceNameDuration() {
        return config().placeNames.placeNameDuration;
    }

    public static boolean showHarvesterInfo() {
        return config().infoTooltips.showHarvesterInfo;
    }

    public static boolean showSpotlightInfo() {
        return config().infoTooltips.showSpotlightInfo;
    }

    public static double getStaggeredEffectDurationMultiplier() {
        return config().effects.staggered.staggeredEffectDurationMultiplier;
    }

    public static double getShockedEffectDurationMultiplier() {
        return config().effects.shocked.shockedEffectDurationMultiplier;
    }

    public static double getConcussedEffectDurationMultiplier() {
        return config().effects.concussed.concussedEffectDurationMultiplier;
    }

    public static int getBleedingEffectDuration() {
        return config().effects.bleeding.bleedingEffectDuration;
    }

    public static int getBleedingEffectInterval() {
        return config().effects.bleeding.bleedingEffectInterval;
    }

    public static int getBleedingEffectDamage() {
        return config().effects.bleeding.bleedingEffectDamage;
    }

    public static boolean isBumpSwingingEnabled() {
        return config().misc.enableBumpSwinging;
    }

    public static boolean reduceFlashingLights() {
        return config().misc.reduceFlashingLights;
    }

    public static void setReduceFlashingLights(boolean reduce) {
        config().misc.reduceFlashingLights = reduce;
        AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).save();
    }

    public static boolean isFirefliesEnabled() {
        return config().misc.enableFireflies;
    }

    public static int getHarvestfallStewNutrition() {
        return config().food.harvestfallStewNutrition;
    }

    public static double getHarvestfallStewSaturation() {
        return config().food.harvestfallStewSaturation;
    }

    public static int getTransformerRange() {
        return config().transformer.transformerRange;
    }

    public static boolean isTransformerOverloadEnabled() {
        return config().transformer.enableTransformerOverload;
    }

    public static int getTransformerMaxLoad() {
        return config().transformer.transformerMaxLoad;
    }

    public static int getTransformerOverloadDuration() {
        return config().transformer.transformerOverloadDuration;
    }

    public static boolean isTransformerLightningEnabled() {
        return config().transformer.enableTransformerLightning;
    }

    public static int getTransformerOverchargeDuration() {
        return config().transformer.transformerOverchargeDuration;
    }

    public static double getTransformerOverchargeMultiplier() {
        return config().transformer.transformerOverchargeMultiplier;
    }

    public static boolean showTransformerInfo() {
        return config().infoTooltips.showTransformerInfo;
    }

    public static boolean isShutterSwingingEnabled() {
        return config().shutters.enableShutterSwinging;
    }

    public static boolean isShutterBreakingPotsEnabled() {
        return config().shutters.enableShutterBreakingPots;
    }

    public static boolean isSiloExplosionEnabled() {
        return config().wardBeacon.enableSiloExplosion;
    }

    public static int getWarningLightRange() {
        return config().warningLight.warningLightRange;
    }

    public static boolean showWarningLightInfo() {
        return config().infoTooltips.showWarningLightInfo;
    }

    public static boolean showBigButtonInfo() {
        return config().infoTooltips.showBigButtonInfo;
    }

    public static boolean showShutterInfo() {
        return config().infoTooltips.showShutterInfo;
    }

    public static boolean showWindowsillLedgeInfo() {
        return config().infoTooltips.showWindowsillLedgeInfo;
    }
}
