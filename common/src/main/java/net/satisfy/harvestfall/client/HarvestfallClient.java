package net.satisfy.harvestfall.client;

import net.satisfy.harvestfall.core.network.SpotlightAimPayload;
import net.minecraft.world.InteractionHand;
import dev.architectury.networking.NetworkManager;
import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.registry.item.ItemPropertiesRegistry;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.core.item.HarvestfallCompassItem;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import net.satisfy.foundation.client.wood.WoodBoatRenderer;
import net.satisfy.foundation.client.wood.WoodClient;
import net.satisfy.harvestfall.core.util.HarvestfallWoodType;
import dev.architectury.registry.client.rendering.ColorHandlerRegistry;
import dev.architectury.registry.client.rendering.RenderTypeRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.satisfy.harvestfall.client.model.armor.BatteredBootsModel;
import net.satisfy.harvestfall.client.model.armor.BatteredChestplateModel;
import net.satisfy.harvestfall.client.model.armor.BatteredHelmetModel;
import net.satisfy.harvestfall.client.model.armor.BatteredLeggingsModel;
import net.satisfy.harvestfall.client.model.armor.RaiderMaskModel;
import net.satisfy.harvestfall.client.model.armor.TruesightGogglesModel;
import net.satisfy.harvestfall.client.model.block.MailBoxModel;
import net.satisfy.harvestfall.client.model.block.HarvestBellModel;
import net.satisfy.harvestfall.client.model.block.SlidingBarnDoorModel;
import net.satisfy.harvestfall.client.model.entity.OutlawModel;
import net.satisfy.harvestfall.client.model.entity.HarvesterModel;
import net.satisfy.harvestfall.client.model.entity.CinderraiderModel;
import net.satisfy.harvestfall.client.model.entity.IronwardenModel;
import net.satisfy.harvestfall.client.model.entity.CourierModel;
import net.satisfy.harvestfall.client.model.entity.HarrowerModel;
import net.satisfy.harvestfall.client.model.entity.BigCheeseModel;
import net.satisfy.harvestfall.client.model.entity.RavingPillagerModel;
import net.satisfy.harvestfall.client.model.entity.SpeakerModel;
import net.satisfy.harvestfall.client.model.entity.StrawlurkerModel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.satisfy.harvestfall.client.renderer.CinderraiderRenderer;
import net.satisfy.harvestfall.client.renderer.IronwardenRenderer;
import net.satisfy.harvestfall.client.renderer.CourierRenderer;
import net.satisfy.harvestfall.client.renderer.HarrowerRenderer;
import net.satisfy.harvestfall.client.renderer.BigCheeseRenderer;
import net.satisfy.harvestfall.client.renderer.RavingPillagerRenderer;
import net.satisfy.harvestfall.client.renderer.SpeakerRenderer;
import net.satisfy.harvestfall.client.renderer.TumbleweedRenderer;
import net.satisfy.harvestfall.client.renderer.DustDevilRenderer;
import net.satisfy.harvestfall.client.renderer.DustChargeRenderer;
import net.satisfy.harvestfall.client.renderer.BigButtonRenderer;
import net.satisfy.harvestfall.client.renderer.MountedRedstoneCableRenderer;
import net.satisfy.harvestfall.client.renderer.RappelAnchorRenderer;
import net.satisfy.harvestfall.client.renderer.RappelTriggerRenderer;
import net.satisfy.harvestfall.client.renderer.DroppedRaiderTorchRenderer;
import net.satisfy.harvestfall.client.renderer.TriggerMarkerRenderer;
import net.satisfy.harvestfall.client.renderer.SpotlightRenderer;
import net.satisfy.harvestfall.client.renderer.WarningLightRenderer;
import net.satisfy.harvestfall.client.renderer.ThrownRaiderTorchRenderer;
import net.satisfy.harvestfall.client.renderer.ShockedArrowRenderer;
import net.satisfy.harvestfall.client.renderer.TransformerRenderer;
import net.satisfy.harvestfall.client.renderer.DiscoBallRenderer;
import net.satisfy.harvestfall.client.renderer.ShutterRenderer;
import net.satisfy.harvestfall.client.renderer.SlidingWindowRenderer;
import net.satisfy.harvestfall.client.renderer.WindowsillLedgeRenderer;
import net.satisfy.harvestfall.client.renderer.SlidingBarnDoorRenderer;
import net.satisfy.harvestfall.client.renderer.SlidingGlassDoorRenderer;
import net.satisfy.harvestfall.client.renderer.StrawlurkerRenderer;
import net.satisfy.harvestfall.client.renderer.HarvesterRenderer;
import net.satisfy.harvestfall.client.renderer.OutlawRenderer;
import net.satisfy.foundation.client.armor.ArmorModels;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import net.satisfy.harvestfall.client.gui.overlay.BigButtonInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.ShutterInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WindowsillLedgeInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.CellarInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WardInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.BigCheeseHud;
import net.satisfy.harvestfall.client.gui.overlay.HarvesterInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.MailboxInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WardrobeInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.SaddleRackInfoProvider;
import net.satisfy.harvestfall.client.renderer.LockedCellarRenderer;
import net.satisfy.harvestfall.client.renderer.WardBeaconRenderer;
import net.satisfy.harvestfall.client.gui.overlay.SettlersBowlInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.SpotlightInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.TransformerInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WarningLightInfoProvider;
import net.satisfy.harvestfall.client.renderer.SettlersBowlRenderer;
import net.satisfy.harvestfall.client.renderer.BatteredBannerRenderer;
import net.satisfy.harvestfall.client.renderer.MailBoxRenderer;
import net.satisfy.harvestfall.client.renderer.HarvestBellRenderer;
import net.satisfy.harvestfall.client.renderer.WindmillBearingRenderer;
import net.satisfy.harvestfall.client.renderer.CandlelitLanternRenderer;
import net.satisfy.harvestfall.client.renderer.WindVaneRenderer;
import net.satisfy.harvestfall.client.renderer.RaidDeckRenderer;
import net.satisfy.harvestfall.client.sound.MineMusic;
import net.satisfy.harvestfall.client.gui.overlay.PlaceTitles;
import net.satisfy.harvestfall.client.sound.RaiderTorchFlightSoundInstance;
import net.satisfy.harvestfall.client.sound.WardBeamSoundInstance;
import net.satisfy.harvestfall.client.sound.WindmillSoundInstance;
import net.satisfy.harvestfall.client.sound.RaidDeckMusic;
import net.satisfy.harvestfall.client.gui.overlay.WindmillInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WindVaneInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.RaidDeckInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WaterPumpInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WaterTankInfoProvider;
import net.satisfy.harvestfall.client.renderer.WaterPumpRenderer;
import net.satisfy.harvestfall.client.renderer.WaterTankRenderer;
import net.satisfy.harvestfall.client.renderer.WaterTroughRenderer;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.client.weather.DustStormClient;
import net.satisfy.harvestfall.client.sound.BigCheeseMusic;
import net.satisfy.harvestfall.core.registry.TabRegistry;
import net.satisfy.harvestfall.client.gui.FlashingLightsScreen;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.satisfy.foundation.ambient.FireflyAmbience;
import net.satisfy.foundation.client.render.WardrobeRenderer;
import net.satisfy.foundation.client.creative.CreativeSideTabs;
import net.satisfy.foundation.client.creative.CreativeTabTooltips;
import net.satisfy.foundation.rarity.FoundationRarity;

