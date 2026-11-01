package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.client.ExtraModels;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class SpotlightRenderer implements BlockEntityRenderer<SpotlightBlockEntity> {
    private static final double YAW_PIVOT = 2.0D / 16.0D;
    private static final double LAMP_PIVOT = 5.0D / 16.0D;
    private static final double LENS = 5.0D / 16.0D;
    private static final double RANGE = 32.0D;
    private static final double ESCAPE = 0.75D;
    private static final int SIDES = 16;
    private static final float BEAM_START = 0.2F;
    private static final float BEAM_SPREAD = 0.07F;
    private static final float BEAM_ALPHA = 0.16F;
    private static final float SPOT_ALPHA = 0.5F;

    public SpotlightRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SpotlightBlockEntity spotlight, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        float yaw = spotlight.getYaw(partialTick);
        float pitch = spotlight.getPitch(partialTick);
        int color = spotlight.getColor(partialTick);
        Quaternionf mount = spotlight.getMount();

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(mount);
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        BlockState state = spotlight.getBlockState();
        ModelBlockRenderer renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        VertexConsumer cutout = buffer.getBuffer(Sheets.cutoutBlockSheet());
        poseStack.pushPose();
        poseStack.translate(0.5D, YAW_PIVOT, 0.5D);
        poseStack.mulPose(Axis.YP.rotation(yaw));
        poseStack.pushPose();
        poseStack.translate(-0.5D, -YAW_PIVOT, -0.5D);
        renderer.renderModel(poseStack.last(), cutout, state, ExtraModels.get(ExtraModels.SPOTLIGHT_BRACKET), 1.0F, 1.0F, 1.0F, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        poseStack.translate(0.0D, LAMP_PIVOT, 0.0D);
        poseStack.mulPose(Axis.XP.rotation(pitch));
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.translate(-0.5D, -YAW_PIVOT - LAMP_PIVOT, -0.5D);
        renderer.renderModel(poseStack.last(), cutout, state, ExtraModels.get(ExtraModels.SPOTLIGHT_LAMP), 1.0F, 1.0F, 1.0F, packedLight, OverlayTexture.NO_OVERLAY);
        renderer.renderModel(poseStack.last(), cutout, state, ExtraModels.get(ExtraModels.SPOTLIGHT_GLOW), ((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        renderBeam(spotlight, partialTick, yaw, pitch, color, mount, poseStack, buffer);
        poseStack.popPose();
    }

    private void renderBeam(SpotlightBlockEntity spotlight, float partialTick, float yaw, float pitch, int color, Quaternionf mount, PoseStack poseStack, MultiBufferSource buffer) {
        if (spotlight.getLevel() == null) {
            return;
        }
        Vector3f dir = new Vector3f(0.0F, 0.0F, -1.0F).rotateX(pitch).rotateY(yaw);
        Vec3 local = new Vec3(0.5D, YAW_PIVOT + LAMP_PIVOT, 0.5D).add(dir.x * LENS, dir.y * LENS, dir.z * LENS);
        Vector3f worldDir = mount.transform(new Vector3f(dir));
        Vector3f worldLocal = mount.transform(new Vector3f((float) local.x - 0.5F, (float) local.y - 0.5F, (float) local.z - 0.5F));
        Vec3 start = Vec3.atCenterOf(spotlight.getBlockPos()).add(worldLocal.x, worldLocal.y, worldLocal.z);
        Vec3 end = start.add(worldDir.x * RANGE, worldDir.y * RANGE, worldDir.z * RANGE);
        BlockHitResult hit = spotlight.getLevel().clip(new ClipContext(start.add(worldDir.x * ESCAPE, worldDir.y * ESCAPE, worldDir.z * ESCAPE), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        float length = (float) hit.getLocation().distanceTo(start);
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        boolean landed = hit.getType() == HitResult.Type.BLOCK;
        float endRadius = BEAM_START + length * BEAM_SPREAD;
        float intensity = spotlight.getIntensity();
        float beamAlpha = Math.min(1.0F, BEAM_ALPHA * intensity);
        float spotAlpha = Math.min(1.0F, SPOT_ALPHA * intensity);

        VertexConsumer light = buffer.getBuffer(RenderType.dragonRays());
        poseStack.pushPose();
        poseStack.translate(local.x, local.y, local.z);
        poseStack.mulPose(Axis.YP.rotation(yaw));
        poseStack.mulPose(Axis.XP.rotation(pitch));
        Matrix4f matrix = poseStack.last().pose();
        float endAlpha = landed ? beamAlpha * 0.35F : 0.0F;
        for (int i = 0; i < SIDES; i++) {
            float a0 = Mth.TWO_PI * i / SIDES;
            float a1 = Mth.TWO_PI * (i + 1) / SIDES;
            Vector3f near0 = new Vector3f(Mth.cos(a0) * BEAM_START, Mth.sin(a0) * BEAM_START, 0.0F);
            Vector3f near1 = new Vector3f(Mth.cos(a1) * BEAM_START, Mth.sin(a1) * BEAM_START, 0.0F);
            Vector3f far0 = new Vector3f(Mth.cos(a0) * endRadius, Mth.sin(a0) * endRadius, -length);
            Vector3f far1 = new Vector3f(Mth.cos(a1) * endRadius, Mth.sin(a1) * endRadius, -length);
            triangle(light, matrix, near0, beamAlpha, far0, endAlpha, far1, endAlpha, r, g, b);
            triangle(light, matrix, near0, beamAlpha, far1, endAlpha, near1, beamAlpha, r, g, b);
        }
        poseStack.popPose();

        if (landed) {
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.5D, 0.5D);
            poseStack.mulPose(new Quaternionf(mount).conjugate());
            poseStack.translate(-0.5D, -0.5D, -0.5D);
            renderSpot(hit, endRadius * 1.3F, spotAlpha, r, g, b, spotlight, poseStack, light);
            poseStack.popPose();
        }
    }

    private void renderSpot(BlockHitResult hit, float radius, float alpha, float r, float g, float b, SpotlightBlockEntity spotlight, PoseStack poseStack, VertexConsumer light) {
        Direction face = hit.getDirection();
        Vec3 at = hit.getLocation().subtract(Vec3.atLowerCornerOf(spotlight.getBlockPos())).add(face.getStepX() * 0.01D, face.getStepY() * 0.01D, face.getStepZ() * 0.01D);
        poseStack.pushPose();
        poseStack.translate(at.x, at.y, at.z);
        poseStack.mulPose(face.getRotation());
        Matrix4f matrix = poseStack.last().pose();
        for (int i = 0; i < SIDES; i++) {
            float a0 = Mth.TWO_PI * i / SIDES;
            float a1 = Mth.TWO_PI * (i + 1) / SIDES;
            Vector3f edge0 = new Vector3f(Mth.cos(a0) * radius, 0.0F, Mth.sin(a0) * radius);
            Vector3f edge1 = new Vector3f(Mth.cos(a1) * radius, 0.0F, Mth.sin(a1) * radius);
            triangle(light, matrix, new Vector3f(), alpha, edge0, 0.0F, edge1, 0.0F, r, g, b);
        }
        poseStack.popPose();
    }

    private static void triangle(VertexConsumer consumer, Matrix4f matrix, Vector3f p0, float alpha0, Vector3f p1, float alpha1, Vector3f p2, float alpha2, float r, float g, float b) {
        consumer.addVertex(matrix, p0.x, p0.y, p0.z).setColor(r, g, b, alpha0);
        consumer.addVertex(matrix, p1.x, p1.y, p1.z).setColor(r, g, b, alpha1);
        consumer.addVertex(matrix, p2.x, p2.y, p2.z).setColor(r, g, b, alpha2);
        consumer.addVertex(matrix, p0.x, p0.y, p0.z).setColor(r, g, b, alpha0);
        consumer.addVertex(matrix, p2.x, p2.y, p2.z).setColor(r, g, b, alpha2);
        consumer.addVertex(matrix, p1.x, p1.y, p1.z).setColor(r, g, b, alpha1);
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull SpotlightBlockEntity spotlight) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
