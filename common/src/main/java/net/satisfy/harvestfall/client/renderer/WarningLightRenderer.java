package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.satisfy.harvestfall.core.block.WarningLightBlock;
import net.satisfy.harvestfall.core.block.entity.WarningLightBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class WarningLightRenderer implements BlockEntityRenderer<WarningLightBlockEntity> {
    private static final float CENTER = 7.0F / 16.0F;
    private static final float RANGE = 5.0F;
    private static final float ESCAPE = 0.3F;
    private static final float START = 0.12F;
    private static final float SPREAD = 0.18F;
    private static final float ALPHA = 0.35F;
    private static final float SPEED = 0.25F;
    private static final int SIDES = 12;
    private static final float R = 1.0F;
    private static final float G = 0.12F;
    private static final float B = 0.05F;

    public WarningLightRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WarningLightBlockEntity light, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = light.getBlockState();
        if (light.getLevel() == null || !state.hasProperty(WarningLightBlock.LIT) || !state.getValue(WarningLightBlock.LIT)) {
            return;
        }
        Direction facing = state.getValue(WarningLightBlock.FACING);
        Quaternionf mount = new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, facing.getStepX(), facing.getStepY(), facing.getStepZ());
        float angle = PlatformHelper.reduceFlashingLights() ? 0.0F : (light.getLevel().getGameTime() + partialTick) * SPEED;
        VertexConsumer consumer = buffer.getBuffer(RenderType.dragonRays());
        Vec3 center = Vec3.atCenterOf(light.getBlockPos());
        Vector3f offset = mount.transform(new Vector3f(0.0F, CENTER - 0.5F, 0.0F));
        Vec3 origin = center.add(offset.x, offset.y, offset.z);

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(mount);
        poseStack.translate(0.0D, CENTER - 0.5D, 0.0D);
        for (int side = 0; side < 2; side++) {
            float yaw = angle + side * Mth.PI;
            Vector3f dir = mount.transform(new Vector3f(Mth.sin(yaw), 0.0F, Mth.cos(yaw)));
            Vec3 from = origin.add(dir.x * ESCAPE, dir.y * ESCAPE, dir.z * ESCAPE);
            Vec3 to = origin.add(dir.x * RANGE, dir.y * RANGE, dir.z * RANGE);
            float length = (float) light.getLevel().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getLocation().distanceTo(origin);
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotation(yaw));
            renderCone(consumer, poseStack.last().pose(), length);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static void renderCone(VertexConsumer consumer, Matrix4f matrix, float length) {
        float endRadius = START + length * SPREAD;
        for (int i = 0; i < SIDES; i++) {
            float a0 = Mth.TWO_PI * i / SIDES;
            float a1 = Mth.TWO_PI * (i + 1) / SIDES;
            Vector3f near0 = new Vector3f(Mth.cos(a0) * START, Mth.sin(a0) * START, ESCAPE);
            Vector3f near1 = new Vector3f(Mth.cos(a1) * START, Mth.sin(a1) * START, ESCAPE);
            Vector3f far0 = new Vector3f(Mth.cos(a0) * endRadius, Mth.sin(a0) * endRadius, length);
            Vector3f far1 = new Vector3f(Mth.cos(a1) * endRadius, Mth.sin(a1) * endRadius, length);
            quad(consumer, matrix, near0, far0, far1, near1);
        }
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix, Vector3f near0, Vector3f far0, Vector3f far1, Vector3f near1) {
        vertex(consumer, matrix, near0, ALPHA);
        vertex(consumer, matrix, far0, 0.0F);
        vertex(consumer, matrix, far1, 0.0F);
        vertex(consumer, matrix, near0, ALPHA);
        vertex(consumer, matrix, far1, 0.0F);
        vertex(consumer, matrix, near1, ALPHA);
        vertex(consumer, matrix, near0, ALPHA);
        vertex(consumer, matrix, far1, 0.0F);
        vertex(consumer, matrix, far0, 0.0F);
        vertex(consumer, matrix, near0, ALPHA);
        vertex(consumer, matrix, near1, ALPHA);
        vertex(consumer, matrix, far1, 0.0F);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Vector3f pos, float alpha) {
        consumer.addVertex(matrix, pos.x, pos.y, pos.z).setColor(R, G, B, alpha);
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull WarningLightBlockEntity light) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