import net.satisfy.harvestfall.core.block.TransformerBlock;
import net.satisfy.harvestfall.core.block.WindmillSailBlock;
import static net.satisfy.harvestfall.core.registry.ObjectRegistry.*;


@Environment(EnvType.CLIENT)
public class HarvestfallClient {
    public static void initClient() {
        InteractionEvent.CLIENT_RIGHT_CLICK_AIR.register((player, hand) -> {
            if (hand == InteractionHand.MAIN_HAND) {
                NetworkManager.sendToServer(SpotlightAimPayload.INSTANCE);
            }
        });
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> {
            StatusClientState.clear();
            StaggeredClientState.clear();
            ShockedClientState.clear();
            WindmillSoundInstance.clear();
            WardBeamSoundInstance.clear();
            RaiderTorchFlightSoundInstance.clear();
        });
        ItemPropertiesRegistry.register(HARVESTFALL_COMPASS.get(), ResourceLocation.withDefaultNamespace("angle"), new CompassItemPropertyFunction((level, stack, entity) -> HarvestfallCompassItem.getTarget(stack)));

        RenderTypeRegistry.register(RenderType.translucent(), RUSTY_ARCHED_WINDOW.get());
        RenderTypeRegistry.register(RenderType.cutout(), HAY_PILE_CARPET.get(), BUFFALO_GRASS.get(), TALL_BUFFALO_GRASS.get(), MESQUITE_WINDOW_PANE.get(), DROPPED_RAIDER_TORCH.get(), SUNTHORN_BLOSSOM.get(), STRAWFLOWER.get(), DUSTBLOOM.get(), POTTED_SUNTHORN_BLOSSOM.get(), POTTED_STRAWFLOWER.get(), POTTED_DUSTBLOOM.get(), POTTED_MESQUITE_SAPLING.get(), GRAMA_GRASS.get(), TALL_GRAMA_GRASS.get(), PARCHED_BULRUSH.get(), TALL_PARCHED_BULRUSH.get(), MESQUITE_DOOR.get(), RUST_BANDED_DOOR.get(), LOCKED_RUST_BANDED_DOOR.get(), RUSTY_METAL_DOOR.get(), MESQUITE_TRAPDOOR.get(), MESQUITE_SAPLING.get(), HAY_PILE.get(), HAY_PILE_BLOCK.get(), RUSTY_METAL_FENCE.get(), SETTLERS_BOWL.get(), PAPER_STACK.get(), PIPE.get(), PIPE_CLAMP.get(), PIPE_SUPPORT.get(), MESQUITE_SUPPORT.get(), RUSTY_LADDER.get(), WATER_PUMP.get(), MESQUITE_TABLE.get(), MESQUITE_CHAIR.get(), MESQUITE_WARDROBE.get(), WINDMILL_SAIL.get(), TRANSFORMER.get(), WIND_VANE.get(), STEAM_GRATE.get(), REDSTONE_CABLE.get(), REDSTONE_CABLE.get(), RAPPEL_ANCHOR.get(), RAPPEL_ROPE.get(), WARD_BEACON.get(), CANDELABRA.get(), CANDLELIT_LANTERN.get(), WATER_TROUGH.get(), SADDLE_RACK.get(), SETTLERS_BED.get(), WINDOWSILL_LEDGE.get());


