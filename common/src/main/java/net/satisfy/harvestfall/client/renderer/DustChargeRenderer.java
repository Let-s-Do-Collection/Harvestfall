package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.WindChargeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.DustCharge;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class DustChargeRenderer extends EntityRenderer<DustCharge> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/dust_devil/dust_charge_projectile.png");
    private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25F;
    private final WindChargeModel model;

    public DustChargeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new WindChargeModel(context.bakeLayer(ModelLayers.WIND_CHARGE));
    }

    @Override
    public void render(@NotNull DustCharge entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount < 2 && this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < MIN_CAMERA_DISTANCE_SQUARED) {
            return;
        }
        float age = entity.tickCount + partialTick;
        var consumer = buffer.getBuffer(RenderType.breezeWind(TEXTURE, age * 0.03F % 1.0F, 0.0F));
        this.model.setupAnim(entity, 0.0F, 0.0F, age, 0.0F, 0.0F);
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull DustCharge entity) {
        return TEXTURE;
    }
}
