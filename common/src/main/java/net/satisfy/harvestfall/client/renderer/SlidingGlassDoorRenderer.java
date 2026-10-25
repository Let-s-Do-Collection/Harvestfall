package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.SlidingGlassDoorBlock;
import net.satisfy.harvestfall.core.block.entity.SlidingGlassDoorBlockEntity;

public class SlidingGlassDoorRenderer implements BlockEntityRenderer<SlidingGlassDoorBlockEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Harvestfall.MOD_ID, "textures/block/sliding_glass_door_panel.png");
    private static final float PANEL_WIDTH = 1.5F;
    private static final float SLIDE = 1.0F;
    private static final float HEIGHT = 3.0F;
    private static final float HALF_DEPTH = 1.0F / 16.0F;
    private static final float U_MAX = 24.0F / 32.0F;
    private static final float V_MAX = 48.0F / 64.0F;
    private static final float EDGE_U = 0.5F / 32.0F;
    private static final float EDGE_V = 24.5F / 64.0F;

    public SlidingGlassDoorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SlidingGlassDoorBlockEntity door, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        float slide = door.getProgress(partialTick) * SLIDE;
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-door.getBlockState().getValue(SlidingGlassDoorBlock.FACING).toYRot()));
        PoseStack.Pose pose = poseStack.last();
        panel(pose, consumer, -PANEL_WIDTH - slide, -slide, false, light, overlay);
        panel(pose, consumer, slide, PANEL_WIDTH + slide, true, light, overlay);
        poseStack.popPose();
    }

    private static void panel(PoseStack.Pose pose, VertexConsumer consumer, float x0, float x1, boolean mirror, int light, int overlay) {
        float z0 = -HALF_DEPTH, z1 = HALF_DEPTH;
        float ua = mirror ? U_MAX : 0.0F, ub = mirror ? 0.0F : U_MAX;
        quad(pose, consumer, 0, 0, 1, x0, HEIGHT, z1, x0, 0, z1, x1, 0, z1, x1, HEIGHT, z1, ua, 0, ub, V_MAX, light, overlay);
        quad(pose, consumer, 0, 0, -1, x1, HEIGHT, z0, x1, 0, z0, x0, 0, z0, x0, HEIGHT, z0, ub, 0, ua, V_MAX, light, overlay);
        quad(pose, consumer, -1, 0, 0, x0, HEIGHT, z0, x0, 0, z0, x0, 0, z1, x0, HEIGHT, z1, EDGE_U, EDGE_V, EDGE_U, EDGE_V, light, overlay);
        quad(pose, consumer, 1, 0, 0, x1, HEIGHT, z1, x1, 0, z1, x1, 0, z0, x1, HEIGHT, z0, EDGE_U, EDGE_V, EDGE_U, EDGE_V, light, overlay);
        quad(pose, consumer, 0, 1, 0, x0, HEIGHT, z0, x0, HEIGHT, z1, x1, HEIGHT, z1, x1, HEIGHT, z0, EDGE_U, EDGE_V, EDGE_U, EDGE_V, light, overlay);
        quad(pose, consumer, 0, -1, 0, x0, 0, z1, x0, 0, z0, x1, 0, z0, x1, 0, z1, EDGE_U, EDGE_V, EDGE_U, EDGE_V, light, overlay);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer consumer, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float u0, float v0, float u1, float v1, int light, int overlay) {
        vertex(pose, consumer, ax, ay, az, u0, v0, nx, ny, nz, light, overlay);
        vertex(pose, consumer, bx, by, bz, u0, v1, nx, ny, nz, light, overlay);
        vertex(pose, consumer, cx, cy, cz, u1, v1, nx, ny, nz, light, overlay);
        vertex(pose, consumer, dx, dy, dz, u1, v0, nx, ny, nz, light, overlay);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, float nx, float ny, float nz, int light, int overlay) {
        consumer.addVertex(pose, x, y, z)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    @Override
    public boolean shouldRenderOffScreen(SlidingGlassDoorBlockEntity door) {
        return true;
    }
}
