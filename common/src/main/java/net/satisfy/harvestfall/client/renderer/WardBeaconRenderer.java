package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.block.entity.LockedIronBandedDoorBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WardBeaconBlockEntity;

public class WardBeaconRenderer implements BlockEntityRenderer<WardBeaconBlockEntity> {
    private static final int COLOR = 0xFFE8823A;
    private static final float BEAM_RADIUS = 0.2F;
    private static final float GLOW_RADIUS = 0.25F;
    private static final float PULSE_SPEED = 0.15F;
    private static final float PULSE = 0.15F;
    private static final float SWIRL_RADIUS = 0.3F;
    private static final float SWIRL_DENSITY = 0.5F;
    private static final float SWIRL_SPEED = 0.004F;
    private static final int FLARE_HEIGHT = 3;
    private static final float FLARE_GLOW = 0.7F;

    public WardBeaconRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WardBeaconBlockEntity beacon, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (beacon.getLevel() == null || !beacon.hasWaterStrand() && !beacon.hasPowerStrand()) {
            return;
        }
        long gameTime = beacon.getLevel().getGameTime();
        float time = gameTime + partialTick;
        float pulse = 1.0F + PULSE * Mth.sin(time * PULSE_SPEED);
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F, gameTime, 1, BeaconRenderer.MAX_RENDER_Y, COLOR, BEAM_RADIUS, GLOW_RADIUS * pulse);
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F, gameTime, 1, FLARE_HEIGHT, COLOR, 0.0F, FLARE_GLOW * pulse);
        PoseStack.Pose pose = poseStack.last();
        column(pose, buffers.getBuffer(RenderType.energySwirl(LockedCellarRenderer.SWIRL, 0.0F, -time * SWIRL_SPEED % 1.0F)));
        VertexConsumer consumer = LockedCellarRenderer.swirl(buffers, time);
        BlockPos origin = beacon.getBlockPos();
        for (LockedIronBandedDoorBlockEntity.Face face : beacon.getHull()) {
            LockedCellarRenderer.renderFace(pose, consumer, face.box().move(-origin.getX(), -origin.getY(), -origin.getZ()), face.direction());
        }
    }

    private static void column(PoseStack.Pose pose, VertexConsumer consumer) {
        float min = 0.5F - SWIRL_RADIUS;
        float max = 0.5F + SWIRL_RADIUS;
        float top = BeaconRenderer.MAX_RENDER_Y;
        float v = (top - 1.0F) * SWIRL_DENSITY;
        side(pose, consumer, max, min, min, min, top, v, 0.0F, -1.0F);
        side(pose, consumer, min, max, max, max, top, v, 0.0F, 1.0F);
        side(pose, consumer, min, min, min, max, top, v, -1.0F, 0.0F);
        side(pose, consumer, max, max, max, min, top, v, 1.0F, 0.0F);
    }

    private static void side(PoseStack.Pose pose, VertexConsumer consumer, float x0, float z0, float x1, float z1, float top, float v, float nx, float nz) {
        vertex(pose, consumer, x0, top, z0, 0.0F, 0.0F, nx, nz);
        vertex(pose, consumer, x0, 1.0F, z0, 0.0F, v, nx, nz);
        vertex(pose, consumer, x1, 1.0F, z1, 1.0F, v, nx, nz);
        vertex(pose, consumer, x1, top, z1, 1.0F, 0.0F, nx, nz);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, float nx, float nz) {
        consumer.addVertex(pose, x, y, z).setColor(0.5F, 0.5F, 0.5F, 1.0F).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, nx, 0.0F, nz);
    }

    @Override
    public boolean shouldRenderOffScreen(WardBeaconBlockEntity beacon) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    public AABB getRenderBoundingBox(WardBeaconBlockEntity beacon) {
        BlockPos pos = beacon.getBlockPos();
        return new AABB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + BeaconRenderer.MAX_RENDER_Y, pos.getZ() + 2);
    }
}
