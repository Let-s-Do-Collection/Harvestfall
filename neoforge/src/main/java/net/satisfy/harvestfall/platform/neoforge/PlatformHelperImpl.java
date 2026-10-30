package net.satisfy.harvestfall.platform.neoforge;

import net.satisfy.harvestfall.neoforge.config.HarvestfallNeoForgeConfig;

public class PlatformHelperImpl {
    public static double getWindmillSpeedMultiplier() {
        return HarvestfallNeoForgeConfig.windmillSpeedMultiplier;
    }

    public static boolean isWeatherWindEnabled() {
        return HarvestfallNeoForgeConfig.enableWeatherWind;
    }

    public static boolean isRaiderPatrolsEnabled() {
        return HarvestfallNeoForgeConfig.enableRaiderPatrols;
    }

    public static boolean isRaiderAmbushesEnabled() {
        return HarvestfallNeoForgeConfig.enableRaiderAmbushes;
    }

    public static boolean isRaiderProwlersEnabled() {
        return HarvestfallNeoForgeConfig.enableRaiderProwlers;
    }

    public static int getRaiderSpawnInterval() {
        return HarvestfallNeoForgeConfig.raiderSpawnInterval;
    }

    public static int getRaiderMaxNearby() {
        return HarvestfallNeoForgeConfig.raiderMaxNearby;
    }

    public static float getRaiderCriticalChance() {
        return HarvestfallNeoForgeConfig.raiderCriticalChance / 100.0F;
    }

    public static int getRaiderReinforcementRange() {
        return HarvestfallNeoForgeConfig.raiderReinforcementRange;
    }

    public static int getRaiderReinforcementMaxNearby() {
        return HarvestfallNeoForgeConfig.raiderReinforcementMaxNearby;
    }

    public static float getCinderraiderChance() {
        return HarvestfallNeoForgeConfig.cinderraiderChance / 100.0F;
    }

    public static float getCinderraiderHealerChance() {
        return HarvestfallNeoForgeConfig.cinderraiderHealerChance / 100.0F;
    }

    public static int getCinderraiderBoltDamage() {
        return HarvestfallNeoForgeConfig.cinderraiderBoltDamage;
    }

    public static int getCinderraiderRingDamage() {
        return HarvestfallNeoForgeConfig.cinderraiderRingDamage;
    }

    public static boolean isHarrowerAlarmEnabled() {
        return HarvestfallNeoForgeConfig.enableHarrowerAlarm;
    }

    public static int getHarrowerAlarmCooldown() {
        return HarvestfallNeoForgeConfig.harrowerAlarmCooldown;
    }

    public static int getBigCheeseWarningTime() {
        return HarvestfallNeoForgeConfig.bigCheeseWarningTime;
    }

    public static int getBigCheeseSteamDamage() {
        return HarvestfallNeoForgeConfig.bigCheeseSteamDamage;
    }

    public static int getBigCheeseSprayInterval() {
        return HarvestfallNeoForgeConfig.bigCheeseSprayInterval;
    }

    public static int getBigCheeseSprayDamage() {
        return HarvestfallNeoForgeConfig.bigCheeseSprayDamage;
    }

    public static int getBigCheeseMinRavers() {
        return HarvestfallNeoForgeConfig.bigCheeseMinRavers;
    }

    public static int getBigCheeseMaxRavers() {
        return HarvestfallNeoForgeConfig.bigCheeseMaxRavers;
    }

    public static int getBigCheeseAfterhourHealth() {
        return HarvestfallNeoForgeConfig.bigCheeseAfterhourHealth;
    }

    public static int getBigCheeseShockDamage() {
        return HarvestfallNeoForgeConfig.bigCheeseShockDamage;
    }

    public static int getBigCheeseShockDuration() {
        return HarvestfallNeoForgeConfig.bigCheeseShockDuration;
    }

    public static int getBigCheeseSpeakerDamage() {
        return HarvestfallNeoForgeConfig.bigCheeseSpeakerDamage;
    }

    public static boolean isHarvestersEnabled() {
        return HarvestfallNeoForgeConfig.enableHarvesters;
    }

    public static boolean isHarvesterRemainsEnabled() {
        return HarvestfallNeoForgeConfig.enableHarvesterRemains;
    }

    public static float getHarvesterAggressiveChance() {
        return HarvestfallNeoForgeConfig.harvesterAggressiveChance / 100.0F;
    }

    public static int getHarvesterCriticalDamage() {
        return HarvestfallNeoForgeConfig.harvesterCriticalDamage;
    }

    public static int getHarvesterKickDamage() {
        return HarvestfallNeoForgeConfig.harvesterKickDamage;
    }

