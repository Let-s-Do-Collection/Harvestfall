package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.level.entity.EntityAttributeRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.satisfy.harvestfall.core.block.entity.MountedRedstoneCableBlockEntity;
import net.satisfy.harvestfall.core.block.entity.BigButtonBlockEntity;
import net.satisfy.harvestfall.core.block.entity.RappelAnchorBlockEntity;
import net.satisfy.harvestfall.core.block.entity.AmbushTriggerBlockEntity;
import net.satisfy.harvestfall.core.block.entity.CaveInTriggerBlockEntity;
import net.satisfy.harvestfall.core.block.entity.DroppedRaiderTorchBlockEntity;
import net.satisfy.harvestfall.core.block.entity.IronwardenSpawnBlockEntity;
import net.satisfy.harvestfall.core.block.entity.RappelTriggerBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SteamGrateBlockEntity;
import net.satisfy.harvestfall.core.block.entity.LockedRustBandedDoorBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.block.entity.CandlelitLanternBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WarningLightBlockEntity;
import net.satisfy.harvestfall.core.block.entity.TransformerBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WardBeaconBlockEntity;
import net.satisfy.harvestfall.core.block.entity.DiscoBallBlockEntity;
import net.satisfy.harvestfall.core.block.entity.ShutterBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SlidingWindowBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SaddleRackBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WindowsillLedgeBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SlidingBarnDoorBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SlidingGlassDoorBlockEntity;
import net.satisfy.foundation.block.CabinetBlockEntity;
import net.satisfy.foundation.block.WardrobeBlockEntity;
import net.satisfy.foundation.wood.WoodBoat;
import net.satisfy.foundation.wood.WoodChestBoat;
import net.satisfy.foundation.wood.WoodHangingSignBlockEntity;
import net.satisfy.foundation.wood.WoodSignBlockEntity;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.SettlersBowlBlockEntity;
import net.satisfy.harvestfall.core.block.entity.CompletionistBannerEntity;
import net.satisfy.harvestfall.core.block.entity.MailBoxBlockEntity;
import net.satisfy.harvestfall.core.block.entity.HarvestBellBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WindmillBearingBlockEntity;
import net.satisfy.harvestfall.core.block.entity.RaidDeckBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WindVaneBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WeatheredSmokehouseBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WaterPumpBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WaterTankBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WaterTroughBlockEntity;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.entity.RavingPillager;
import net.satisfy.harvestfall.core.entity.Speaker;
import net.satisfy.harvestfall.core.entity.Harvester;
import net.satisfy.harvestfall.core.entity.Outlaw;
import net.satisfy.harvestfall.core.entity.CinderBolt;
import net.satisfy.harvestfall.core.entity.SignalFlare;
import net.satisfy.harvestfall.core.entity.ShockedArrow;
import net.satisfy.harvestfall.core.entity.ThrownRaiderTorch;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.entity.Ironwarden;
import net.satisfy.harvestfall.core.entity.Courier;
import net.satisfy.harvestfall.core.entity.Strawlurker;
import net.satisfy.harvestfall.core.entity.Tumbleweed;
import net.satisfy.harvestfall.core.entity.DustDevil;
import net.satisfy.harvestfall.core.entity.DustCharge;

import java.util.function.Supplier;

