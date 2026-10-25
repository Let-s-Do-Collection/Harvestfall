package net.satisfy.harvestfall.client;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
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
import net.satisfy.harvestfall.client.model.block.SlidingBarnDoorModel;
import net.satisfy.harvestfall.client.model.entity.RaiderModel;
import net.satisfy.harvestfall.client.model.entity.HarvesterModel;
import net.satisfy.harvestfall.client.model.entity.CinderraiderModel;
import net.satisfy.harvestfall.client.model.entity.IronwardenModel;
import net.satisfy.harvestfall.client.model.entity.CourierModel;
import net.satisfy.harvestfall.client.model.entity.HarrowerModel;
import net.satisfy.harvestfall.client.model.entity.BigCheeseModel;
import net.satisfy.harvestfall.client.model.entity.RaverModel;
import net.satisfy.harvestfall.client.model.entity.SpeakerModel;
import net.satisfy.harvestfall.client.model.entity.StrawlurkerModel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.satisfy.harvestfall.client.renderer.CinderraiderRenderer;
import net.satisfy.harvestfall.client.renderer.IronwardenRenderer;
import net.satisfy.harvestfall.client.renderer.CourierRenderer;
import net.satisfy.harvestfall.client.renderer.HarrowerRenderer;
import net.satisfy.harvestfall.client.renderer.BigCheeseRenderer;
import net.satisfy.harvestfall.client.renderer.RaverRenderer;
import net.satisfy.harvestfall.client.renderer.SpeakerRenderer;
import net.satisfy.harvestfall.client.renderer.TumbleweedRenderer;
import net.satisfy.harvestfall.client.renderer.DustDevilRenderer;
import net.satisfy.harvestfall.client.renderer.DustChargeRenderer;
import net.satisfy.harvestfall.client.renderer.SpotlightRenderer;
import net.satisfy.harvestfall.client.renderer.WarningLightRenderer;
import net.satisfy.harvestfall.client.renderer.ThrownTorchRenderer;
import net.satisfy.harvestfall.client.renderer.TransformerRenderer;
import net.satisfy.harvestfall.client.renderer.DiscoBallRenderer;
import net.satisfy.harvestfall.client.renderer.SlidingBarnDoorRenderer;
import net.satisfy.harvestfall.client.renderer.SlidingGlassDoorRenderer;
import net.satisfy.harvestfall.client.renderer.StrawlurkerRenderer;
import net.satisfy.harvestfall.client.renderer.HarvesterRenderer;
import net.satisfy.harvestfall.client.renderer.RaiderRenderer;
import net.satisfy.foundation.client.armor.ArmorModels;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import net.satisfy.harvestfall.client.gui.overlay.CellarInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.BigCheeseHud;
import net.satisfy.harvestfall.client.gui.overlay.HarvesterInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.MailboxInfoProvider;
import net.satisfy.harvestfall.client.renderer.LockedCellarRenderer;
import net.satisfy.harvestfall.client.gui.overlay.SettlersBowlInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.SpotlightInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.TransformerInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WarningLightInfoProvider;
import net.satisfy.harvestfall.client.renderer.SettlersBowlRenderer;
import net.satisfy.harvestfall.client.renderer.BatteredBannerRenderer;
import net.satisfy.harvestfall.client.renderer.MailBoxRenderer;
import net.satisfy.harvestfall.client.renderer.HarvestBellRenderer;
import net.satisfy.harvestfall.client.renderer.WindmillBearingRenderer;
import net.satisfy.harvestfall.client.gui.overlay.WindmillInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WaterPumpInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WaterTankInfoProvider;
import net.satisfy.harvestfall.client.renderer.WaterPumpRenderer;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.client.weather.DustStormClient;
import net.satisfy.harvestfall.client.sound.BigCheeseMusic;
import net.satisfy.harvestfall.core.registry.TabRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.satisfy.foundation.ambient.FireflyAmbience;
import net.satisfy.foundation.client.render.WardrobeRenderer;
import net.satisfy.foundation.client.creative.CreativeSideTabs;
import net.satisfy.foundation.client.creative.CreativeTabTooltips;
import net.satisfy.foundation.rarity.FoundationRarity;

import static net.satisfy.harvestfall.core.registry.ObjectRegistry.*;