    public static int getHarvesterCompanionDuration() {
        return HarvestfallNeoForgeConfig.harvesterCompanionDuration;
    }

    public static int getHarvesterArrowChargeCost() {
        return HarvestfallNeoForgeConfig.harvesterArrowChargeCost;
    }

    public static int getShockedArrowDuration() {
        return HarvestfallNeoForgeConfig.shockedArrowDuration;
    }

    public static boolean isHayPileAmbushesEnabled() {
        return HarvestfallNeoForgeConfig.enableHayPileAmbushes;
    }

    public static float getStrawlurkerCriticalChance() {
        return HarvestfallNeoForgeConfig.strawlurkerCriticalChance / 100.0F;
    }

    public static int getStrawlurkerCriticalDamage() {
        return HarvestfallNeoForgeConfig.strawlurkerCriticalDamage;
    }

    public static int getStrawlurkerSlamDamage() {
        return HarvestfallNeoForgeConfig.strawlurkerSlamDamage;
    }

    public static boolean isDustStormsEnabled() {
        return HarvestfallNeoForgeConfig.enableDustStorms;
    }

    public static boolean isDustStormCropDamageEnabled() {
        return HarvestfallNeoForgeConfig.enableDustStormCropDamage;
    }

    public static float getDustStormCropDamageChance() {
        return HarvestfallNeoForgeConfig.dustStormCropDamageChance / 100.0F;
    }

    public static int getRaiderHealth() {
        return HarvestfallNeoForgeConfig.RAIDER_HEALTH.get();
    }

    public static int getRaiderAttackDamage() {
        return HarvestfallNeoForgeConfig.RAIDER_ATTACK_DAMAGE.get();
    }

    public static int getRaiderArmor() {
        return HarvestfallNeoForgeConfig.RAIDER_ARMOR.get();
    }

    public static float getIronwardenPatrolChance() {
        return HarvestfallNeoForgeConfig.ironwardenPatrolChance / 100.0F;
    }

    public static float getIronwardenBlockChance() {
        return HarvestfallNeoForgeConfig.ironwardenBlockChance / 100.0F;
    }

    public static int getIronwardenHealth() {
        return HarvestfallNeoForgeConfig.IRONWARDEN_HEALTH.get();
    }

    public static int getIronwardenAttackDamage() {
        return HarvestfallNeoForgeConfig.IRONWARDEN_ATTACK_DAMAGE.get();
    }

    public static int getIronwardenArmor() {
        return HarvestfallNeoForgeConfig.IRONWARDEN_ARMOR.get();
    }

    public static int getCinderraiderHealth() {
        return HarvestfallNeoForgeConfig.CINDERRAIDER_HEALTH.get();
    }

    public static int getCinderraiderAttackDamage() {
        return HarvestfallNeoForgeConfig.CINDERRAIDER_ATTACK_DAMAGE.get();
    }

    public static int getHarrowerHealth() {
        return HarvestfallNeoForgeConfig.HARROWER_HEALTH.get();
    }

    public static int getHarvesterHealth() {
        return HarvestfallNeoForgeConfig.HARVESTER_HEALTH.get();
    }

    public static int getHarvesterAttackDamage() {
        return HarvestfallNeoForgeConfig.HARVESTER_ATTACK_DAMAGE.get();
    }

    public static int getHarvesterArmor() {
        return HarvestfallNeoForgeConfig.HARVESTER_ARMOR.get();
    }

    public static int getStrawlurkerHealth() {
        return HarvestfallNeoForgeConfig.STRAWLURKER_HEALTH.get();
    }

    public static int getStrawlurkerAttackDamage() {
        return HarvestfallNeoForgeConfig.STRAWLURKER_ATTACK_DAMAGE.get();
    }

    public static int getStrawlurkerArmor() {
        return HarvestfallNeoForgeConfig.STRAWLURKER_ARMOR.get();
    }

    public static int getBigCheeseHealth() {
        return HarvestfallNeoForgeConfig.BIG_CHEESE_HEALTH.get();
    }

    public static int getBigCheeseArmor() {
        return HarvestfallNeoForgeConfig.BIG_CHEESE_ARMOR.get();
    }

    public static int getSpeakerHealth() {
        return HarvestfallNeoForgeConfig.SPEAKER_HEALTH.get();
    }

    public static int getCourierHealth() {
        return HarvestfallNeoForgeConfig.COURIER_HEALTH.get();
    }

    public static int getRaverHealth() {
        return HarvestfallNeoForgeConfig.RAVER_HEALTH.get();
    }

    public static int getDustDevilHealth() {
        return HarvestfallNeoForgeConfig.DUST_DEVIL_HEALTH.get();
    }

    public static boolean isRaverDamageEnabled() {
        return HarvestfallNeoForgeConfig.ENABLE_RAVER_DAMAGE.get();
    }