        BlockEntityRendererRegistry.register(EntityTypeRegistry.MAILBOX.get(), MailBoxRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.BATTERED_BANNER.get(), BatteredBannerRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SETTLERS_BOWL.get(), SettlersBowlRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WARDROBE.get(), WardrobeRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.HARVEST_BELL.get(), HarvestBellRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WINDMILL_BEARING.get(), WindmillBearingRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WIND_VANE.get(), WindVaneRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.CANDLELIT_LANTERN.get(), CandlelitLanternRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.RAID_DECK.get(), RaidDeckRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WARD_BEACON.get(), WardBeaconRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WATER_PUMP.get(), WaterPumpRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WATER_TANK.get(), WaterTankRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WATER_TROUGH.get(), WaterTroughRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.LOCKED_RUST_BANDED_DOOR.get(), LockedCellarRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SPOTLIGHT.get(), SpotlightRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.RAPPEL_ANCHOR.get(), RappelAnchorRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.RAPPEL_TRIGGER.get(), RappelTriggerRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.DROPPED_RAIDER_TORCH.get(), DroppedRaiderTorchRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.CAVE_IN_TRIGGER.get(), TriggerMarkerRenderer.of("cave_in_trigger"));
        BlockEntityRendererRegistry.register(EntityTypeRegistry.AMBUSH_TRIGGER.get(), TriggerMarkerRenderer.of("ambush_trigger"));
        BlockEntityRendererRegistry.register(EntityTypeRegistry.IRONWARDEN_SPAWN.get(), TriggerMarkerRenderer.of("ironwarden_spawn"));
        BlockEntityRendererRegistry.register(EntityTypeRegistry.BIG_BUTTON.get(), BigButtonRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.MOUNTED_REDSTONE_CABLE.get(), MountedRedstoneCableRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WARNING_LIGHT.get(), WarningLightRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.TRANSFORMER.get(), TransformerRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.DISCO_BALL.get(), DiscoBallRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SLIDING_GLASS_DOOR.get(), SlidingGlassDoorRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SLIDING_BARN_DOOR.get(), SlidingBarnDoorRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SHUTTER.get(), ShutterRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SLIDING_WINDOW.get(), SlidingWindowRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WINDOWSILL_LEDGE.get(), WindowsillLedgeRenderer::new);
        WoodClient.registerSignMaterials(HarvestfallWoodType.MESQUITE);
        WoodClient.registerSignRenderers(EntityTypeRegistry.MOD_SIGN.get(), EntityTypeRegistry.MOD_HANGING_SIGN.get());

