package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.HarvesterModel;
import net.satisfy.harvestfall.core.entity.Harvester;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class HarvesterRenderer extends MobRenderer<Harvester, HarvesterModel<Harvester>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/harvester.png");
    private static final RenderType EYES = RenderType.eyes(Harvestfall.identifier("textures/entity/harvester_eyes.png"));

    public HarvesterRenderer(EntityRendererProvider.Context context) {
        super(context, new HarvesterModel<>(context.bakeLayer(HarvesterModel.LAYER_LOCATION)), 1.0F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Harvester harvester, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                if (harvester.isInvisible()) {
                    return;
                }
                float glow = harvester.getEyeGlow(partialTick);
                if (glow < 0.02F) {
                    return;
                }
                int level = Mth.clamp((int) (glow * 255.0F), 0, 255);
                this.getParentModel().renderToBuffer(poseStack, buffer.getBuffer(EYES), 15728640, OverlayTexture.NO_OVERLAY, harvester.isFrenzied() ? FastColor.ARGB32.color(level, level, level / 8, level / 12) : FastColor.ARGB32.color(level, level, level, level));
            }

            @Override
            public @NotNull RenderType renderType() {
                return EYES;
            }
        });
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
