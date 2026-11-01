package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.LockedRustBandedDoorBlockEntity;

public class LockedCellarRenderer implements BlockEntityRenderer<LockedRustBandedDoorBlockEntity> {
    public static final ResourceLocation SWIRL = Harvestfall.identifier("textures/entity/swirl.png");
    private static final float INFLATE = 0.02F;
    private static final float UV_SCALE = 0.25F;
    private static final int NEUTRAL = 0xFF808080;

    public LockedCellarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LockedRustBandedDoorBlockEntity door, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (door.getLevel() == null) {
            return;
        }
        VertexConsumer consumer = swirl(buffers, door.getLevel().getGameTime() + partialTick);
        PoseStack.Pose pose = poseStack.last();
        for (LockedRustBandedDoorBlockEntity.Face face : door.getFaces()) {
            renderFace(pose, consumer, face.box(), face.direction());
        }
    }

    public static VertexConsumer swirl(MultiBufferSource buffers, float ticks) {
        float offset = Mth.cos(ticks * 0.02F) * 3.0F;
        return buffers.getBuffer(RenderType.energySwirl(SWIRL, offset % 1.0F, ticks * 0.01F % 1.0F));
    }

    public static void renderFace(PoseStack.Pose pose, VertexConsumer consumer, AABB box, Direction direction) {
        renderFace(pose, consumer, box, direction, NEUTRAL);
    }

    public static void renderFace(PoseStack.Pose pose, VertexConsumer consumer, AABB box, Direction direction, int color) {
        float x0 = (float) box.minX - INFLATE, y0 = (float) box.minY - INFLATE, z0 = (float) box.minZ - INFLATE;
        float x1 = (float) box.maxX + INFLATE, y1 = (float) box.maxY + INFLATE, z1 = (float) box.maxZ + INFLATE;
        switch (direction) {
            case DOWN -> quad(pose, consumer, color, direction, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, z1, x1, z0);
            case UP -> quad(pose, consumer, color, direction, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, z0, x1, z1);
            case NORTH -> quad(pose, consumer, color, direction, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, x0, y0);
            case SOUTH -> quad(pose, consumer, color, direction, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, x1, y0);
            case WEST -> quad(pose, consumer, color, direction, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, z0, y1, z1, y0);
            case EAST -> quad(pose, consumer, color, direction, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, z1, y1, z0, y0);
        }
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer consumer, int color, Direction direction,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float u0, float v0, float u1, float v1) {
        float nx = direction.getStepX(), ny = direction.getStepY(), nz = direction.getStepZ();
        vertex(pose, consumer, color, ax, ay, az, u0, v0, nx, ny, nz);
        vertex(pose, consumer, color, bx, by, bz, u0, v1, nx, ny, nz);
        vertex(pose, consumer, color, cx, cy, cz, u1, v1, nx, ny, nz);
        vertex(pose, consumer, color, dx, dy, dz, u1, v0, nx, ny, nz);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, int color, float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        consumer.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(u * UV_SCALE, v * UV_SCALE)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }

    @Override
    public boolean shouldRenderOffScreen(LockedRustBandedDoorBlockEntity door) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