public class EntityTypeRegistry {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.BLOCK_ENTITY_TYPE);
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<MailBoxBlockEntity>> MAILBOX = registerBlockEntity("mailbox", () -> BlockEntityType.Builder.of(MailBoxBlockEntity::new, ObjectRegistry.MAILBOX.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<CompletionistBannerEntity>> BATTERED_BANNER = registerBlockEntity("battered_banner", () -> BlockEntityType.Builder.of(CompletionistBannerEntity::new, ObjectRegistry.BATTERED_BANNER.get(), ObjectRegistry.BATTERED_WALL_BANNER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<SettlersBowlBlockEntity>> SETTLERS_BOWL = registerBlockEntity("settlers_bowl", () -> BlockEntityType.Builder.of(SettlersBowlBlockEntity::new, ObjectRegistry.SETTLERS_BOWL.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<CabinetBlockEntity>> CABINET = registerBlockEntity("cabinet", () -> BlockEntityType.Builder.of((pos, state) -> new CabinetBlockEntity(EntityTypeRegistry.CABINET.get(), pos, state), ObjectRegistry.MESQUITE_CABINET.get(), ObjectRegistry.MESQUITE_BAR.get(), ObjectRegistry.MESQUITE_DRESSER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WardrobeBlockEntity>> WARDROBE = registerBlockEntity("wardrobe", () -> BlockEntityType.Builder.of((pos, state) -> new WardrobeBlockEntity(EntityTypeRegistry.WARDROBE.get(), pos, state), ObjectRegistry.MESQUITE_WARDROBE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<HarvestBellBlockEntity>> HARVEST_BELL = registerBlockEntity("harvest_bell", () -> BlockEntityType.Builder.of(HarvestBellBlockEntity::new, ObjectRegistry.HARVEST_BELL.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WindmillBearingBlockEntity>> WINDMILL_BEARING = registerBlockEntity("windmill_bearing", () -> BlockEntityType.Builder.of(WindmillBearingBlockEntity::new, ObjectRegistry.WINDMILL_BEARING.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<RaidDeckBlockEntity>> RAID_DECK = registerBlockEntity("raid_deck", () -> BlockEntityType.Builder.of(RaidDeckBlockEntity::new, ObjectRegistry.RAID_DECK.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WindVaneBlockEntity>> WIND_VANE = registerBlockEntity("wind_vane", () -> BlockEntityType.Builder.of(WindVaneBlockEntity::new, ObjectRegistry.WIND_VANE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WeatheredSmokehouseBlockEntity>> WEATHERED_SMOKEHOUSE = registerBlockEntity("weathered_smokehouse", () -> BlockEntityType.Builder.of(WeatheredSmokehouseBlockEntity::new, ObjectRegistry.WEATHERED_SMOKEHOUSE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WaterPumpBlockEntity>> WATER_PUMP = registerBlockEntity("water_pump", () -> BlockEntityType.Builder.of(WaterPumpBlockEntity::new, ObjectRegistry.WATER_PUMP.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<LockedRustBandedDoorBlockEntity>> LOCKED_RUST_BANDED_DOOR = registerBlockEntity("locked_rust_banded_door", () -> BlockEntityType.Builder.of(LockedRustBandedDoorBlockEntity::new, ObjectRegistry.LOCKED_RUST_BANDED_DOOR.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WaterTankBlockEntity>> WATER_TANK = registerBlockEntity("water_tank", () -> BlockEntityType.Builder.of(WaterTankBlockEntity::new, ObjectRegistry.WATER_TANK.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WaterTroughBlockEntity>> WATER_TROUGH = registerBlockEntity("water_trough", () -> BlockEntityType.Builder.of(WaterTroughBlockEntity::new, ObjectRegistry.WATER_TROUGH.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<SpotlightBlockEntity>> SPOTLIGHT = registerBlockEntity("spotlight", () -> BlockEntityType.Builder.of(SpotlightBlockEntity::new, ObjectRegistry.SPOTLIGHT.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WarningLightBlockEntity>> WARNING_LIGHT = registerBlockEntity("warning_light", () -> BlockEntityType.Builder.of(WarningLightBlockEntity::new, ObjectRegistry.WARNING_LIGHT.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WardBeaconBlockEntity>> WARD_BEACON = registerBlockEntity("ward_beacon", () -> BlockEntityType.Builder.of(WardBeaconBlockEntity::new, ObjectRegistry.WARD_BEACON.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<CandlelitLanternBlockEntity>> CANDLELIT_LANTERN = registerBlockEntity("candlelit_lantern", () -> BlockEntityType.Builder.of(CandlelitLanternBlockEntity::new, ObjectRegistry.CANDLELIT_LANTERN.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<TransformerBlockEntity>> TRANSFORMER = registerBlockEntity("transformer", () -> BlockEntityType.Builder.of(TransformerBlockEntity::new, ObjectRegistry.TRANSFORMER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<DiscoBallBlockEntity>> DISCO_BALL = registerBlockEntity("disco_ball", () -> BlockEntityType.Builder.of(DiscoBallBlockEntity::new, ObjectRegistry.DISCO_BALL.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<SlidingGlassDoorBlockEntity>> SLIDING_GLASS_DOOR = registerBlockEntity("sliding_glass_door", () -> BlockEntityType.Builder.of(SlidingGlassDoorBlockEntity::new, ObjectRegistry.SLIDING_GLASS_DOOR.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<SaddleRackBlockEntity>> SADDLE_RACK = registerBlockEntity("saddle_rack", () -> BlockEntityType.Builder.of(SaddleRackBlockEntity::new, ObjectRegistry.SADDLE_RACK.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WindowsillLedgeBlockEntity>> WINDOWSILL_LEDGE = registerBlockEntity("windowsill_ledge", () -> BlockEntityType.Builder.of(WindowsillLedgeBlockEntity::new, ObjectRegistry.WINDOWSILL_LEDGE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<SlidingWindowBlockEntity>> SLIDING_WINDOW = registerBlockEntity("sliding_window", () -> BlockEntityType.Builder.of(SlidingWindowBlockEntity::new, ObjectRegistry.MESQUITE_WINDOW_PANE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<ShutterBlockEntity>> SHUTTER = registerBlockEntity("shutter", () -> BlockEntityType.Builder.of(ShutterBlockEntity::new, ObjectRegistry.MESQUITE_SHUTTER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<SlidingBarnDoorBlockEntity>> SLIDING_BARN_DOOR = registerBlockEntity("sliding_barn_door", () -> BlockEntityType.Builder.of(SlidingBarnDoorBlockEntity::new, ObjectRegistry.SLIDING_BARN_DOOR.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WoodSignBlockEntity>> MOD_SIGN = registerBlockEntity("mod_sign", () -> BlockEntityType.Builder.of((pos, state) -> new WoodSignBlockEntity(EntityTypeRegistry.MOD_SIGN.get(), pos, state), ObjectRegistry.MESQUITE_SIGN.get(), ObjectRegistry.MESQUITE_WALL_SIGN.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<WoodHangingSignBlockEntity>> MOD_HANGING_SIGN = registerBlockEntity("mod_hanging_sign", () -> BlockEntityType.Builder.of((pos, state) -> new WoodHangingSignBlockEntity(EntityTypeRegistry.MOD_HANGING_SIGN.get(), pos, state), ObjectRegistry.MESQUITE_HANGING_SIGN.get(), ObjectRegistry.MESQUITE_WALL_HANGING_SIGN.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<MountedRedstoneCableBlockEntity>> MOUNTED_REDSTONE_CABLE = registerBlockEntity("mounted_redstone_cable", () -> BlockEntityType.Builder.of(MountedRedstoneCableBlockEntity::new, ObjectRegistry.MOUNTED_REDSTONE_CABLE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<RappelAnchorBlockEntity>> RAPPEL_ANCHOR = registerBlockEntity("rappel_anchor", () -> BlockEntityType.Builder.of(RappelAnchorBlockEntity::new, ObjectRegistry.RAPPEL_ANCHOR.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<RappelTriggerBlockEntity>> RAPPEL_TRIGGER = registerBlockEntity("rappel_trigger", () -> BlockEntityType.Builder.of(RappelTriggerBlockEntity::new, ObjectRegistry.RAPPEL_TRIGGER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<CaveInTriggerBlockEntity>> CAVE_IN_TRIGGER = registerBlockEntity("cave_in_trigger", () -> BlockEntityType.Builder.of(CaveInTriggerBlockEntity::new, ObjectRegistry.CAVE_IN_TRIGGER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<DroppedRaiderTorchBlockEntity>> DROPPED_RAIDER_TORCH = registerBlockEntity("dropped_raider_torch", () -> BlockEntityType.Builder.of(DroppedRaiderTorchBlockEntity::new, ObjectRegistry.DROPPED_RAIDER_TORCH.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<AmbushTriggerBlockEntity>> AMBUSH_TRIGGER = registerBlockEntity("ambush_trigger", () -> BlockEntityType.Builder.of(AmbushTriggerBlockEntity::new, ObjectRegistry.AMBUSH_TRIGGER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<IronwardenSpawnBlockEntity>> IRONWARDEN_SPAWN = registerBlockEntity("ironwarden_spawn", () -> BlockEntityType.Builder.of(IronwardenSpawnBlockEntity::new, ObjectRegistry.IRONWARDEN_SPAWN.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<SteamGrateBlockEntity>> STEAM_GRATE = registerBlockEntity("steam_grate", () -> BlockEntityType.Builder.of(SteamGrateBlockEntity::new, ObjectRegistry.STEAM_GRATE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<BigButtonBlockEntity>> BIG_BUTTON = registerBlockEntity("big_red_button", () -> BlockEntityType.Builder.of(BigButtonBlockEntity::new, ObjectRegistry.BIG_RED_BUTTON.get(), ObjectRegistry.BIG_BLUE_BUTTON.get()).build(null));

    public static final RegistrySupplier<EntityType<Outlaw>> OUTLAW = registerEntity("outlaw", () -> EntityType.Builder.of(Outlaw::new, MobCategory.MONSTER).sized(0.6F, 2.1F).eyeHeight(1.8F).clientTrackingRange(10).build(Harvestfall.identifier("outlaw").toString()));
    public static final RegistrySupplier<EntityType<Harvester>> HARVESTER = registerEntity("harvester", () -> EntityType.Builder.of(Harvester::new, MobCategory.MONSTER).sized(1.4F, 2.7F).eyeHeight(2.2F).clientTrackingRange(10).build(Harvestfall.identifier("harvester").toString()));
    public static final RegistrySupplier<EntityType<Strawlurker>> STRAWLURKER = registerEntity("strawlurker", () -> EntityType.Builder.of(Strawlurker::new, MobCategory.MONSTER).sized(0.7F, 2.1F).eyeHeight(1.75F).clientTrackingRange(8).build(Harvestfall.identifier("strawlurker").toString()));

    public static final RegistrySupplier<EntityType<Cinderraider>> CINDERRAIDER = registerEntity("cinderraider", () -> EntityType.Builder.of(Cinderraider::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.65F).fireImmune().clientTrackingRange(10).build(Harvestfall.identifier("cinderraider").toString()));
    public static final RegistrySupplier<EntityType<Ironwarden>> IRONWARDEN = registerEntity("ironwarden", () -> EntityType.Builder.of(Ironwarden::new, MobCategory.MONSTER).sized(0.7F, 2.2F).eyeHeight(1.85F).clientTrackingRange(10).build(Harvestfall.identifier("ironwarden").toString()));
    public static final RegistrySupplier<EntityType<Courier>> COURIER = registerEntity("courier", () -> EntityType.Builder.of(Courier::new, MobCategory.CREATURE).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10).build(Harvestfall.identifier("courier").toString()));
    public static final RegistrySupplier<EntityType<CinderBolt>> CINDER_BOLT = registerEntity("cinder_bolt", () -> EntityType.Builder.<CinderBolt>of(CinderBolt::new, MobCategory.MISC).sized(0.4F, 0.4F).fireImmune().clientTrackingRange(6).updateInterval(1).build(Harvestfall.identifier("cinder_bolt").toString()));
    public static final RegistrySupplier<EntityType<ShockedArrow>> SHOCKED_ARROW = registerEntity("shocked_arrow", () -> EntityType.Builder.<ShockedArrow>of(ShockedArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20).build(Harvestfall.identifier("shocked_arrow").toString()));
    public static final RegistrySupplier<EntityType<ThrownRaiderTorch>> THROWN_RAIDER_TORCH = registerEntity("thrown_raider_torch", () -> EntityType.Builder.<ThrownRaiderTorch>of(ThrownRaiderTorch::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build(Harvestfall.identifier("thrown_raider_torch").toString()));
    public static final RegistrySupplier<EntityType<SignalFlare>> SIGNAL_FLARE = registerEntity("signal_flare", () -> EntityType.Builder.<SignalFlare>of(SignalFlare::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(16).updateInterval(2).build(Harvestfall.identifier("signal_flare").toString()));
    public static final RegistrySupplier<EntityType<Harrower>> HARROWER = registerEntity("harrower", () -> EntityType.Builder.of(Harrower::new, MobCategory.CREATURE).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10).build(Harvestfall.identifier("harrower").toString()));
    public static final RegistrySupplier<EntityType<BigCheese>> BIG_CHEESE = registerEntity("big_cheese", () -> EntityType.Builder.of(BigCheese::new, MobCategory.MONSTER).sized(0.8F, 3.0F).eyeHeight(2.1F).fireImmune().clientTrackingRange(10).build(Harvestfall.identifier("big_cheese").toString()));
    public static final RegistrySupplier<EntityType<RavingPillager>> RAVING_PILLAGER = registerEntity("raving_pillager", () -> EntityType.Builder.of(RavingPillager::new, MobCategory.CREATURE).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10).build(Harvestfall.identifier("raving_pillager").toString()));
    public static final RegistrySupplier<EntityType<Speaker>> SPEAKER = registerEntity("speaker", () -> EntityType.Builder.of(Speaker::new, MobCategory.MISC).sized(1.0F, 2.0F).eyeHeight(1.5F).clientTrackingRange(10).build(Harvestfall.identifier("speaker").toString()));
    public static final RegistrySupplier<EntityType<DustDevil>> DUST_DEVIL = registerEntity("dust_devil", () -> EntityType.Builder.of(DustDevil::new, MobCategory.MONSTER).sized(0.6F, 1.77F).eyeHeight(1.3452F).clientTrackingRange(10).build(Harvestfall.identifier("dust_devil").toString()));
    public static final RegistrySupplier<EntityType<DustCharge>> DUST_CHARGE = registerEntity("dust_charge", () -> EntityType.Builder.<DustCharge>of(DustCharge::new, MobCategory.MISC).sized(0.3125F, 0.3125F).eyeHeight(0.0F).clientTrackingRange(4).updateInterval(10).build(Harvestfall.identifier("dust_charge").toString()));
    public static final RegistrySupplier<EntityType<Tumbleweed>> TUMBLEWEED = registerEntity("tumbleweed", () -> EntityType.Builder.<Tumbleweed>of(Tumbleweed::new, MobCategory.MISC).sized(0.8F, 0.8F).clientTrackingRange(8).updateInterval(2).build(Harvestfall.identifier("tumbleweed").toString()));
    public static final RegistrySupplier<EntityType<WoodBoat>> MESQUITE_BOAT = registerEntity("mesquite_boat", () -> EntityType.Builder.<WoodBoat>of(WoodBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(Harvestfall.identifier("mesquite_boat").toString()));
    public static final RegistrySupplier<EntityType<WoodBoat>> MESQUITE_CHEST_BOAT = registerEntity("mesquite_chest_boat", () -> EntityType.Builder.<WoodBoat>of(WoodChestBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(Harvestfall.identifier("mesquite_chest_boat").toString()));

    public static <T extends EntityType<?>> RegistrySupplier<T> registerEntity(final String path, final Supplier<T> type) {
        return ENTITY_TYPES.register(Harvestfall.identifier(path), type);
    }

    private static <T extends BlockEntityType<?>> RegistrySupplier<T> registerBlockEntity(final String path, final Supplier<T> type) {
        return BLOCK_ENTITY_TYPES.register(Harvestfall.identifier(path), type);
    }

    static void registerAttributes() {
        EntityAttributeRegistry.register(OUTLAW, Outlaw::createAttributes);
        EntityAttributeRegistry.register(HARVESTER, Harvester::createAttributes);
        EntityAttributeRegistry.register(STRAWLURKER, Strawlurker::createAttributes);
        EntityAttributeRegistry.register(CINDERRAIDER, Cinderraider::createAttributes);
        EntityAttributeRegistry.register(IRONWARDEN, Ironwarden::createAttributes);
        EntityAttributeRegistry.register(COURIER, Courier::createAttributes);
        EntityAttributeRegistry.register(HARROWER, Harrower::createAttributes);
        EntityAttributeRegistry.register(BIG_CHEESE, BigCheese::createAttributes);
        EntityAttributeRegistry.register(RAVING_PILLAGER, RavingPillager::createAttributes);
        EntityAttributeRegistry.register(SPEAKER, Speaker::createAttributes);
        EntityAttributeRegistry.register(DUST_DEVIL, DustDevil::createAttributes);
    }

    public static void init() {
        ENTITY_TYPES.register();
        BLOCK_ENTITY_TYPES.register();
        registerAttributes();
    }
}
