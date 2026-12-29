package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.mixin.client.HorseModelAccessor;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class HorseBannerLayer<T extends AbstractHorse, M extends HorseModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation FLAG_TEXTURE = Harvestfall.identifier("textures/banner/battered_banner.png");
    private static final float SCALE = 0.66F;
    private final EntityModelSet models;
    private ModelPart banner;

    public HorseBannerLayer(RenderLayerParent<T, M> parent, EntityModelSet models) {
        super(parent);
        this.models = models;
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, T horse, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (horse.isInvisible() || !horse.getBodyArmorItem().is(ObjectRegistry.BATTERED_HORSE_ARMOR.get())) {
            return;
        }
        if (this.banner == null) {
            this.banner = this.models.bakeLayer(BatteredBannerRenderer.LAYER_LOCATION);
        }
        ModelPart flag = this.banner.getChild(BatteredBannerRenderer.FLAG);
        poseStack.pushPose();
        ((HorseModelAccessor) this.getParentModel()).harvestfall$getBody().translateAndRotate(poseStack);
        poseStack.translate(0.0F, (-8.0F - 12.0F * SCALE) / 16.0F, 3.0F / 16.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(SCALE, SCALE, SCALE);
        VertexConsumer base = ModelBakery.BANNER_BASE.buffer(buffer, RenderType::entitySolid);
        this.banner.getChild(BatteredBannerRenderer.POLE).render(poseStack, base, packedLight, OverlayTexture.NO_OVERLAY);
        this.banner.getChild(BatteredBannerRenderer.BAR).render(poseStack, base, packedLight, OverlayTexture.NO_OVERLAY);
        float wave = (horse.getId() * 7 + ageInTicks) / 100.0F;
        flag.y = -32.0F;
        flag.xRot = (-0.0125F + 0.01F * Mth.cos(Mth.TWO_PI * wave)) * Mth.PI - limbSwingAmount * 0.35F;
        flag.render(poseStack, buffer.getBuffer(RenderType.entitySolid(FLAG_TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