        BlockInfoOverlay.init();
        BlockInfoOverlay.registerProvider(new SettlersBowlInfoProvider());
        BlockInfoOverlay.registerProvider(new WindmillInfoProvider());
        BlockInfoOverlay.registerProvider(new WindVaneInfoProvider());
        BlockInfoOverlay.registerProvider(new RaidDeckInfoProvider());
        BlockInfoOverlay.registerProvider(new WardInfoProvider());
        BlockInfoOverlay.registerProvider(new WaterPumpInfoProvider());
        BlockInfoOverlay.registerProvider(new WaterTankInfoProvider());
        BlockInfoOverlay.registerProvider(new CellarInfoProvider());
        BlockInfoOverlay.registerProvider(new MailboxInfoProvider());
        BlockInfoOverlay.registerProvider(new WardrobeInfoProvider());
        BlockInfoOverlay.registerProvider(new SaddleRackInfoProvider());
        BlockInfoOverlay.registerProvider(new SpotlightInfoProvider());
        BlockInfoOverlay.registerProvider(new TransformerInfoProvider());
        BlockInfoOverlay.registerProvider(new WarningLightInfoProvider());
        BlockInfoOverlay.registerProvider(new BigButtonInfoProvider());
        BlockInfoOverlay.registerProvider(new ShutterInfoProvider());
        BlockInfoOverlay.registerProvider(new WindowsillLedgeInfoProvider());
        BlockInfoOverlay.registerEntityProvider(new HarvesterInfoProvider());

