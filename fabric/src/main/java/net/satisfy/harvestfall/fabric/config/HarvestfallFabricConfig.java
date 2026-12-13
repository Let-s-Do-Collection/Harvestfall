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
    public MobsSettings mobs = new MobsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public DustStormsSettings dustStorms = new DustStormsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public TransformerSettings transformer = new TransformerSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public WarningLightSettings warningLight = new WarningLightSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public ShuttersSettings shutters = new ShuttersSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public WardBeaconSettings wardBeacon = new WardBeaconSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public MobStatsSettings mobStats = new MobStatsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public PlaceNamesSettings placeNames = new PlaceNamesSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public InfoTooltipsSettings infoTooltips = new InfoTooltipsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public EffectsSettings effects = new EffectsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public MiscSettings misc = new MiscSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public FoodSettings food = new FoodSettings();

    @Override
    public void validatePostLoad() {
        windmill.windmillSpeedMultiplier = Math.max(0.1, Math.min(5.0, windmill.windmillSpeedMultiplier));
        transformer.transformerOverchargeMultiplier = Math.max(1.0, Math.min(4.0, transformer.transformerOverchargeMultiplier));
        effects.staggered.staggeredEffectDurationMultiplier = Math.max(0.0, Math.min(5.0, effects.staggered.staggeredEffectDurationMultiplier));
        effects.shocked.shockedEffectDurationMultiplier = Math.max(0.0, Math.min(5.0, effects.shocked.shockedEffectDurationMultiplier));
        effects.concussed.concussedEffectDurationMultiplier = Math.max(0.0, Math.min(5.0, effects.concussed.concussedEffectDurationMultiplier));
        placeNames.placeNameSizeMultiplier = Math.max(0.5, Math.min(4.0, placeNames.placeNameSizeMultiplier));
        food.harvestfallStewSaturation = Math.max(0.0, Math.min(2.0, food.harvestfallStewSaturation));
    }

    public static class WindmillSettings {
        @ConfigEntry.Gui.Tooltip
        public double windmillSpeedMultiplier = 1.0;

        @ConfigEntry.Gui.Tooltip
        public boolean enableWeatherWind = true;
    }

    public static class MobsSettings {
        @ConfigEntry.Gui.CollapsibleObject
        public RaidersSettings raiders = new RaidersSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public CinderraidersSettings cinderraiders = new CinderraidersSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public IronwardensSettings ironwardens = new IronwardensSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public HarrowersSettings harrowers = new HarrowersSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public BigCheeseSettings bigCheese = new BigCheeseSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public HarvestersSettings harvesters = new HarvestersSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public StrawlurkersSettings strawlurkers = new StrawlurkersSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public DustDevilsSettings dustDevils = new DustDevilsSettings();
    }

    public static class RaidersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableRaiderPatrols = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableRaiderAmbushes = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableRaiderProwlers = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 200, max = 24000)
        public int raiderSpawnInterval = 1200;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 64)
        public int raiderMaxNearby = 8;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int outlawCriticalChance = 20;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 8, max = 128)
        public int raiderReinforcementRange = 32;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 64)
        public int raiderReinforcementMaxNearby = 4;
    }

    public static class CinderraidersSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int cinderraiderChance = 40;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int cinderraiderHealerChance = 30;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int cinderraiderBoltDamage = 5;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int cinderraiderRingDamage = 4;
    }

    public static class IronwardensSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int ironwardenPatrolChance = 5;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int ironwardenBlockChance = 50;
    }

    public static class HarrowersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableHarrowerSpawns = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableHarrowerAlarm = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 200, max = 24000)
        public int harrowerAlarmCooldown = 1800;
    }

    public static class BigCheeseSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 20, max = 400)
        public int bigCheeseWarningTime = 80;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int bigCheeseSteamDamage = 12;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 20, max = 1200)
        public int bigCheeseSprayInterval = 120;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int bigCheeseSprayDamage = 4;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 64)
        public int bigCheeseMinRavingPillagers = 6;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 64)
        public int bigCheeseMaxRavingPillagers = 24;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int bigCheeseAfterhourHealth = 500;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int bigCheeseShockDamage = 10;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 10, max = 200)
        public int bigCheeseShockDuration = 60;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int bigCheeseSpeakerDamage = 3;
    }

    public static class HarvestersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableHarvesters = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableHarvesterRemains = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int harvesterAggressiveChance = 80;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int harvesterCriticalDamage = 8;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int harvesterKickDamage = 4;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 200, max = 24000)
        public int harvesterCompanionDuration = 1800;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 20, max = 6000)
        public int harvesterArrowChargeCost = 320;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 10, max = 200)
        public int shockedArrowDuration = 60;
    }

    public static class StrawlurkersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableHayPileAmbushes = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int strawlurkerCriticalChance = 25;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int strawlurkerCriticalDamage = 9;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int strawlurkerSlamDamage = 6;
    }

    public static class DustDevilsSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableDustDevils = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int dustDevilSpawnChance = 25;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 16)
        public int dustDevilMaxNearby = 1;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 16)
        public int dustDevilNightMaxNearby = 3;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int dustDevilStormSpawnChance = 60;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 16)
        public int dustDevilStormMaxNearby = 6;
    }

    public static class DustStormsSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableDustStorms = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableDustStormCropDamage = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int dustStormCropDamageChance = 10;
    }

    public static class TransformerSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 32)
        public int transformerRange = 8;

        @ConfigEntry.Gui.Tooltip
        public boolean enableTransformerOverload = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 256)
        public int transformerMaxLoad = 24;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 20, max = 6000)
        public int transformerOverloadDuration = 200;

        @ConfigEntry.Gui.Tooltip
        public boolean enableTransformerLightning = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 20, max = 24000)
        public int transformerOverchargeDuration = 1200;

        @ConfigEntry.Gui.Tooltip
        public double transformerOverchargeMultiplier = 2.0;
    }

    public static class WarningLightSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 32)
        public int warningLightRange = 8;
    }

    public static class ShuttersSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableShutterSwinging = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableShutterBreakingPots = true;
    }

    public static class WardBeaconSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableSiloExplosion = true;
    }

    public static class MobStatsSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int outlawHealth = 24;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int outlawAttackDamage = 1;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
        public int outlawArmor = 2;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int cinderraiderHealth = 20;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int cinderraiderAttackDamage = 3;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int ironwardenHealth = 56;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int ironwardenAttackDamage = 2;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
        public int ironwardenArmor = 12;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int harrowerHealth = 24;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int harvesterHealth = 60;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int harvesterAttackDamage = 10;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
        public int harvesterArmor = 6;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int strawlurkerHealth = 22;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int strawlurkerAttackDamage = 4;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
        public int strawlurkerArmor = 2;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int bigCheeseHealth = 300;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
        public int bigCheeseArmor = 8;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int speakerHealth = 12;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int courierHealth = 20;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int ravingPillagerHealth = 24;

        @ConfigEntry.Gui.Tooltip
        public boolean enableRavingPillagerDamage = false;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 1024)
        public int dustDevilHealth = 30;
    }

    public static class PlaceNamesSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enablePlaceNames = true;

        @ConfigEntry.Gui.Tooltip
        public double placeNameSizeMultiplier = 1.0;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = -500, max = 500)
        public int placeNameOffsetX = 0;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = -300, max = 300)
        public int placeNameOffsetY = 0;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 20, max = 400)
        public int placeNameDuration = 80;
    }

    public static class InfoTooltipsSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean showSettlersBowlInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWindmillInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWindVaneInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showRaidDeckInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWaterPumpInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWaterTankInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showCellarInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showMailboxInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWardrobeInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showSaddleRackInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showHarvesterInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showSpotlightInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showTransformerInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWarningLightInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showBigButtonInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showShutterInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWindowsillLedgeInfo = true;
    }

    public static class EffectsSettings {
        @ConfigEntry.Gui.CollapsibleObject
        public BleedingEffectSettings bleeding = new BleedingEffectSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public StaggeredEffectSettings staggered = new StaggeredEffectSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public ShockedEffectSettings shocked = new ShockedEffectSettings();

        @ConfigEntry.Gui.CollapsibleObject
        public ConcussedEffectSettings concussed = new ConcussedEffectSettings();

        public static class BleedingEffectSettings {
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.BoundedDiscrete(min = 20, max = 1200)
            public int bleedingEffectDuration = 180;

            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.BoundedDiscrete(min = 10, max = 200)
            public int bleedingEffectInterval = 30;

            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.BoundedDiscrete(min = 1, max = 10)
            public int bleedingEffectDamage = 1;
        }

        public static class StaggeredEffectSettings {
            @ConfigEntry.Gui.Tooltip
            public double staggeredEffectDurationMultiplier = 1.0;
        }

        public static class ShockedEffectSettings {
            @ConfigEntry.Gui.Tooltip
            public double shockedEffectDurationMultiplier = 1.0;
        }

        public static class ConcussedEffectSettings {
            @ConfigEntry.Gui.Tooltip
            public double concussedEffectDurationMultiplier = 1.0;
        }
    }

    public static class MiscSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableFireflies = true;
        @ConfigEntry.Gui.Tooltip
        public boolean reduceFlashingLights = false;
        @ConfigEntry.Gui.Tooltip
        public boolean enableBumpSwinging = true;
    }

    public static class FoodSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 20)
        public int harvestfallStewNutrition = 14;

        @ConfigEntry.Gui.Tooltip
        public double harvestfallStewSaturation = 1.0;
    }
}
