package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.Tumbleweed;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class TumbleweedRenderer extends EntityRenderer<Tumbleweed> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/tumbleweed.png");
    private static final float HALF = 0.5F;

    public TumbleweedRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(@NotNull Tumbleweed entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float squash = Mth.lerp(partialTick, entity.squashO, entity.squash);
        float height = 1.0F - 0.35F * squash;
        float width = 1.0F + 0.2F * squash;
        poseStack.translate(0.0F, HALF * height, 0.0F);
        poseStack.scale(width, height, width);
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.rollO, entity.roll)));
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(45.0F + i * 90.0F));
            PoseStack.Pose pose = poseStack.last();
            vertex(consumer, pose, -HALF, -HALF, 0.0F, 1.0F, packedLight);
            vertex(consumer, pose, HALF, -HALF, 1.0F, 1.0F, packedLight);
            vertex(consumer, pose, HALF, HALF, 1.0F, 0.0F, packedLight);
            vertex(consumer, pose, -HALF, HALF, 0.0F, 0.0F, packedLight);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v, int light) {
        consumer.addVertex(pose, x, y, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Tumbleweed entity) {
        return TEXTURE;
    }
}