    public static boolean showSettlersBowlInfo() {
        return HarvestfallNeoForgeConfig.showSettlersBowlInfo;
    }

    public static boolean showWindmillInfo() {
        return HarvestfallNeoForgeConfig.showWindmillInfo;
    }

    public static boolean showWindVaneInfo() {
        return HarvestfallNeoForgeConfig.showWindVaneInfo;
    }

    public static boolean showRaidDeckInfo() {
        return HarvestfallNeoForgeConfig.showRaidDeckInfo;
    }

    public static boolean showWaterPumpInfo() {
        return HarvestfallNeoForgeConfig.showWaterPumpInfo;
    }

    public static boolean showWaterTankInfo() {
        return HarvestfallNeoForgeConfig.showWaterTankInfo;
    }

    public static boolean showCellarInfo() {
        return HarvestfallNeoForgeConfig.showCellarInfo;
    }

    public static boolean showMailboxInfo() {
        return HarvestfallNeoForgeConfig.showMailboxInfo;
    }

    public static boolean showSaddleRackInfo() {
        return HarvestfallNeoForgeConfig.showSaddleRackInfo;
    }

    public static boolean showHarvesterInfo() {
        return HarvestfallNeoForgeConfig.showHarvesterInfo;
    }

    public static boolean showSpotlightInfo() {
        return HarvestfallNeoForgeConfig.showSpotlightInfo;
    }

    public static int getBleedingEffectDuration() {
        return HarvestfallNeoForgeConfig.bleedingEffectDuration;
    }

    public static int getBleedingEffectInterval() {
        return HarvestfallNeoForgeConfig.bleedingEffectInterval;
    }

    public static int getBleedingEffectDamage() {
        return HarvestfallNeoForgeConfig.bleedingEffectDamage;
    }

    public static boolean reduceFlashingLights() {
        return HarvestfallNeoForgeConfig.reduceFlashingLights;
    }

    public static void setReduceFlashingLights(boolean reduce) {
        HarvestfallNeoForgeConfig.REDUCE_FLASHING_LIGHTS.set(reduce);
        HarvestfallNeoForgeConfig.REDUCE_FLASHING_LIGHTS.save();
        HarvestfallNeoForgeConfig.reduceFlashingLights = reduce;
    }

    public static boolean isFirefliesEnabled() {
        return HarvestfallNeoForgeConfig.enableFireflies;
    }

    public static int getHarvestfallStewNutrition() {
        return HarvestfallNeoForgeConfig.HARVESTFALL_STEW_NUTRITION.get();
    }

    public static double getHarvestfallStewSaturation() {
        return HarvestfallNeoForgeConfig.HARVESTFALL_STEW_SATURATION.get();
    }

    public static int getTransformerRange() {
        return HarvestfallNeoForgeConfig.transformerRange;
    }

    public static boolean isTransformerOverloadEnabled() {
        return HarvestfallNeoForgeConfig.enableTransformerOverload;
    }

    public static int getTransformerMaxLoad() {
        return HarvestfallNeoForgeConfig.transformerMaxLoad;
    }

    public static int getTransformerOverloadDuration() {
        return HarvestfallNeoForgeConfig.transformerOverloadDuration;
    }

    public static boolean isTransformerLightningEnabled() {
        return HarvestfallNeoForgeConfig.enableTransformerLightning;
    }

    public static int getTransformerOverchargeDuration() {
        return HarvestfallNeoForgeConfig.transformerOverchargeDuration;
    }

    public static double getTransformerOverchargeMultiplier() {
        return HarvestfallNeoForgeConfig.transformerOverchargeMultiplier;
    }

    public static boolean showTransformerInfo() {
        return HarvestfallNeoForgeConfig.showTransformerInfo;
    }

    public static boolean isShutterSwingingEnabled() {
        return HarvestfallNeoForgeConfig.enableShutterSwinging;
    }

    public static boolean isShutterBreakingPotsEnabled() {
        return HarvestfallNeoForgeConfig.enableShutterBreakingPots;
    }

    public static int getWarningLightRange() {
        return HarvestfallNeoForgeConfig.warningLightRange;
    }

    public static boolean showWarningLightInfo() {
        return HarvestfallNeoForgeConfig.showWarningLightInfo;
    }

    public static boolean showBigButtonInfo() {
        return HarvestfallNeoForgeConfig.showBigButtonInfo;
    }

    public static boolean showShutterInfo() {
        return HarvestfallNeoForgeConfig.showShutterInfo;
    }

    public static boolean showWindowsillLedgeInfo() {
        return HarvestfallNeoForgeConfig.showWindowsillLedgeInfo;
    }
}
