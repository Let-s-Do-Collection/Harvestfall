package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.RaidDeckBlockEntity;
import org.joml.Matrix4f;

public class RaidDeckRenderer implements BlockEntityRenderer<RaidDeckBlockEntity> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/raid_deck.png");
    private static final RenderType GLOW = RenderType.eyes(Harvestfall.identifier("textures/entity/raid_deck_emissive.png"));
    private static final float U0 = 2.0F / 64.0F;
    private static final float U1 = 14.0F / 64.0F;
    private static final float V0 = 34.0F / 64.0F;
    private static final float V1 = 46.0F / 64.0F;
    private static final float HALF = 6.0F / 16.0F;

    public RaidDeckRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(RaidDeckBlockEntity deck, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!deck.hasDisc()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.005D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-deck.getSpin(partialTick)));
        disc(poseStack, bufferSource.getBuffer(RenderType.entityCutout(TEXTURE)), packedLight, packedOverlay);
        poseStack.translate(0.0D, 0.001D, 0.0D);
        disc(poseStack, bufferSource.getBuffer(GLOW), LightTexture.FULL_BRIGHT, packedOverlay);
        poseStack.popPose();
    }

    private static void disc(PoseStack poseStack, VertexConsumer vertex, int light, int overlay) {
        Matrix4f matrix = poseStack.last().pose();
        PoseStack.Pose pose = poseStack.last();
        vertex.addVertex(matrix, -HALF, 0.0F, -HALF).setColor(-1).setUv(U0, V0).setOverlay(overlay).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vertex.addVertex(matrix, -HALF, 0.0F, HALF).setColor(-1).setUv(U0, V1).setOverlay(overlay).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vertex.addVertex(matrix, HALF, 0.0F, HALF).setColor(-1).setUv(U1, V1).setOverlay(overlay).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vertex.addVertex(matrix, HALF, 0.0F, -HALF).setColor(-1).setUv(U1, V0).setOverlay(overlay).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
