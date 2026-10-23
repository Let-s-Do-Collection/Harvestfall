package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.HarvesterModel;
import net.satisfy.harvestfall.core.entity.Harvester;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class HarvesterRenderer extends MobRenderer<Harvester, HarvesterModel<Harvester>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/harvester.png");

    public HarvesterRenderer(EntityRendererProvider.Context context) {
        super(context, new HarvesterModel<>(context.bakeLayer(HarvesterModel.LAYER_LOCATION)), 1.0F);
    }

    @Override
    protected float getFlipDegrees(@NotNull Harvester entity) {
        return 0.0F;
    }

    @Override
    protected boolean shouldShowName(@NotNull Harvester entity) {
        return !entity.isRemains() && super.shouldShowName(entity);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Harvester entity) {
        return TEXTURE;
    }
}
