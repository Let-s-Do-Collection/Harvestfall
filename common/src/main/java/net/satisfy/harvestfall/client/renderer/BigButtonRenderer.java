package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.BigBlueButtonBlock;
import net.satisfy.harvestfall.core.block.BigButtonBlock;
import net.satisfy.harvestfall.core.block.entity.BigButtonBlockEntity;
import org.joml.Matrix4f;

public class BigButtonRenderer implements BlockEntityRenderer<BigButtonBlockEntity> {
    private static final ResourceLocation RED_TEXTURE = Harvestfall.identifier("textures/block/big_red_button.png");
    private static final ResourceLocation BLUE_TEXTURE = Harvestfall.identifier("textures/block/big_blue_button.png");
    private static final float MIN = 6.5F / 16.0F;
    private static final float MAX = 9.5F / 16.0F;
    private static final float FRONT = 13.0F / 16.0F;
    private static final float BACK = 15.0F / 16.0F;
    private static final float TRAVEL = 1.0F / 16.0F;
    private static final float GLOW_INSET = 0.002F;

    public BigButtonRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BigButtonBlockEntity button, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Direction facing = button.getBlockState().getValue(BigButtonBlock.FACING);
        ResourceLocation texture = button.getBlockState().getBlock() instanceof BigBlueButtonBlock ? BLUE_TEXTURE : RED_TEXTURE;
        float press = button.getPress(partialTick);
        float eased = press * press * (3.0F - 2.0F * press);
        float depth = eased * TRAVEL;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot() + 180.0F));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        Matrix4f matrix = poseStack.last().pose();
        PoseStack.Pose pose = poseStack.last();
        knob(pose, matrix, buffer.getBuffer(RenderType.entityCutout(texture)), FRONT + depth, BACK + depth, 0.0F, 1.0F, 1.0F, 1.0F, packedLight);
        float time = button.getLevel() == null ? 0.0F : button.getLevel().getGameTime() + partialTick;
        float glow = 0.55F + eased * (0.35F + 0.1F * Mth.sin(time * 0.3F));
        knob(pose, matrix, buffer.getBuffer(RenderType.eyes(texture)), FRONT + depth, BACK + depth, GLOW_INSET, glow, glow, glow, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    private static void knob(PoseStack.Pose pose, Matrix4f matrix, VertexConsumer consumer, float front, float back, float grow, float red, float green, float blue, int light) {
        float x0 = MIN - grow;
        float x1 = MAX + grow;
        float y0 = MIN - grow;
        float y1 = MAX + grow;
        float z0 = front - grow;
        float z1 = back;
        quad(pose, matrix, consumer, new float[][]{{x1, y1, z0}, {x0, y1, z0}, {x0, y0, z0}, {x1, y0, z0}}, 5, 2, 8, 5, 1, 0, 0, -1, red, green, blue, light);
        quad(pose, matrix, consumer, new float[][]{{x1, y1, z1}, {x1, y1, z0}, {x1, y0, z0}, {x1, y0, z1}}, 8, 2, 10, 5, 0, 1, 0, 0, red, green, blue, light);
        quad(pose, matrix, consumer, new float[][]{{x0, y1, z0}, {x0, y1, z1}, {x0, y0, z1}, {x0, y0, z0}}, 8, 2, 10, 5, 0, -1, 0, 0, red, green, blue, light);
        quad(pose, matrix, consumer, new float[][]{{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}}, 5, 5, 8, 7, 0, 0, 1, 0, red, green, blue, light);
        quad(pose, matrix, consumer, new float[][]{{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}}, 5, 7, 8, 5, 0, 0, -1, 0, red, green, blue, light);
    }

    private static void quad(PoseStack.Pose pose, Matrix4f matrix, VertexConsumer consumer, float[][] corners, float u0, float v0, float u1, float v1, int rotation, float nx, float ny, float nz, float red, float green, float blue, int light) {
        float[][] uv = {{u0 / 16.0F, v0 / 16.0F}, {u1 / 16.0F, v0 / 16.0F}, {u1 / 16.0F, v1 / 16.0F}, {u0 / 16.0F, v1 / 16.0F}};
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < 4; i++) {
                int index = pass == 0 ? i : 3 - i;
                float[] corner = corners[index];
                float[] coords = uv[(index + rotation) % 4];
                consumer.addVertex(matrix, corner[0], corner[1], corner[2]).setColor(red, green, blue, 1.0F).setUv(coords[0], coords[1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
            }
        }
    }
}
