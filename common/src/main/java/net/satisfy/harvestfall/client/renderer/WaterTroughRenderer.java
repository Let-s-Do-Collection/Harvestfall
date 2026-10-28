package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WaterTroughBlock;
import net.satisfy.harvestfall.core.block.entity.WaterTroughBlockEntity;

import java.util.Map;
import java.util.WeakHashMap;

public class WaterTroughRenderer implements BlockEntityRenderer<WaterTroughBlockEntity> {
    private static final float BOTTOM = 6.0F;
    private static final float TOP = 11.5F;
    private static final float END = 4.0F;
    private static final float RAIL = 2.0F;
    private static final float WATER_ALPHA = 0.8F;
    private static final float WAVE = 0.3F;
    private static final float SETTLE = 6.0F;
    private static final int SEGMENTS_X = 8;
    private static final int SEGMENTS_Z = 4;
    private final Map<WaterTroughBlockEntity, Shown> shown = new WeakHashMap<>();

    public WaterTroughRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WaterTroughBlockEntity trough, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Level level = trough.getLevel();
        BlockState state = trough.getBlockState();
        if (level == null || !(state.getBlock() instanceof WaterTroughBlock)) {
            return;
        }
        float fill = smoothFill(trough, level);
        if (fill <= 0.001F) {
            return;
        }
        BlockPos pos = trough.getBlockPos();
        Direction facing = state.getValue(WaterTroughBlock.FACING);
        Direction side = WaterTroughBlock.side(state);
        WaterTroughBlock.Part part = state.getValue(WaterTroughBlock.PART);
        boolean open0 = part == WaterTroughBlock.Part.RIGHT || part == WaterTroughBlock.Part.MIDDLE;
        boolean open1 = part == WaterTroughBlock.Part.LEFT || part == WaterTroughBlock.Part.MIDDLE;
        float x0 = open0 ? 0.0F : END, x1 = open1 ? 16.0F : 16.0F - END;
        float z0 = RAIL, z1 = 16.0F - RAIL;
        float surface = BOTTOM + (TOP - BOTTOM) * fill;
        float offset = (pos.getX() * side.getStepX() + pos.getZ() * side.getStepZ()) * 16.0F;
        float time = (level.getGameTime() + partialTick) / 20.0F;

        TextureAtlasSprite still = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getBlockModel(Blocks.WATER.defaultBlockState()).getParticleIcon();
        int dye = WaterTroughBlockEntity.group(level, pos).color();
        int color = dye == WaterTroughBlockEntity.CLEAR ? BiomeColors.getAverageWaterColor(level, pos) : dye;
        float r = (color >> 16 & 0xFF) / 255.0F, g = (color >> 8 & 0xFF) / 255.0F, b = (color & 0xFF) / 255.0F;
        int packed = LevelRenderer.getLightColor(level, pos);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-((facing.get2DDataValue() + 2) % 4) * 90.0F));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer consumer = buffers.getBuffer(RenderType.translucentMovingBlock());

        float[][] heights = new float[SEGMENTS_X + 1][SEGMENTS_Z + 1];
        for (int i = 0; i <= SEGMENTS_X; i++) {
            float x = Mth.lerp((float) i / SEGMENTS_X, x0, x1);
            for (int j = 0; j <= SEGMENTS_Z; j++) {
                float z = Mth.lerp((float) j / SEGMENTS_Z, z0, z1);
                heights[i][j] = surface + wave(offset + x, z, time) * Math.min(1.0F, fill * 4.0F);
            }
        }
        for (int i = 0; i < SEGMENTS_X; i++) {
            float xa = Mth.lerp((float) i / SEGMENTS_X, x0, x1), xb = Mth.lerp((float) (i + 1) / SEGMENTS_X, x0, x1);
            for (int j = 0; j < SEGMENTS_Z; j++) {
                float za = Mth.lerp((float) j / SEGMENTS_Z, z0, z1), zb = Mth.lerp((float) (j + 1) / SEGMENTS_Z, z0, z1);
                float[][] points = {{xa, heights[i][j], za}, {xa, heights[i][j + 1], zb}, {xb, heights[i + 1][j + 1], zb}, {xb, heights[i + 1][j], za}};
                float nx = (heights[i][j] - heights[i + 1][j]) / (xb - xa), nz = (heights[i][j] - heights[i][j + 1]) / (zb - za);
                float length = Mth.sqrt(nx * nx + 1.0F + nz * nz);
                for (float[] point : points) {
                    float shade = 0.9F + 0.1F * (point[1] - surface) / WAVE;
                    consumer.addVertex(pose, point[0] / 16.0F, point[1] / 16.0F, point[2] / 16.0F)
                            .setColor(r * shade, g * shade, b * shade, WATER_ALPHA)
                            .setUv(still.getU(point[0] / 16.0F), still.getV(point[2] / 16.0F))
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(packed)
                            .setNormal(pose, nx / length, 1.0F / length, nz / length);
                }
            }
        }
        poseStack.popPose();
    }

    private static float wave(float a, float z, float time) {
        return WAVE * 0.6F * Mth.sin(time * 2.2F + a * 0.45F)
                + WAVE * 0.4F * Mth.sin(time * 1.6F - a * 0.2F + z * 0.7F);
    }

    private float smoothFill(WaterTroughBlockEntity trough, Level level) {
        float target = WaterTroughBlockEntity.group(level, trough.getBlockPos()).fill();
        long now = Util.getMillis();
        Shown entry = shown.get(trough);
        if (entry == null) {
            shown.put(trough, new Shown(target, now));
            return target;
        }
        float delta = Math.min((now - entry.time) / 1000.0F, 0.25F);
        entry.fill += (target - entry.fill) * (1.0F - (float) Math.exp(-delta * SETTLE));
        entry.time = now;
        return entry.fill;
    }

    private static final class Shown {
        private float fill;
        private long time;

        private Shown(float fill, long time) {
            this.fill = fill;
            this.time = time;
        }
    }
}
