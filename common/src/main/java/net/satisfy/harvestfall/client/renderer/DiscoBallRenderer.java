package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.DiscoBallBlockEntity;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class DiscoBallRenderer implements BlockEntityRenderer<DiscoBallBlockEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("disco_ball"), "main");
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/disco_ball.png");
    private static final ResourceLocation GLOW = Harvestfall.identifier("textures/entity/disco_ball_glow.png");
    private static final float GLINT_MIN = 40.0F;
    private static final double BALL_HEIGHT = 0.5D;
    private static final float SPIN = 0.015F;
    private static final int SPOTS = 28;
    private static final double RANGE = 24.0D;
    private static final double GOLDEN = Math.PI * (3.0D - Math.sqrt(5.0D));
    private static final float SPOT_ALPHA = 0.7F;
    private static final double PIXEL = 16.0D;

    private final ModelPart ball;

    public DiscoBallRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(LAYER_LOCATION);
        this.ball = root.getChild("ball");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("ball", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(DiscoBallBlockEntity disco, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = disco.getLevel();
        if (level == null) {
            return;
        }
        float time = level.getGameTime() + partialTick;
        float spin = time * SPIN;

        poseStack.pushPose();
        poseStack.translate(0.5D, BALL_HEIGHT, 0.5D);
        poseStack.mulPose(Axis.YP.rotation(spin));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        this.ball.render(poseStack, buffer.getBuffer(RenderType.entityCutout(TEXTURE)), packedLight, packedOverlay);
        boolean calm = PlatformHelper.reduceFlashingLights();
        boolean lit = calm || !DiscoBallBlockEntity.motif || flicker(level.getGameTime(), disco);
        if (lit) {
            float beat = BigCheese.beats(level.getGameTime(), partialTick);
            float glint = Mth.sin(beat * Mth.PI);
            int shade = calm || DiscoBallBlockEntity.motif ? 255 : (int) (GLINT_MIN + glint * glint * (255.0F - GLINT_MIN));
            this.ball.render(poseStack, buffer.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF000000 | shade << 16 | shade << 8 | shade);
        }
        poseStack.popPose();
        if (!lit) {
            return;
        }

        Vec3 center = Vec3.atLowerCornerOf(disco.getBlockPos()).add(0.5D, BALL_HEIGHT, 0.5D);
        VertexConsumer light = buffer.getBuffer(RenderType.dragonRays());
        for (int i = 0; i < SPOTS; i++) {
            double y = -1.0D + (i + 0.5D) / SPOTS * 1.4D;
            double radius = Math.sqrt(1.0D - y * y);
            double angle = i * GOLDEN + spin;
            Vec3 direction = new Vec3(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
            Vec3 start = center.add(direction.scale(0.9D));
            BlockHitResult hit = level.clip(new ClipContext(start, start.add(direction.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (hit.getType() != HitResult.Type.BLOCK) {
                continue;
            }
            int color = color(disco.getMood(), i, time);
            float size = Math.max(1.0F, Math.round((0.1F + (float) hit.getLocation().distanceTo(center) * 0.012F) * (float) PIXEL * 0.5F)) / (float) PIXEL;
            spot(hit, size, color, disco, poseStack, light);
        }
    }

    private static boolean flicker(long time, DiscoBallBlockEntity disco) {
        int step = (int) (time / 2L) + (int) disco.getBlockPos().asLong();
        int noise = Math.floorMod(Mth.murmurHash3Mixer(step), 16);
        int burst = Math.floorMod((int) (time / 9L), 7);
        return burst != 0 && noise > 4;
    }

    private static int color(DiscoBallBlockEntity.Mood mood, int index, float time) {
        return switch (mood) {
            case ALERT -> 0xFF2A2A;
            case STAR -> 0xFFD98A;
            case WIN -> 0x39FF14;
            default -> Mth.hsvToRgb((index * 0.137F + time * 0.002F) % 1.0F, 0.55F, 1.0F);
        };
    }

    private static void spot(BlockHitResult hit, float cell, int color, DiscoBallBlockEntity disco, PoseStack poseStack, VertexConsumer consumer) {
        Direction face = hit.getDirection();
        Vec3 hitAt = hit.getLocation();
        Vec3 snapped = new Vec3(Math.round(hitAt.x * PIXEL) / PIXEL, Math.round(hitAt.y * PIXEL) / PIXEL, Math.round(hitAt.z * PIXEL) / PIXEL);
        Vec3 at = snapped.subtract(Vec3.atLowerCornerOf(disco.getBlockPos())).add(face.getStepX() * 0.01D, face.getStepY() * 0.01D, face.getStepZ() * 0.01D);
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        poseStack.pushPose();
        poseStack.translate(at.x, at.y, at.z);
        poseStack.mulPose(face.getRotation());
        Matrix4f matrix = poseStack.last().pose();
        float half = cell * 2.0F;
        quad(matrix, consumer, -cell, -half, cell, half, r, g, b);
        quad(matrix, consumer, -half, -cell, -cell, cell, r, g, b);
        quad(matrix, consumer, cell, -cell, half, cell, r, g, b);
        poseStack.popPose();
    }

    private static void quad(Matrix4f matrix, VertexConsumer consumer, float x0, float z0, float x1, float z1, float r, float g, float b) {
        consumer.addVertex(matrix, x0, 0.0F, z0).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x0, 0.0F, z1).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x1, 0.0F, z1).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x0, 0.0F, z0).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x1, 0.0F, z1).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x1, 0.0F, z0).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x0, 0.0F, z0).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x1, 0.0F, z1).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x0, 0.0F, z1).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x0, 0.0F, z0).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x1, 0.0F, z0).setColor(r, g, b, SPOT_ALPHA);
        consumer.addVertex(matrix, x1, 0.0F, z1).setColor(r, g, b, SPOT_ALPHA);
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull DiscoBallBlockEntity disco) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
