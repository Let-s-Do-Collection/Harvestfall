package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.client.model.entity.StrawlurkerModel;
import net.satisfy.harvestfall.core.entity.Strawlurker;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class StrawlurkerRenderer extends MobRenderer<Strawlurker, StrawlurkerModel<Strawlurker>> {
    private static final VariantTextures TEXTURES = new VariantTextures("strawlurker", "green", "crimson", "ochre", "navy", "ash");

    public StrawlurkerRenderer(EntityRendererProvider.Context context) {
        super(context, new StrawlurkerModel<>(context.bakeLayer(StrawlurkerModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeColorLayer<>(this));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Strawlurker entity) {
        return TEXTURES.get(entity);
    }
}
