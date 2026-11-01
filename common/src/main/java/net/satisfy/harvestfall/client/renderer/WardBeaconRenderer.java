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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.sound.WardBeamSoundInstance;
import net.satisfy.harvestfall.core.block.entity.LockedRustBandedDoorBlockEntity;
import net.satisfy.harvestfall.core.block.entity.WardBeaconBlockEntity;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class WardBeaconRenderer implements BlockEntityRenderer<WardBeaconBlockEntity> {
    private static final ResourceLocation BEAM = Harvestfall.identifier("textures/entity/ward_beacon_beam.png");
    private static final int BEAM_TEXTURE_HEIGHT = 32;
    private static final int COLOR = 0xFF2FB8FF;
    private static final int CORE_COLOR = 0xFFE6FAFF;
    private static final int HALO_COLOR = 0xFF1A3CC8;
    private static final int SWIRL_COLOR = 0xFF4099FF;
    private static final int BOLT_SLOTS = 3;
    private static final float BOLT_INTERVAL = 14.0F;
    private static final float BOLT_LIFE = 5.0F;
    private static final float BOLT_CHANCE = 0.7F;
    private static final float BOLT_MAX_HEIGHT = 18.0F;
    private static final int BOLT_DEPTH = 5;
    private static final float BOLT_JITTER = 0.35F;
    private static final float BOLT_BRANCH_CHANCE = 0.12F;
    private static final float BOLT_CORE_WIDTH = 0.012F;
    private static final float BOLT_GLOW_WIDTH = 0.045F;
    private static final float BOLT_HALO_WIDTH = 0.14F;
    private static final float BEAM_RADIUS = 0.25F;
    private static final float BEAM_SCALE = 16.0F * 2.0F * BEAM_RADIUS / BEAM_TEXTURE_HEIGHT;
    private static final float GLOW_RADIUS = 0.3F;
    private static final float HALO_RADIUS = 0.55F;
    private static final float PULSE_SPEED = 0.15F;
    private static final float PULSE = 0.2F;
    private static final float HALO_PULSE_SPEED = 0.05F;
    private static final float HALO_PULSE = 0.3F;
    private static final float SWIRL_RADIUS = 0.3F;
    private static final float SWIRL_DENSITY = 0.5F;
    private static final float SWIRL_SPEED = 0.004F;
    private static final float OUTER_SWIRL_RADIUS = 0.42F;
    private static final float OUTER_SWIRL_DENSITY = 0.25F;
    private static final float OUTER_SWIRL_SPEED = -0.0025F;
    private static final int FLARE_HEIGHT = 3;
    private static final float FLARE_GLOW = 0.9F;
    private static final int BURST_HEIGHT = 1;
    private static final float BURST_GLOW = 1.4F;

    public WardBeaconRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WardBeaconBlockEntity beacon, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (beacon.getLevel() == null || !beacon.hasWaterStrand() && !beacon.hasPowerStrand()) {
            return;
        }
        WardBeamSoundInstance.ensurePlaying(beacon);
        long gameTime = beacon.getLevel().getGameTime();
        float time = gameTime + partialTick;
        float pulse = 1.0F + PULSE * Mth.sin(time * PULSE_SPEED);
        float haloPulse = 1.0F + HALO_PULSE * Mth.sin(time * HALO_PULSE_SPEED);
        float burst = Mth.clamp(Mth.sin(time * PULSE_SPEED), 0.0F, 1.0F);
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BEAM, partialTick, BEAM_SCALE, gameTime, 1, BeaconRenderer.MAX_RENDER_Y, COLOR, BEAM_RADIUS, GLOW_RADIUS * pulse);
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BEAM, partialTick, -0.5F, gameTime, 1, BeaconRenderer.MAX_RENDER_Y, HALO_COLOR, 0.0F, HALO_RADIUS * haloPulse);
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BEAM, partialTick, 1.0F, gameTime, 1, FLARE_HEIGHT, COLOR, 0.0F, FLARE_GLOW * pulse);
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BEAM, partialTick, 3.0F, gameTime, 1, BURST_HEIGHT, CORE_COLOR, 0.0F, BURST_GLOW * (0.6F + 0.4F * burst));
        PoseStack.Pose pose = poseStack.last();
        column(pose, buffers.getBuffer(RenderType.energySwirl(LockedCellarRenderer.SWIRL, 0.0F, -time * SWIRL_SPEED % 1.0F)), SWIRL_RADIUS, SWIRL_DENSITY);
        column(pose, buffers.getBuffer(RenderType.energySwirl(LockedCellarRenderer.SWIRL, time * 0.001F % 1.0F, -time * OUTER_SWIRL_SPEED % 1.0F)), OUTER_SWIRL_RADIUS, OUTER_SWIRL_DENSITY);
        if (beacon.hasPowerStrand()) {
            bolts(pose, buffers.getBuffer(RenderType.lightning()), time, beacon.getBlockPos().asLong());
        }
        VertexConsumer consumer = LockedCellarRenderer.swirl(buffers, time);
        BlockPos origin = beacon.getBlockPos();
        for (LockedRustBandedDoorBlockEntity.Face face : beacon.getHull()) {
            LockedCellarRenderer.renderFace(pose, consumer, face.box().move(-origin.getX(), -origin.getY(), -origin.getZ()), face.direction(), SWIRL_COLOR);
        }
    }

    private static void bolts(PoseStack.Pose pose, VertexConsumer consumer, float time, long seed) {
        for (int slot = 0; slot < BOLT_SLOTS; slot++) {
            float offset = slot * BOLT_INTERVAL / (float) BOLT_SLOTS;
            long epoch = (long) Math.floor((time + offset) / BOLT_INTERVAL);
            float age = ((time + offset) - epoch * BOLT_INTERVAL) / BOLT_LIFE;
            if (age >= 1.0F) {
                continue;
            }
            RandomSource random = RandomSource.create(seed * 31L + slot * 7919L + epoch * 341873128712L);
            if (random.nextFloat() > BOLT_CHANCE) {
                continue;
            }
            float fade = age < 0.15F ? 1.0F : (1.0F - age) * (1.0F - age) * (random.nextFloat() < 0.5F && age > 0.4F && age < 0.55F ? 1.6F : 1.0F);
            float angle = random.nextFloat() * Mth.TWO_PI;
            float height = 1.5F + random.nextFloat() * BOLT_MAX_HEIGHT;
            float sx = 0.5F + Mth.cos(angle) * 0.15F;
            float sz = 0.5F + Mth.sin(angle) * 0.15F;
            float ex;
            float ey;
            float ez;
            if (random.nextBoolean()) {
                float turn = angle + (random.nextFloat() - 0.5F) * 1.2F;
                float reach = 0.15F + random.nextFloat() * 0.2F;
                ex = 0.5F + Mth.cos(turn) * reach;
                ey = height + 2.5F + random.nextFloat() * 4.0F;
                ez = 0.5F + Mth.sin(turn) * reach;
            } else {
                float reach = 1.5F + random.nextFloat() * 2.0F;
                ex = 0.5F + Mth.cos(angle) * reach;
                ey = height + (random.nextFloat() - 0.6F) * 2.5F;
                ez = 0.5F + Mth.sin(angle) * reach;
            }
            List<Vector3f> points = new ArrayList<>();
            points.add(new Vector3f(sx, height, sz));
            displace(points, new Vector3f(sx, height, sz), new Vector3f(ex, ey, ez), BOLT_DEPTH, random, new Vector3f(Mth.cos(angle), 0.0F, Mth.sin(angle)));
            strand(pose, consumer, points, 1.0F, fade);
            for (int i = 2; i < points.size() - 2; i++) {
                if (random.nextFloat() < BOLT_BRANCH_CHANCE) {
                    Vector3f from = points.get(i);
                    Vector3f dir = new Vector3f(points.get(i + 1)).sub(from).normalize();
                    Vector3f to = new Vector3f(dir).mul(0.6F + random.nextFloat() * 0.9F).add((random.nextFloat() - 0.5F) * 0.8F, (random.nextFloat() - 0.5F) * 0.8F, (random.nextFloat() - 0.5F) * 0.8F).add(from);
                    List<Vector3f> branch = new ArrayList<>();
                    branch.add(new Vector3f(from));
                    displace(branch, from, to, BOLT_DEPTH - 2, random, dir);
                    strand(pose, consumer, branch, 0.5F, fade * 0.7F);
                }
            }
        }
    }

    private static void displace(List<Vector3f> points, Vector3f from, Vector3f to, int depth, RandomSource random, Vector3f bias) {
        if (depth <= 0) {
            points.add(new Vector3f(to));
            return;
        }
        float length = from.distance(to);
        Vector3f mid = new Vector3f(from).add(to).mul(0.5F);
        mid.add((random.nextFloat() - 0.5F) * length * BOLT_JITTER, (random.nextFloat() - 0.5F) * length * BOLT_JITTER, (random.nextFloat() - 0.5F) * length * BOLT_JITTER);
        mid.add(new Vector3f(bias).mul(length * 0.08F));
        displace(points, from, mid, depth - 1, random, bias);
        displace(points, mid, to, depth - 1, random, bias);
    }

    private static void strand(PoseStack.Pose pose, VertexConsumer consumer, List<Vector3f> points, float scale, float fade) {
        int count = points.size() - 1;
        for (int i = 0; i < count; i++) {
            float w0 = scale * (1.0F - 0.7F * i / count);
            float w1 = scale * (1.0F - 0.7F * (i + 1) / count);
            Vector3f from = points.get(i);
            Vector3f to = points.get(i + 1);
            segment(pose, consumer, from, to, BOLT_HALO_WIDTH * w0, BOLT_HALO_WIDTH * w1, 0.15F, 0.35F, 1.0F, 0.08F * fade);
            segment(pose, consumer, from, to, BOLT_GLOW_WIDTH * w0, BOLT_GLOW_WIDTH * w1, 0.35F, 0.7F, 1.0F, 0.3F * fade);
            segment(pose, consumer, from, to, BOLT_CORE_WIDTH * w0, BOLT_CORE_WIDTH * w1, 0.9F, 0.97F, 1.0F, 0.95F * fade);
        }
    }

    private static void segment(PoseStack.Pose pose, VertexConsumer consumer, Vector3f from, Vector3f to, float w0, float w1, float r, float g, float b, float a) {
        Vector3f dir = new Vector3f(to).sub(from);
        if (dir.lengthSquared() < 1.0E-6F) {
            return;
        }
        dir.normalize();
        Vector3f side = new Vector3f(dir).cross(0.0F, 1.0F, 0.0F);
        if (side.lengthSquared() < 1.0E-4F) {
            side.set(1.0F, 0.0F, 0.0F);
        }
        side.normalize();
        Vector3f up = new Vector3f(dir).cross(side).normalize();
        quad(pose, consumer, from, to, side, w0, w1, r, g, b, a);
        quad(pose, consumer, from, to, up, w0, w1, r, g, b, a);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer consumer, Vector3f from, Vector3f to, Vector3f offset, float w0, float w1, float r, float g, float b, float a) {
        Vector3f[] corners = {
                new Vector3f(offset).mul(-w0).add(from),
                new Vector3f(offset).mul(w0).add(from),
                new Vector3f(offset).mul(w1).add(to),
                new Vector3f(offset).mul(-w1).add(to)
        };
        for (Vector3f corner : corners) {
            consumer.addVertex(pose, corner.x, corner.y, corner.z).setColor(r, g, b, a);
        }
        for (int i = corners.length - 1; i >= 0; i--) {
            consumer.addVertex(pose, corners[i].x, corners[i].y, corners[i].z).setColor(r, g, b, a);
        }
    }

    private static void column(PoseStack.Pose pose, VertexConsumer consumer, float radius, float density) {
        float min = 0.5F - radius;
        float max = 0.5F + radius;
        float top = BeaconRenderer.MAX_RENDER_Y;
        float v = (top - 1.0F) * density;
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
        consumer.addVertex(pose, x, y, z).setColor(SWIRL_COLOR).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, nx, 0.0F, nz);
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
