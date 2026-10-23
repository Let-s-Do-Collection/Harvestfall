package net.satisfy.harvestfall.platform.neoforge;

import net.satisfy.harvestfall.neoforge.config.HarvestfallNeoForgeConfig;

public class PlatformHelperImpl {
    public static boolean showSettlersBowlInfo() {
        return HarvestfallNeoForgeConfig.showSettlersBowlInfo;
    }

    public static double getWindmillSpeedMultiplier() {
        return HarvestfallNeoForgeConfig.windmillSpeedMultiplier;
    }

    public static boolean isWeatherWindEnabled() {
        return HarvestfallNeoForgeConfig.enableWeatherWind;
    }

    public static boolean showWindmillInfo() {
        return HarvestfallNeoForgeConfig.showWindmillInfo;
    }

    public static boolean showWaterPumpInfo() {
        return HarvestfallNeoForgeConfig.showWaterPumpInfo;
    }

    public static boolean showCellarInfo() {
        return HarvestfallNeoForgeConfig.showCellarInfo;
    }

    public static boolean showMailboxInfo() {
        return HarvestfallNeoForgeConfig.showMailboxInfo;
    }

    public static boolean showWaterTankInfo() {
        return HarvestfallNeoForgeConfig.showWaterTankInfo;
    }

    public static boolean isFirefliesEnabled() {
        return HarvestfallNeoForgeConfig.enableFireflies;
    }

    public static boolean isRaiderPatrolsEnabled() {
        return HarvestfallNeoForgeConfig.enableRaiderPatrols;
    }

    public static boolean isRaiderAmbushesEnabled() {
        return HarvestfallNeoForgeConfig.enableRaiderAmbushes;
    }

    public static int getRaiderSpawnInterval() {
        return HarvestfallNeoForgeConfig.raiderSpawnInterval;
    }

    public static float getRaiderCriticalChance() {
        return HarvestfallNeoForgeConfig.raiderCriticalChance / 100.0F;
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

    public static boolean isHayPileAmbushesEnabled() {
        return HarvestfallNeoForgeConfig.enableHayPileAmbushes;
    }
}
