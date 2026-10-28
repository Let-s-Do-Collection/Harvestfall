package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satisfy.foundation.client.wood.WoodBoatRenderer;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.CourierModel;
import net.satisfy.harvestfall.core.entity.Courier;
import net.satisfy.harvestfall.core.util.HarvestfallWoodType;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Environment(EnvType.CLIENT)
public class CourierRenderer extends MobRenderer<Courier, CourierModel<Courier>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/courier.png");

    public CourierRenderer(EntityRendererProvider.Context context) {
        super(context, new CourierModel<>(context.bakeLayer(CourierModel.LAYER_LOCATION)), 0.5F);
        ModelPart boat = context.bakeLayer(WoodBoatRenderer.layer(HarvestfallWoodType.MESQUITE_BOAT, true));
        this.addLayer(new ChestLayer(this, List.of(boat.getChild("chest_bottom"), boat.getChild("chest_lid"), boat.getChild("chest_lock"))));
        this.addLayer(new ShieldLayer(this, new CourierModel<>(context.bakeLayer(CourierModel.SHIELD_LAYER_LOCATION))));
    }

    @Override
    protected float getFlipDegrees(@NotNull Courier entity) {
        return 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Courier entity) {
        return TEXTURE;
    }

    private static class ChestLayer extends RenderLayer<Courier, CourierModel<Courier>> {
        private static final ResourceLocation CHEST_TEXTURE = HarvestfallWoodType.MESQUITE_BOAT.texture(true);
        private static final float SCALE = 7.0F / 12.0F;
        private final List<ModelPart> parts;

        ChestLayer(RenderLayerParent<Courier, CourierModel<Courier>> parent, List<ModelPart> parts) {
            super(parent);
            this.parts = parts;
        }

        @Override
        public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Courier courier, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (courier.isInvisible()) {
                return;
            }
            float bounce = courier.isPassenger() ? Mth.sin(ageInTicks * 0.6F) * 0.04F : Mth.sin(limbSwing * 1.3324F) * 0.05F * Math.min(limbSwingAmount, 1.0F);
            poseStack.pushPose();
            this.getParentModel().translateToBody(poseStack);
            poseStack.translate(0.0F, -18.0F / 16.0F, 7.0F / 16.0F);
            poseStack.mulPose(Axis.XP.rotation(bounce));
            poseStack.scale(SCALE, SCALE, SCALE);
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
            poseStack.translate(8.0F / 16.0F, 3.0F / 16.0F, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(CHEST_TEXTURE));
            for (ModelPart part : this.parts) {
                part.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
            }
            poseStack.popPose();
        }
    }

    private static class ShieldLayer extends RenderLayer<Courier, CourierModel<Courier>> {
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
            this.model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.energySwirl(LockedCellarRenderer.SWIRL, scroll % 1.0F, scroll % 1.0F)), packedLight, OverlayTexture.NO_OVERLAY, COLOR);
        }
    }
}
