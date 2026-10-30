package net.satisfy.harvestfall.platform.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import net.satisfy.harvestfall.fabric.config.HarvestfallFabricConfig;

public class PlatformHelperImpl {
    public static double getWindmillSpeedMultiplier() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().windmill.windmillSpeedMultiplier;
    }

    public static boolean isWeatherWindEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().windmill.enableWeatherWind;
    }

    public static boolean isRaiderPatrolsEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.enableRaiderPatrols;
    }

    public static boolean isRaiderAmbushesEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.enableRaiderAmbushes;
    }

    public static boolean isRaiderProwlersEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.enableRaiderProwlers;
    }

    public static int getRaiderSpawnInterval() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.raiderSpawnInterval;
    }

    public static int getRaiderMaxNearby() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.raiderMaxNearby;
    }

    public static float getRaiderCriticalChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.raiderCriticalChance / 100.0F;
    }

    public static int getRaiderReinforcementRange() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.raiderReinforcementRange;
    }

    public static int getRaiderReinforcementMaxNearby() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.raiders.raiderReinforcementMaxNearby;
    }

    public static float getCinderraiderChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.cinderraiders.cinderraiderChance / 100.0F;
    }

    public static float getCinderraiderHealerChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.cinderraiders.cinderraiderHealerChance / 100.0F;
    }

    public static int getCinderraiderBoltDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.cinderraiders.cinderraiderBoltDamage;
    }

    public static int getCinderraiderRingDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.cinderraiders.cinderraiderRingDamage;
    }

    public static boolean isHarrowerAlarmEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harrowers.enableHarrowerAlarm;
    }

    public static int getHarrowerAlarmCooldown() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harrowers.harrowerAlarmCooldown;
    }

    public static int getBigCheeseWarningTime() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseWarningTime;
    }

    public static int getBigCheeseSteamDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseSteamDamage;
    }

    public static int getBigCheeseSprayInterval() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseSprayInterval;
    }

    public static int getBigCheeseSprayDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseSprayDamage;
    }

    public static int getBigCheeseMinRavers() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseMinRavers;
    }

    public static int getBigCheeseMaxRavers() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseMaxRavers;
    }

    public static int getBigCheeseAfterhourHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseAfterhourHealth;
    }

    public static int getBigCheeseShockDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseShockDamage;
    }

    public static int getBigCheeseShockDuration() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseShockDuration;
    }

    public static int getBigCheeseSpeakerDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.bigCheese.bigCheeseSpeakerDamage;
    }

    public static boolean isHarvestersEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.enableHarvesters;
    }

    public static boolean isHarvesterRemainsEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.enableHarvesterRemains;
    }

    public static float getHarvesterAggressiveChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.harvesterAggressiveChance / 100.0F;
    }

    public static int getHarvesterCriticalDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.harvesterCriticalDamage;
    }

    public static int getHarvesterKickDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.harvesterKickDamage;
    }

    public static int getHarvesterCompanionDuration() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.harvesterCompanionDuration;
    }

    public static int getHarvesterArrowChargeCost() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.harvesterArrowChargeCost;
    }

    public static int getShockedArrowDuration() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.harvesters.shockedArrowDuration;
    }

    public static boolean isHayPileAmbushesEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.strawlurkers.enableHayPileAmbushes;
    }

    public static float getStrawlurkerCriticalChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.strawlurkers.strawlurkerCriticalChance / 100.0F;
    }

    public static int getStrawlurkerCriticalDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.strawlurkers.strawlurkerCriticalDamage;
    }

    public static int getStrawlurkerSlamDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.strawlurkers.strawlurkerSlamDamage;
    }

    public static boolean isDustStormsEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().dustStorms.enableDustStorms;
    }

    public static boolean isDustStormCropDamageEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().dustStorms.enableDustStormCropDamage;
    }

    public static float getDustStormCropDamageChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().dustStorms.dustStormCropDamageChance / 100.0F;
    }

    public static int getRaiderHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.raiderHealth;
    }

    public static int getRaiderAttackDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.raiderAttackDamage;
    }

    public static int getRaiderArmor() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.raiderArmor;
    }

    public static float getIronwardenPatrolChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.ironwardens.ironwardenPatrolChance / 100.0F;
    }

    public static float getIronwardenBlockChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobs.ironwardens.ironwardenBlockChance / 100.0F;
    }

    public static int getIronwardenHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.ironwardenHealth;
    }

    public static int getIronwardenAttackDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.ironwardenAttackDamage;
    }

    public static int getIronwardenArmor() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.ironwardenArmor;
    }

    public static int getCinderraiderHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.cinderraiderHealth;
    }

    public static int getCinderraiderAttackDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.cinderraiderAttackDamage;
    }

    public static int getHarrowerHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.harrowerHealth;
    }

    public static int getHarvesterHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.harvesterHealth;
    }

    public static int getHarvesterAttackDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.harvesterAttackDamage;
    }

    public static int getHarvesterArmor() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.harvesterArmor;
    }

    public static int getStrawlurkerHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.strawlurkerHealth;
    }

    public static int getStrawlurkerAttackDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.strawlurkerAttackDamage;
    }

    public static int getStrawlurkerArmor() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.strawlurkerArmor;
    }

    public static int getBigCheeseHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.bigCheeseHealth;
    }

    public static int getBigCheeseArmor() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.bigCheeseArmor;
    }

    public static int getSpeakerHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.speakerHealth;
    }

    public static int getCourierHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.courierHealth;
    }

    public static int getRaverHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.raverHealth;
    }

    public static int getDustDevilHealth() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.dustDevilHealth;
    }

    public static boolean isRaverDamageEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().mobStats.enableRaverDamage;
    }

    public static boolean showSettlersBowlInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showSettlersBowlInfo;
    }

    public static boolean showWindmillInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showWindmillInfo;
    }

    public static boolean showWindVaneInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showWindVaneInfo;
    }

    public static boolean showRaidDeckInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showRaidDeckInfo;
    }

    public static boolean showWaterPumpInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showWaterPumpInfo;
    }

    public static boolean showWaterTankInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showWaterTankInfo;
    }

    public static boolean showCellarInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showCellarInfo;
    }

    public static boolean showMailboxInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showMailboxInfo;
    }

    public static boolean showSaddleRackInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showSaddleRackInfo;
    }

    public static boolean showHarvesterInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showHarvesterInfo;
    }

    public static boolean showSpotlightInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showSpotlightInfo;
    }

    public static int getBleedingEffectDuration() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().effects.bleeding.bleedingEffectDuration;
    }

    public static int getBleedingEffectInterval() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().effects.bleeding.bleedingEffectInterval;
    }

    public static int getBleedingEffectDamage() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().effects.bleeding.bleedingEffectDamage;
    }

    public static boolean reduceFlashingLights() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().misc.reduceFlashingLights;
    }

    public static void setReduceFlashingLights(boolean reduce) {
        AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().misc.reduceFlashingLights = reduce;
        AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).save();
    }

    public static boolean isFirefliesEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().misc.enableFireflies;
    }

    public static int getHarvestfallStewNutrition() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().food.harvestfallStewNutrition;
    }

    public static double getHarvestfallStewSaturation() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().food.harvestfallStewSaturation;
    }

    public static int getTransformerRange() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().transformer.transformerRange;
    }

    public static boolean isTransformerOverloadEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().transformer.enableTransformerOverload;
    }

    public static int getTransformerMaxLoad() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().transformer.transformerMaxLoad;
    }

    public static int getTransformerOverloadDuration() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().transformer.transformerOverloadDuration;
    }

    public static boolean isTransformerLightningEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().transformer.enableTransformerLightning;
    }

    public static int getTransformerOverchargeDuration() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().transformer.transformerOverchargeDuration;
    }

    public static double getTransformerOverchargeMultiplier() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().transformer.transformerOverchargeMultiplier;
    }

    public static boolean showTransformerInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showTransformerInfo;
    }

    public static boolean isShutterSwingingEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().shutters.enableShutterSwinging;
    }

    public static boolean isShutterBreakingPotsEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().shutters.enableShutterBreakingPots;
    }

    public static int getWarningLightRange() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().warningLight.warningLightRange;
    }

    public static boolean showWarningLightInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showWarningLightInfo;
    }

    public static boolean showBigButtonInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showBigButtonInfo;
    }

    public static boolean showShutterInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showShutterInfo;
    }

    public static boolean showWindowsillLedgeInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showWindowsillLedgeInfo;
    }
}
