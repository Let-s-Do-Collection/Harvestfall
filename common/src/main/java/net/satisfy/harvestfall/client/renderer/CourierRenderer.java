package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.CourierModel;
import net.satisfy.harvestfall.core.entity.Courier;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class CourierRenderer extends MobRenderer<Courier, CourierModel<Courier>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/courier.png");

    public CourierRenderer(EntityRendererProvider.Context context) {
        super(context, new CourierModel<>(context.bakeLayer(CourierModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ShieldLayer(this, new CourierModel<>(context.bakeLayer(CourierModel.SHIELD_LAYER_LOCATION))));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Courier entity) {
        return TEXTURE;
    }

    private static class ShieldLayer extends RenderLayer<Courier, CourierModel<Courier>> {
        private static final ResourceLocation SWIRL = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_armor.png");
        private static final int COLOR = 0xFFD9A441;
        private final CourierModel<Courier> model;

        ShieldLayer(RenderLayerParent<Courier, CourierModel<Courier>> parent, CourierModel<Courier> model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Courier courier, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!courier.isShielded() || courier.isInvisible()) {
                return;
            }
            float scroll = ageInTicks * 0.01F;
            this.model.prepareMobModel(courier, limbSwing, limbSwingAmount, partialTick);
            this.getParentModel().copyPropertiesTo(this.model);
            this.model.setupAnim(courier, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.energySwirl(SWIRL, scroll % 1.0F, scroll % 1.0F)), packedLight, OverlayTexture.NO_OVERLAY, COLOR);
        }
    }
}
