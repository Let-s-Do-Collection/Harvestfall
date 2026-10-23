package net.satisfy.harvestfall.platform.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import net.satisfy.harvestfall.fabric.config.HarvestfallFabricConfig;

public class PlatformHelperImpl {
    public static boolean showSettlersBowlInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showSettlersBowlInfo;
    }

    public static double getWindmillSpeedMultiplier() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().windmill.windmillSpeedMultiplier;
    }

    public static boolean isWeatherWindEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().windmill.enableWeatherWind;
    }

    public static boolean showWindmillInfo() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().infoTooltips.showWindmillInfo;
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

    public static boolean isFirefliesEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().misc.enableFireflies;
    }

    public static boolean isRaiderPatrolsEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().raiders.enableRaiderPatrols;
    }

    public static boolean isRaiderAmbushesEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().raiders.enableRaiderAmbushes;
    }

    public static int getRaiderSpawnInterval() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().raiders.raiderSpawnInterval;
    }

    public static float getRaiderCriticalChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().raiders.raiderCriticalChance / 100.0F;
    }

    public static boolean isHarvestersEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().harvesters.enableHarvesters;
    }

    public static boolean isHarvesterRemainsEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().harvesters.enableHarvesterRemains;
    }

    public static float getHarvesterAggressiveChance() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().harvesters.harvesterAggressiveChance / 100.0F;
    }

    public static boolean isHayPileAmbushesEnabled() {
        return AutoConfig.getConfigHolder(HarvestfallFabricConfig.class).getConfig().strawlurkers.enableHayPileAmbushes;
    }
}
