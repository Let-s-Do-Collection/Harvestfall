package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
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
                if (!harvester.isRemains() && !harvester.isInvisible()) {
                    super.render(poseStack, buffer, packedLight, harvester, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
                }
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
