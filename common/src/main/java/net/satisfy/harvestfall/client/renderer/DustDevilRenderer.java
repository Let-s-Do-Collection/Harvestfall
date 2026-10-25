package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.satisfy.harvestfall.client.model.entity.DustDevilModel;
import net.minecraft.client.model.geom.ModelLayers;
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
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.DustDevil;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class DustDevilRenderer extends MobRenderer<DustDevil, DustDevilModel<DustDevil>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/dust_devil/dust_devil.png");
    private static final ResourceLocation WIND = Harvestfall.identifier("textures/entity/dust_devil/dust_devil_wind.png");
    private static final RenderType EYES = RenderType.breezeEyes(Harvestfall.identifier("textures/entity/dust_devil/dust_devil_eyes.png"));

    public DustDevilRenderer(EntityRendererProvider.Context context) {
        super(context, new DustDevilModel<>(context.bakeLayer(ModelLayers.BREEZE)), 0.5F);
        this.addLayer(new WindLayer(context, this));
        this.addLayer(new EyesLayer(this));
    }

    @Override
    public void render(@NotNull DustDevil entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        enable(this.getModel(), this.getModel().head(), this.getModel().rods());
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    protected void setupRotations(DustDevil entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        float time = entity.tickCount + partialTick;
        float wobble = 3.0F + (entity.isAngry() ? 3.0F : 0.0F);
        float leanX = entity.getLeanX(partialTick) + Mth.cos(time * 0.09F) * wobble;
        float leanZ = entity.getLeanZ(partialTick) + Mth.sin(time * 0.09F) * wobble;
        float angle = Mth.sqrt(leanX * leanX + leanZ * leanZ);
        if (angle > 0.01F) {
            poseStack.mulPose(new Quaternionf().rotationAxis(angle * Mth.DEG_TO_RAD, leanZ / angle, 0.0F, -leanX / angle));
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
    }

    @Override
    protected void scale(DustDevil entity, PoseStack poseStack, float partialTick) {
        float time = entity.tickCount + partialTick;
        float breath = Mth.sin(time * 0.12F);
        float height = 1.0F + 0.06F * breath;
        float width = 1.0F - 0.03F * breath;
        float puff = Math.max(0.0F, entity.hurtTime - partialTick) / 10.0F;
        puff *= puff;
        width *= 1.0F + 0.25F * puff;
        height *= 1.0F - 0.1F * puff;
        float growth = entity.getGrowth(partialTick);
        height *= growth;
        width *= 0.4F + 0.6F * growth;
        if (entity.deathTime > 0) {
            float collapse = Mth.clamp((entity.deathTime + partialTick - 1.0F) / 19.0F, 0.0F, 1.0F);
            height *= 1.0F - 0.85F * collapse;
            width *= 1.0F + 0.9F * collapse;
        }
        poseStack.scale(width, Math.max(0.01F, height), width);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull DustDevil entity) {
        return TEXTURE;
    }

    private static DustDevilModel<DustDevil> enable(DustDevilModel<DustDevil> model, ModelPart... parts) {
        model.head().visible = false;
        model.eyes().visible = false;
        model.rods().visible = false;
        model.wind().visible = false;
        for (ModelPart part : parts) {
            part.visible = true;
        }
        return model;
    }

    private static class WindLayer extends RenderLayer<DustDevil, DustDevilModel<DustDevil>> {
        private final DustDevilModel<DustDevil> model;

        WindLayer(EntityRendererProvider.Context context, RenderLayerParent<DustDevil, DustDevilModel<DustDevil>> parent) {
            super(parent);
            this.model = new DustDevilModel<>(context.bakeLayer(ModelLayers.BREEZE_WIND));
        }

        @Override
        public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull DustDevil entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            var consumer = buffer.getBuffer(RenderType.breezeWind(WIND, entity.getWindScroll(partialTick), 0.0F));
            this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.model.wind().yRot += entity.getWindSpin(partialTick);
            enable(this.model, this.model.wind()).renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        }
    }

    private static class EyesLayer extends RenderLayer<DustDevil, DustDevilModel<DustDevil>> {
        EyesLayer(RenderLayerParent<DustDevil, DustDevilModel<DustDevil>> parent) {
            super(parent);
        }

        @Override
        public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull DustDevil entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            var consumer = buffer.getBuffer(EYES);
            enable(this.getParentModel(), this.getParentModel().head(), this.getParentModel().eyes()).renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        }
    }
}
