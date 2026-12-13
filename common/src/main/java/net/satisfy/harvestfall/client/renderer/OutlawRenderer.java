package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.client.model.armor.TruesightGogglesModel;
import net.satisfy.harvestfall.client.model.entity.OutlawModel;
import net.satisfy.harvestfall.core.entity.Outlaw;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class OutlawRenderer extends MobRenderer<Outlaw, OutlawModel<Outlaw>> {
    private static final VariantTextures TEXTURES = new VariantTextures("outlaw", "green", "crimson", "ochre", "navy", "ash");

    public OutlawRenderer(EntityRendererProvider.Context context) {
        super(context, new OutlawModel<>(context.bakeLayer(OutlawModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeColorLayer<>(this));
        this.addLayer(new OutlawGogglesLayer(this, context.bakeLayer(TruesightGogglesModel.LAYER_LOCATION).getChild("head")));
        this.addLayer(new GlowingItemInHandLayer<>(this, context.getItemInHandRenderer()) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, @NotNull Outlaw raider, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                if (!raider.isHidden()) {
                    super.render(poseStack, buffer, packedLight, raider, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
    }

    @Override
    protected float getFlipDegrees(@NotNull Outlaw entity) {
        return 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Outlaw entity) {
        return TEXTURES.get(entity);
    }
}
