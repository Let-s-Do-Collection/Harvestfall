package net.satisfy.harvestfall.client;

import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.architectury.registry.client.rendering.RenderTypeRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderType;
import net.satisfy.harvestfall.client.model.armor.DustwatchBootsModel;
import net.satisfy.harvestfall.client.model.armor.DustwatchChestplateModel;
import net.satisfy.harvestfall.client.model.armor.DustwatchHelmetModel;
import net.satisfy.harvestfall.client.model.armor.DustwatchLeggingsModel;
import net.satisfy.harvestfall.client.model.block.MailBoxModel;
import net.satisfy.harvestfall.client.renderer.DustwatchBannerRenderer;
import net.satisfy.harvestfall.client.renderer.MailBoxRenderer;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

import static net.satisfy.harvestfall.core.registry.ObjectRegistry.*;


@Environment(EnvType.CLIENT)
public class HarvestfallClient {
    public static void initClient() {
        RenderTypeRegistry.register(RenderType.cutout(), PRAERIE_GRASS.get(), TALL_PRAERIE_GRASS.get(), SUNSCORCHED_WINDOW_PANE.get(), SUNTHORN_BLOSSOM.get(), BLUFF_GRASS.get(), TALL_BLUFF_GRASS.get(), SUNSCORCHED_DOOR.get(), SUNSCORCHED_TRAPDOOR.get(), SUNSCORCHED_SAPLING.get(), HAY_PILE.get());

        BlockEntityRendererRegistry.register(EntityTypeRegistry.MAILBOX.get(), MailBoxRenderer::new);
        BlockEntityRendererRegistry.register(EntityTypeRegistry.DUSTWATCH_BANNER.get(), DustwatchBannerRenderer::new);
    }

    public static void preInitClient() {
        EntityModelLayerRegistry.register(MailBoxModel.LAYER_LOCATION, MailBoxModel::createBodyLayer);
        EntityModelLayerRegistry.register(DustwatchBannerRenderer.LAYER_LOCATION, DustwatchBannerRenderer::createBodyLayer);
        EntityModelLayerRegistry.register(DustwatchHelmetModel.LAYER_LOCATION, DustwatchHelmetModel::createBodyLayer);
        EntityModelLayerRegistry.register(DustwatchChestplateModel.LAYER_LOCATION, DustwatchChestplateModel::createBodyLayer);
        EntityModelLayerRegistry.register(DustwatchLeggingsModel.LAYER_LOCATION, DustwatchLeggingsModel::createBodyLayer);
        EntityModelLayerRegistry.register(DustwatchBootsModel.LAYER_LOCATION, DustwatchBootsModel::createBodyLayer);
    }
}