        CreativeSideTabs.register(TabRegistry.HARVESTFALL_TAB.getKey(),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.world"), CALICHE_BRICKS.get(), TabRegistry::acceptWorld),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.homestead"), MAILBOX.get(), TabRegistry::acceptHomestead),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.spoils"), RAIDER_MASK.get(), output -> {
                    ClientPacketListener connection = Minecraft.getInstance().getConnection();
                    TabRegistry.acceptSpoils(connection != null ? connection.registryAccess() : null, output);
                }),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.spawn_eggs"), OUTLAW_SPAWN_EGG.get(), TabRegistry::acceptSpawnEggs));
        CreativeTabTooltips.register(TabRegistry.HARVESTFALL_TAB.getKey(), FoundationRarity.solid("harvestfall:dust", 0xD08A50));

        FireflyAmbience.init(PlatformHelper::isFirefliesEnabled);
        DustStormClient.init();
        BigCheeseMusic.init();
        RaidDeckMusic.init();
        MineMusic.init();
        PlaceTitles.init();
        BigCheeseHud.init();
        FlashingLightsScreen.register();

        registerArmorModels();
    }

    public static void registerArmorModels() {
        ArmorModels.register(BatteredHelmetModel.LAYER_LOCATION, BatteredHelmetModel::new, BATTERED_HELMET.get());
        ArmorModels.register(BatteredChestplateModel.LAYER_LOCATION, BatteredChestplateModel::new, BATTERED_CHESTPLATE.get());
        ArmorModels.register(BatteredLeggingsModel.LAYER_LOCATION, BatteredLeggingsModel::new, BATTERED_LEGGINGS.get());
        ArmorModels.register(BatteredBootsModel.LAYER_LOCATION, BatteredBootsModel::new, BATTERED_BOOTS.get());
        ArmorModels.register(RaiderMaskModel.LAYER_LOCATION, RaiderMaskModel::new, RAIDER_MASK.get());
        ArmorModels.register(TruesightGogglesModel.LAYER_LOCATION, TruesightGogglesModel::new, TRUESIGHT_GOGGLES.get());
    }

    public static void preInitClient() {
        ColorHandlerRegistry.registerBlockColors((state, level, pos, tintIndex) -> HarvestfallLeavesColor.tint(pos), MESQUITE_LEAVES);
        ColorHandlerRegistry.registerBlockColors((state, level, pos, tintIndex) -> state.getValue(WindmillSailBlock.COLOR).tint(), WINDMILL_SAIL);
        ColorHandlerRegistry.registerBlockColors((state, level, pos, tintIndex) -> state.getValue(TransformerBlock.COLOR).tint(), TRANSFORMER);
        ColorHandlerRegistry.registerBlockColors((state, level, pos, tintIndex) -> HarvestfallGrassColor.plantTint(level, pos), GRAMA_GRASS, TALL_GRAMA_GRASS, BUFFALO_GRASS, TALL_BUFFALO_GRASS, SUNTHORN_BLOSSOM, POTTED_SUNTHORN_BLOSSOM);
        WoodClient.registerBoatLayers(HarvestfallWoodType.MESQUITE_BOAT);
        EntityRendererRegistry.register(EntityTypeRegistry.MESQUITE_BOAT, context -> new WoodBoatRenderer(context, false));
        EntityRendererRegistry.register(EntityTypeRegistry.MESQUITE_CHEST_BOAT, context -> new WoodBoatRenderer(context, true));
        EntityModelLayerRegistry.register(OutlawModel.LAYER_LOCATION, OutlawModel::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.OUTLAW, OutlawRenderer::new);
        EntityModelLayerRegistry.register(HarvesterModel.LAYER_LOCATION, HarvesterModel::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.HARVESTER, HarvesterRenderer::new);
        EntityModelLayerRegistry.register(StrawlurkerModel.LAYER_LOCATION, StrawlurkerModel::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.STRAWLURKER, StrawlurkerRenderer::new);
        EntityModelLayerRegistry.register(CinderraiderModel.LAYER_LOCATION, CinderraiderModel::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.CINDERRAIDER, CinderraiderRenderer::new);
        EntityModelLayerRegistry.register(IronwardenModel.LAYER_LOCATION, IronwardenModel::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.IRONWARDEN, IronwardenRenderer::new);
        EntityModelLayerRegistry.register(CourierModel.LAYER_LOCATION, CourierModel::createBodyLayer);
        EntityModelLayerRegistry.register(CourierModel.SHIELD_LAYER_LOCATION, () -> CourierModel.createBodyLayer(CourierModel.SHIELD_GROW));
        EntityRendererRegistry.register(EntityTypeRegistry.COURIER, CourierRenderer::new);
        EntityModelLayerRegistry.register(HarrowerModel.LAYER_LOCATION, HarrowerModel::createBodyLayer);
        EntityModelLayerRegistry.register(BigCheeseModel.LAYER_LOCATION, BigCheeseModel::createBodyLayer);
        EntityModelLayerRegistry.register(BigCheeseModel.SHIELD_LOCATION, BigCheeseModel::createShieldLayer);
        EntityModelLayerRegistry.register(RavingPillagerModel.LAYER_LOCATION, RavingPillagerModel::createBodyLayer);
        EntityModelLayerRegistry.register(SpeakerModel.LAYER_LOCATION, SpeakerModel::createBodyLayer);
        EntityModelLayerRegistry.register(DiscoBallRenderer.LAYER_LOCATION, DiscoBallRenderer::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.HARROWER, HarrowerRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.BIG_CHEESE, BigCheeseRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.RAVING_PILLAGER, RavingPillagerRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.SPEAKER, SpeakerRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.CINDER_BOLT, context -> new ThrownItemRenderer<>(context, 1.0F, true));
        EntityRendererRegistry.register(EntityTypeRegistry.THROWN_RAIDER_TORCH, ThrownRaiderTorchRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.SHOCKED_ARROW, ShockedArrowRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.SIGNAL_FLARE, NoopRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.TUMBLEWEED, TumbleweedRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.DUST_DEVIL, DustDevilRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.DUST_CHARGE, DustChargeRenderer::new);
        EntityModelLayerRegistry.register(MailBoxModel.LAYER_LOCATION, MailBoxModel::createBodyLayer);
        EntityModelLayerRegistry.register(SlidingBarnDoorModel.LAYER_LOCATION, SlidingBarnDoorModel::createBodyLayer);
        EntityModelLayerRegistry.register(HarvestBellModel.LAYER_LOCATION, HarvestBellModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredBannerRenderer.LAYER_LOCATION, BatteredBannerRenderer::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredHelmetModel.LAYER_LOCATION, BatteredHelmetModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredChestplateModel.LAYER_LOCATION, BatteredChestplateModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredLeggingsModel.LAYER_LOCATION, BatteredLeggingsModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredBootsModel.LAYER_LOCATION, BatteredBootsModel::createBodyLayer);
        EntityModelLayerRegistry.register(RaiderMaskModel.LAYER_LOCATION, RaiderMaskModel::createBodyLayer);
        EntityModelLayerRegistry.register(TruesightGogglesModel.LAYER_LOCATION, TruesightGogglesModel::createBodyLayer);
    }
}

