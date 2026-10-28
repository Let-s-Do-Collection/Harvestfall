package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.client.model.entity.CinderraiderModel;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class CinderraiderRenderer extends MobRenderer<Cinderraider, CinderraiderModel<Cinderraider>> {
    private static final VariantTextures TEXTURES = new VariantTextures("cinderraider", "charcoal", "rust", "slate");
    private static final VariantTextures HEALER_TEXTURES = new VariantTextures("cinderraider", "mender_white", "mender_green");

    public CinderraiderRenderer(EntityRendererProvider.Context context) {
        super(context, new CinderraiderModel<>(context.bakeLayer(CinderraiderModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeColorLayer<>(this));
        this.addLayer(new GlowingItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected float getFlipDegrees(@NotNull Cinderraider entity) {
        return 0.0F;
    }

    @Override
    protected int getBlockLightLevel(@NotNull Cinderraider entity, @NotNull BlockPos pos) {
        return entity.isCasting() ? 15 : super.getBlockLightLevel(entity, pos);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Cinderraider entity) {
        return entity.isHealer() ? HEALER_TEXTURES.get(entity) : TEXTURES.get(entity);
    }
}