@Environment(EnvType.CLIENT)
public class HarvestfallClient {
    public static void initClient() {
        ItemPropertiesRegistry.register(HARVESTFALL_COMPASS.get(), ResourceLocation.withDefaultNamespace("angle"), new CompassItemPropertyFunction((level, stack, entity) -> HarvestfallCompassItem.getTarget(stack)));

        RenderTypeRegistry.register(RenderType.cutout(), HAY_PILE_CARPET.get(), BUFFALO_GRASS.get(), TALL_BUFFALO_GRASS.get(), MESQUITE_WINDOW_PANE.get(), DROPPED_RAIDER_TORCH.get(), SUNTHORN_BLOSSOM.get(), STRAWFLOWER.get(), DUSTBLOOM.get(), GRAMA_GRASS.get(), TALL_GRAMA_GRASS.get(), MESQUITE_DOOR.get(), CELLAR_DOOR.get(), LOCKED_CELLAR_DOOR.get(), MESQUITE_TRAPDOOR.get(), MESQUITE_SAPLING.get(), HAY_PILE.get(), HAY_PILE_BLOCK.get(), RUSTY_METAL_FENCE.get(), SETTLERS_BOWL.get(), PAPER_STACK.get(), PIPE.get(), PIPE_CLAMP.get(), PIPE_SUPPORT.get(), WATER_PUMP.get(), MESQUITE_TABLE.get(), MESQUITE_CHAIR.get(), MESQUITE_WARDROBE.get(), WINDMILL_SAIL.get(), STEAM_GRATE.get(), REDSTONE_CABLE.get());

        ColorHandlerRegistry.registerBlockColors((state, level, pos, tintIndex) -> HarvestfallGrassColor.plantTint(level, pos), GRAMA_GRASS.get(), TALL_GRAMA_GRASS.get(), BUFFALO_GRASS.get(), TALL_BUFFALO_GRASS.get(), SUNTHORN_BLOSSOM.get());

        BlockEntityRendererRegistry.register(EntityTypeRegistry.MAILBOX.get(), MailBoxRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.BATTERED_BANNER.get(), BatteredBannerRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SETTLERS_BOWL.get(), SettlersBowlRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WARDROBE.get(), WardrobeRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.HARVEST_BELL.get(), HarvestBellRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WINDMILL_BEARING.get(), WindmillBearingRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WATER_PUMP.get(), WaterPumpRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.LOCKED_CELLAR_DOOR.get(), LockedCellarRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SPOTLIGHT.get(), SpotlightRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WARNING_LIGHT.get(), WarningLightRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.TRANSFORMER.get(), TransformerRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.DISCO_BALL.get(), DiscoBallRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SLIDING_GLASS_DOOR.get(), SlidingGlassDoorRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SLIDING_BARN_DOOR.get(), SlidingBarnDoorRenderer::new);
        WoodClient.registerSignMaterials(HarvestfallWoodType.MESQUITE);
        WoodClient.registerSignRenderers(EntityTypeRegistry.MOD_SIGN.get(), EntityTypeRegistry.MOD_HANGING_SIGN.get());

        BlockInfoOverlay.init();
        BlockInfoOverlay.registerProvider(new SettlersBowlInfoProvider());
        BlockInfoOverlay.registerProvider(new WindmillInfoProvider());
        BlockInfoOverlay.registerProvider(new WaterPumpInfoProvider());
        BlockInfoOverlay.registerProvider(new WaterTankInfoProvider());
        BlockInfoOverlay.registerProvider(new CellarInfoProvider());
        BlockInfoOverlay.registerProvider(new MailboxInfoProvider());
        BlockInfoOverlay.registerProvider(new SpotlightInfoProvider());
        BlockInfoOverlay.registerProvider(new TransformerInfoProvider());
        BlockInfoOverlay.registerProvider(new WarningLightInfoProvider());
        BlockInfoOverlay.registerEntityProvider(new HarvesterInfoProvider());

        CreativeSideTabs.register(TabRegistry.HARVESTFALL_TAB.getKey(),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.world"), CALICHE_BRICKS.get(), TabRegistry::acceptWorld),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.homestead"), MAILBOX.get(), TabRegistry::acceptHomestead),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.spoils"), RAIDER_MASK.get(), output -> {
                    TabRegistry.acceptSpoils(output);
                    ClientPacketListener connection = Minecraft.getInstance().getConnection();
                    if (connection != null) {
                        TabRegistry.acceptRunestones(connection.registryAccess(), output);
                    }
                    TabRegistry.acceptSpawnEggs(output);
                }));
        CreativeTabTooltips.register(TabRegistry.HARVESTFALL_TAB.getKey(), FoundationRarity.solid("harvestfall:dust", 0xD08A50));

        FireflyAmbience.init(PlatformHelper::isFirefliesEnabled);
        DustStormClient.init();
        BigCheeseMusic.init();
        BigCheeseHud.init();

        registerArmorModels();
    }

    public static void registerArmorModels() {
        ArmorModels.register(BatteredHelmetModel.LAYER_LOCATION, BatteredHelmetModel::new, BATTERED_HELMET.get());
        ArmorModels.register(BatteredChestplateModel.LAYER_LOCATION, BatteredChestplateModel::new, BATTERED_CHESTPLATE.get());
        ArmorModels.register(BatteredLeggingsModel.LAYER_LOCATION, BatteredLeggingsModel::new, BATTERED_LEGGINGS.get());
        ArmorModels.register(BatteredBootsModel.LAYER_LOCATION, BatteredBootsModel::new, BATTERED_BOOTS.get());
        ArmorModels.register(RaiderMaskModel.LAYER_LOCATION, RaiderMaskModel::new, RAIDER_MASK.get());
        ArmorModels.register(TruesightGogglesModel.LAYER_LOCATION, TruesightGogglesModel::new, TRUESIGHT_GOGGLES.get());
        WoodClient.registerBoatLayers(HarvestfallWoodType.MESQUITE_BOAT);
        EntityRendererRegistry.register(EntityTypeRegistry.MESQUITE_BOAT, context -> new WoodBoatRenderer(context, false));
        EntityRendererRegistry.register(EntityTypeRegistry.MESQUITE_CHEST_BOAT, context -> new WoodBoatRenderer(context, true));
    }

    public static void preInitClient() {
        EntityModelLayerRegistry.register(RaiderModel.LAYER_LOCATION, RaiderModel::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.RAIDER, RaiderRenderer::new);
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
        EntityModelLayerRegistry.register(RaverModel.LAYER_LOCATION, RaverModel::createBodyLayer);
        EntityModelLayerRegistry.register(SpeakerModel.LAYER_LOCATION, SpeakerModel::createBodyLayer);
        EntityModelLayerRegistry.register(SpotlightRenderer.LAYER_LOCATION, SpotlightRenderer::createBodyLayer);
        EntityModelLayerRegistry.register(DiscoBallRenderer.LAYER_LOCATION, DiscoBallRenderer::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.HARROWER, HarrowerRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.BIG_CHEESE, BigCheeseRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.RAVER, RaverRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.SPEAKER, SpeakerRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.CINDER_BOLT, context -> new ThrownItemRenderer<>(context, 1.0F, true));
        EntityRendererRegistry.register(EntityTypeRegistry.THROWN_TORCH, ThrownTorchRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.SIGNAL_FLARE, NoopRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.TUMBLEWEED, TumbleweedRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.DUST_DEVIL, DustDevilRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.DUST_CHARGE, DustChargeRenderer::new);
        EntityModelLayerRegistry.register(MailBoxModel.LAYER_LOCATION, MailBoxModel::createBodyLayer);
        EntityModelLayerRegistry.register(SlidingBarnDoorModel.LAYER_LOCATION, SlidingBarnDoorModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredBannerRenderer.LAYER_LOCATION, BatteredBannerRenderer::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredHelmetModel.LAYER_LOCATION, BatteredHelmetModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredChestplateModel.LAYER_LOCATION, BatteredChestplateModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredLeggingsModel.LAYER_LOCATION, BatteredLeggingsModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredBootsModel.LAYER_LOCATION, BatteredBootsModel::createBodyLayer);
        EntityModelLayerRegistry.register(RaiderMaskModel.LAYER_LOCATION, RaiderMaskModel::createBodyLayer);
        EntityModelLayerRegistry.register(TruesightGogglesModel.LAYER_LOCATION, TruesightGogglesModel::createBodyLayer);
    }
}

