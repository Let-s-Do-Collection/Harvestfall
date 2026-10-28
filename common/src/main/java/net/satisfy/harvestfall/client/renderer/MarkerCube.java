package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class MarkerCube {
    private static final float INSET = 0.001F;

    private MarkerCube() {
    }

    public static boolean isVisible() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.player.isCreative();
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, ResourceLocation texture) {
        render(poseStack, buffer, light, texture, 0xFFFFFF);
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int light, ResourceLocation texture, int color) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        float min = INSET;
        float max = 1.0F - INSET;
        for (Direction face : Direction.values()) {
            Vector3f[] corners = corners(face, min, max);
            float[][] uv = {{sprite.getU0(), sprite.getV1()}, {sprite.getU1(), sprite.getV1()}, {sprite.getU1(), sprite.getV0()}, {sprite.getU0(), sprite.getV0()}};
            for (int i = 0; i < 4; i++) {
                consumer.addVertex(matrix, corners[i].x, corners[i].y, corners[i].z).setColor(color >> 16 & 255, color >> 8 & 255, color & 255, 255).setUv(uv[i][0], uv[i][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, face.getStepX(), face.getStepY(), face.getStepZ());
            }
        }
    }

    private static Vector3f[] corners(Direction face, float min, float max) {
        return switch (face) {
            case DOWN -> new Vector3f[]{new Vector3f(min, min, max), new Vector3f(min, min, min), new Vector3f(max, min, min), new Vector3f(max, min, max)};
            case UP -> new Vector3f[]{new Vector3f(min, max, min), new Vector3f(min, max, max), new Vector3f(max, max, max), new Vector3f(max, max, min)};
            case NORTH -> new Vector3f[]{new Vector3f(max, min, min), new Vector3f(min, min, min), new Vector3f(min, max, min), new Vector3f(max, max, min)};
            case SOUTH -> new Vector3f[]{new Vector3f(min, min, max), new Vector3f(max, min, max), new Vector3f(max, max, max), new Vector3f(min, max, max)};
            case WEST -> new Vector3f[]{new Vector3f(min, min, min), new Vector3f(min, min, max), new Vector3f(min, max, max), new Vector3f(min, max, min)};
            case EAST -> new Vector3f[]{new Vector3f(max, min, max), new Vector3f(max, min, min), new Vector3f(max, max, min), new Vector3f(max, max, max)};
        };
    }
}
