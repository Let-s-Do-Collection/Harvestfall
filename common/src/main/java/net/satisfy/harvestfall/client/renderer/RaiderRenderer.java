package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.client.model.armor.TruesightGogglesModel;
import net.satisfy.harvestfall.client.model.entity.RaiderModel;
import net.satisfy.harvestfall.core.entity.Raider;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class RaiderRenderer extends MobRenderer<Raider, RaiderModel<Raider>> {
    private static final VariantTextures TEXTURES = new VariantTextures("raider", "green", "crimson", "ochre", "navy", "ash");

    public RaiderRenderer(EntityRendererProvider.Context context) {
        super(context, new RaiderModel<>(context.bakeLayer(RaiderModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeColorLayer<>(this));
        this.addLayer(new RaiderGogglesLayer(this, context.bakeLayer(TruesightGogglesModel.LAYER_LOCATION).getChild("head")));
        this.addLayer(new GlowingItemInHandLayer<>(this, context.getItemInHandRenderer()) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, @NotNull Raider raider, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                if (!raider.isHidden()) {
                    super.render(poseStack, buffer, packedLight, raider, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
    }

    @Override
    protected float getFlipDegrees(@NotNull Raider entity) {
        return 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Raider entity) {
        return TEXTURES.get(entity);
    }
}
