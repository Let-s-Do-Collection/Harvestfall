package net.satisfy.harvestfall.client;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.Minecraft;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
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
import net.satisfy.harvestfall.client.model.block.MailBoxModel;
import net.satisfy.harvestfall.client.model.entity.RaiderModel;
import net.satisfy.harvestfall.client.model.entity.HarvesterModel;
import net.satisfy.harvestfall.client.model.entity.CinderraiderModel;
import net.satisfy.harvestfall.client.model.entity.HarrowerModel;
import net.satisfy.harvestfall.client.model.entity.StrawlurkerModel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.satisfy.harvestfall.client.renderer.CinderraiderRenderer;
import net.satisfy.harvestfall.client.renderer.HarrowerRenderer;
import net.satisfy.harvestfall.client.renderer.StrawlurkerRenderer;
import net.satisfy.harvestfall.client.renderer.HarvesterRenderer;
import net.satisfy.harvestfall.client.renderer.RaiderRenderer;
import net.satisfy.foundation.client.armor.ArmorModels;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import net.satisfy.harvestfall.client.gui.overlay.CellarInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.HarvesterInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.MailboxInfoProvider;
import net.satisfy.harvestfall.client.renderer.LockedCellarRenderer;
import net.satisfy.harvestfall.client.gui.overlay.SettlersBowlInfoProvider;
import net.satisfy.harvestfall.client.renderer.SettlersBowlRenderer;
import net.satisfy.harvestfall.client.renderer.BatteredBannerRenderer;
import net.satisfy.harvestfall.client.renderer.MailBoxRenderer;
import net.satisfy.harvestfall.client.renderer.HugeBellRenderer;
import net.satisfy.harvestfall.client.renderer.WindmillBearingRenderer;
import net.satisfy.harvestfall.client.gui.overlay.WindmillInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WaterPumpInfoProvider;
import net.satisfy.harvestfall.client.gui.overlay.WaterTankInfoProvider;
import net.satisfy.harvestfall.client.renderer.WaterPumpRenderer;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.client.weather.DustStormClient;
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
        RenderTypeRegistry.register(RenderType.cutout(), BUFFALO_GRASS.get(), TALL_BUFFALO_GRASS.get(), MESQUITE_WINDOW_PANE.get(), DROPPED_TORCH.get(), SUNTHORN_BLOSSOM.get(), STRAWFLOWER.get(), DUSTBLOOM.get(), GRAMA_GRASS.get(), TALL_GRAMA_GRASS.get(), MESQUITE_DOOR.get(), CELLAR_DOOR.get(), LOCKED_CELLAR_DOOR.get(), MESQUITE_TRAPDOOR.get(), MESQUITE_SAPLING.get(), HAY_PILE.get(), RUSTY_METAL_GRATE.get(), SETTLERS_BOWL.get(), PAPER_STACK.get(), PIPE.get(), PIPE_CLAMP.get(), PIPE_SUPPORT.get(), WATER_PUMP.get(), MESQUITE_TABLE.get(), MESQUITE_CHAIR.get(), MESQUITE_WARDROBE.get(), WINDMILL_SAIL.get());

        ColorHandlerRegistry.registerBlockColors((state, level, pos, tintIndex) -> HarvestfallGrassColor.plantTint(level, pos), GRAMA_GRASS.get(), TALL_GRAMA_GRASS.get(), BUFFALO_GRASS.get(), TALL_BUFFALO_GRASS.get(), SUNTHORN_BLOSSOM.get());

        BlockEntityRendererRegistry.register(EntityTypeRegistry.MAILBOX.get(), MailBoxRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.BATTERED_BANNER.get(), BatteredBannerRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.SETTLERS_BOWL.get(), SettlersBowlRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WARDROBE.get(), WardrobeRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.HUGE_BELL.get(), HugeBellRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WINDMILL_BEARING.get(), WindmillBearingRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.WATER_PUMP.get(), WaterPumpRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.LOCKED_CELLAR_DOOR.get(), LockedCellarRenderer::new);

        BlockInfoOverlay.init();
        BlockInfoOverlay.registerProvider(new SettlersBowlInfoProvider());
        BlockInfoOverlay.registerProvider(new WindmillInfoProvider());
        BlockInfoOverlay.registerProvider(new WaterPumpInfoProvider());
        BlockInfoOverlay.registerProvider(new WaterTankInfoProvider());
        BlockInfoOverlay.registerProvider(new CellarInfoProvider());
        BlockInfoOverlay.registerProvider(new MailboxInfoProvider());
        BlockInfoOverlay.registerEntityProvider(new HarvesterInfoProvider());

        CreativeSideTabs.register(TabRegistry.HARVESTFALL_TAB.getKey(),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.world"), CALICHE_BRICKS.get(), TabRegistry::acceptWorld),
                CreativeSideTabs.SideTab.of(Component.translatable("creativetab.harvestfall.side.homestead"), MAILBOX.get(), output -> {
                    TabRegistry.acceptHomestead(output);
                    ClientPacketListener connection = Minecraft.getInstance().getConnection();
                    if (connection != null) {
                        TabRegistry.acceptRunestones(connection.registryAccess(), output);
                    }
                    TabRegistry.acceptSpawnEggs(output);
                }));
        CreativeTabTooltips.register(TabRegistry.HARVESTFALL_TAB.getKey(), FoundationRarity.solid("harvestfall:dust", 0xD08A50));

        FireflyAmbience.init(PlatformHelper::isFirefliesEnabled);
        DustStormClient.init();

        registerArmorModels();
    }

    public static void registerArmorModels() {
        ArmorModels.register(BatteredHelmetModel.LAYER_LOCATION, BatteredHelmetModel::new, BATTERED_HELMET.get());
        ArmorModels.register(BatteredChestplateModel.LAYER_LOCATION, BatteredChestplateModel::new, BATTERED_CHESTPLATE.get());
        ArmorModels.register(BatteredLeggingsModel.LAYER_LOCATION, BatteredLeggingsModel::new, BATTERED_LEGGINGS.get());
        ArmorModels.register(BatteredBootsModel.LAYER_LOCATION, BatteredBootsModel::new, BATTERED_BOOTS.get());
        ArmorModels.register(RaiderMaskModel.LAYER_LOCATION, RaiderMaskModel::new, RAIDER_MASK.get());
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
        EntityModelLayerRegistry.register(HarrowerModel.LAYER_LOCATION, HarrowerModel::createBodyLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.HARROWER, HarrowerRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.CINDER_BOLT, context -> new ThrownItemRenderer<>(context, 1.0F, true));
        EntityRendererRegistry.register(EntityTypeRegistry.THROWN_TORCH, ThrownItemRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.SIGNAL_FLARE, NoopRenderer::new);
        EntityModelLayerRegistry.register(MailBoxModel.LAYER_LOCATION, MailBoxModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredBannerRenderer.LAYER_LOCATION, BatteredBannerRenderer::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredHelmetModel.LAYER_LOCATION, BatteredHelmetModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredChestplateModel.LAYER_LOCATION, BatteredChestplateModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredLeggingsModel.LAYER_LOCATION, BatteredLeggingsModel::createBodyLayer);
        EntityModelLayerRegistry.register(BatteredBootsModel.LAYER_LOCATION, BatteredBootsModel::createBodyLayer);
        EntityModelLayerRegistry.register(RaiderMaskModel.LAYER_LOCATION, RaiderMaskModel::createBodyLayer);
    }
}

