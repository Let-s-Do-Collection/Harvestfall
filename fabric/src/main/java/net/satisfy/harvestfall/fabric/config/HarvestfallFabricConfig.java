package net.satisfy.harvestfall.fabric.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "harvestfall")
@Config.Gui.Background("harvestfall:textures/block/caliche_bricks.png")
public class HarvestfallFabricConfig implements ConfigData {
    @ConfigEntry.Gui.CollapsibleObject
    public WindmillSettings windmill = new WindmillSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public RaidersSettings raiders = new RaidersSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public HarvestersSettings harvesters = new HarvestersSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public StrawlurkersSettings strawlurkers = new StrawlurkersSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public InfoTooltipsSettings infoTooltips = new InfoTooltipsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public MiscSettings misc = new MiscSettings();

    @Override
    public void validatePostLoad() {
        windmill.windmillSpeedMultiplier = Math.max(0.1, Math.min(5.0, windmill.windmillSpeedMultiplier));
        raiders.raiderSpawnInterval = Math.max(200, Math.min(24000, raiders.raiderSpawnInterval));
        raiders.raiderCriticalChance = Math.max(0, Math.min(100, raiders.raiderCriticalChance));
        harvesters.harvesterAggressiveChance = Math.max(0, Math.min(100, harvesters.harvesterAggressiveChance));
    }

    public static class WindmillSettings {
        @ConfigEntry.Gui.Tooltip
        public double windmillSpeedMultiplier = 1.0;

        @ConfigEntry.Gui.Tooltip
        public boolean enableWeatherWind = true;
    }

    public static class RaidersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableRaiderPatrols = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableRaiderAmbushes = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 200, max = 24000)
        public int raiderSpawnInterval = 1200;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int raiderCriticalChance = 20;
    }

    public static class HarvestersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableHarvesters = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableHarvesterRemains = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int harvesterAggressiveChance = 80;
    }

    public static class StrawlurkersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableHayPileAmbushes = true;
    }

    public static class InfoTooltipsSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean showSettlersBowlInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWindmillInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWaterPumpInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWaterTankInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showCellarInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showMailboxInfo = true;
    }

    public static class MiscSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableFireflies = true;
    }
}
