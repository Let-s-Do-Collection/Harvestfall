package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.foundation.block.ClothColor;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.sound.WindmillSoundInstance;
import net.satisfy.harvestfall.core.block.WindmillSailBlock;
import net.satisfy.harvestfall.core.block.entity.WindmillBearingBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class WindmillBearingRenderer implements BlockEntityRenderer<WindmillBearingBlockEntity> {
    private static final float GEAR_Z = 13.0F;
    private static final Gear[] GEARS = {
            new Gear(Harvestfall.identifier("block/windmill_bearing_cogwheel_0"), 2.0F, 14.0F, 14.0F, 1.0F, 1.0F, 15.0F, 15.0F, 1.0F),
            new Gear(Harvestfall.identifier("block/windmill_bearing_cogwheel_1"), 14.5F, 13.5F, 11.0F, 3.0F, 3.0F, 14.0F, 14.0F, -14.0F / 11.0F),
            new Gear(Harvestfall.identifier("block/windmill_bearing_cogwheel_3"), 10.0F, 4.0F, 8.0F, 4.0F, 4.0F, 12.0F, 12.0F, 14.0F / 8.0F),
            new Gear(Harvestfall.identifier("block/windmill_bearing_cogwheel_2"), 1.5F, 2.5F, 7.0F, 5.0F, 4.0F, 12.0F, 11.0F, -2.0F)
    };

    private static final ResourceLocation SHAFT_TEXTURE = Harvestfall.identifier("block/ward_beacon_top");
    private static final float[][] SHAFT_FACES = {
            {6, 10, 16, 10, 10, 16, 10, 6, 16, 6, 6, 16, 0, 0, 1, 9, 2, 13, 6},
            {10, 10, 16, 10, 10, 12, 10, 6, 12, 10, 6, 16, 1, 0, 0, 8, 11, 12, 15},
            {6, 10, 12, 6, 10, 16, 6, 6, 16, 6, 6, 12, -1, 0, 0, 1, 11, 5, 15},
            {6, 10, 12, 10, 10, 12, 10, 10, 16, 6, 10, 16, 0, 1, 0, 9, 1, 13, 5},
            {6, 6, 16, 10, 6, 16, 10, 6, 12, 6, 6, 12, 0, -1, 0, 2, 3, 6, 7}
    };

    private record Gear(ResourceLocation texture, float x, float y, float size, float u0, float v0, float u1, float v1, float ratio) {
    }

    public WindmillBearingRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WindmillBearingBlockEntity bearing, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = bearing.getFacing();
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        BlockState bearingState = bearing.getBlockState();
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        if (bearing.isRunning() && bearing.getLevel() != null) {
            float time = bearing.getLevel().getGameTime() + partialTick;
            float strength = Mth.clamp((bearing.getSpeed() - 1.5F) / 4.5F, 0.0F, 1.0F);
            float wobble = strength * (Mth.sin(time * 0.9F) + 0.5F * Mth.sin(time * 2.3F + 1.1F)) * 0.6F;
            poseStack.mulPose((facing.getAxis().isHorizontal() ? Axis.YP : Axis.XP).rotationDegrees(wobble));
        }
        poseStack.mulPose(WindmillBearingBlockEntity.rotation(facing, bearing.getAngle(partialTick)));
        poseStack.pushPose();
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        int bearingLight = surroundingLight(bearing, light);
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(RenderType.solid()), bearingState, dispatcher.getBlockModel(bearingState), 1.0F, 1.0F, 1.0F, bearingLight, OverlayTexture.NO_OVERLAY);
        float gearAngle = bearing.getGearAngle(partialTick);
        poseStack.rotateAround(Axis.YP.rotationDegrees(180.0F - facing.toYRot()), 0.5F, 0.5F, 0.5F);
        renderGears(gearAngle, poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), bearingLight);
        renderShaft(gearAngle, poseStack, buffers.getBuffer(Sheets.cutoutBlockSheet()), bearingLight);
        poseStack.popPose();
        if (!bearing.isRunning() || bearing.getSails().isEmpty()) {
            poseStack.popPose();
            return;
        }
        WindmillSoundInstance.ensurePlaying(bearing);
        BlockState plain = ObjectRegistry.WINDMILL_SAIL.get().defaultBlockState().setValue(WindmillSailBlock.FACING, facing);
        List<BlockPos> sails = bearing.getSails();
        for (int i = 0; i < sails.size(); i++) {
            BlockPos offset = sails.get(i);
            ClothColor color = bearing.getSailColor(i);
            BlockState sail = plain.setValue(WindmillSailBlock.COLOR, color);
            BakedModel model = dispatcher.getBlockModel(sail);
            int tint = color.tint();
            poseStack.pushPose();
            poseStack.translate(offset.getX() - 0.5F, offset.getY() - 0.5F, offset.getZ() - 0.5F);
            int sailLight = bearing.getLevel() == null ? light : LevelRenderer.getLightColor(bearing.getLevel(), bearing.getBlockPos().offset(offset));
            dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), sail, model, FastColor.ARGB32.red(tint) / 255.0F, FastColor.ARGB32.green(tint) / 255.0F, FastColor.ARGB32.blue(tint) / 255.0F, sailLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static void renderGears(float angle, PoseStack.Pose pose, VertexConsumer consumer, int light) {
        Function<ResourceLocation, TextureAtlasSprite> atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        for (Gear gear : GEARS) {
            TextureAtlasSprite sprite = atlas.apply(gear.texture());
            float radians = angle * gear.ratio() * Mth.DEG_TO_RAD;
            float cos = Mth.cos(radians);
            float sin = Mth.sin(radians);
            float half = gear.size() / 2.0F;
            List<float[]> polygon = new ArrayList<>(4);
            float[][] corners = {{-half, -half}, {half, -half}, {half, half}, {-half, half}};
            for (float[] corner : corners) {
                float x = gear.x() + corner[0] * cos - corner[1] * sin;
                float y = gear.y() + corner[0] * sin + corner[1] * cos;
                float u = gear.u0() + (corner[0] + half) / gear.size() * (gear.u1() - gear.u0());
                float v = gear.v0() + (half - corner[1]) / gear.size() * (gear.v1() - gear.v0());
                polygon.add(new float[]{x, y, u, v});
            }
            polygon = clip(polygon, 0, 0.0F, true);
            polygon = clip(polygon, 0, 16.0F, false);
            polygon = clip(polygon, 1, 0.0F, true);
            polygon = clip(polygon, 1, 16.0F, false);
            if (polygon.size() < 3) {
                continue;
            }
            for (int i = 1; i < polygon.size() - 1; i++) {
                float[] a = polygon.get(0);
                float[] b = polygon.get(i);
                float[] c = polygon.get(i + 1);
                vertex(consumer, pose, sprite, a, 1.0F, light, 0.0F);
                vertex(consumer, pose, sprite, b, 1.0F, light, 0.0F);
                vertex(consumer, pose, sprite, c, 1.0F, light, 0.0F);
                vertex(consumer, pose, sprite, c, 1.0F, light, 0.0F);
                vertex(consumer, pose, sprite, c, -1.0F, light, gear.u0() + gear.u1());
                vertex(consumer, pose, sprite, c, -1.0F, light, gear.u0() + gear.u1());
                vertex(consumer, pose, sprite, b, -1.0F, light, gear.u0() + gear.u1());
                vertex(consumer, pose, sprite, a, -1.0F, light, gear.u0() + gear.u1());
            }
        }
    }

    private static void renderShaft(float angle, PoseStack poseStack, VertexConsumer consumer, int light) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(SHAFT_TEXTURE);
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        poseStack.translate(-0.5F, -0.5F, 0.0F);
        PoseStack.Pose pose = poseStack.last();
        for (float[] face : SHAFT_FACES) {
            float[][] uvs = {{face[15], face[16]}, {face[17], face[16]}, {face[17], face[18]}, {face[15], face[18]}};
            for (int corner = 3; corner >= 0; corner--) {
                consumer.addVertex(pose, face[corner * 3] / 16.0F, face[corner * 3 + 1] / 16.0F, face[corner * 3 + 2] / 16.0F)
                        .setColor(-1)
                        .setUv(sprite.getU(uvs[corner][0] / 16.0F), sprite.getV(uvs[corner][1] / 16.0F))
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(pose, face[12], face[13], face[14]);
            }
        }
        poseStack.popPose();
    }

    private static List<float[]> clip(List<float[]> polygon, int axis, float bound, boolean keepAbove) {
        List<float[]> result = new ArrayList<>(polygon.size() + 4);
        for (int i = 0; i < polygon.size(); i++) {
            float[] current = polygon.get(i);
            float[] next = polygon.get((i + 1) % polygon.size());
            boolean currentInside = keepAbove ? current[axis] >= bound : current[axis] <= bound;
            boolean nextInside = keepAbove ? next[axis] >= bound : next[axis] <= bound;
            if (currentInside) {
                result.add(current);
            }
            if (currentInside != nextInside) {
                float t = (bound - current[axis]) / (next[axis] - current[axis]);
                float[] cut = new float[4];
                for (int j = 0; j < 4; j++) {
                    cut[j] = current[j] + (next[j] - current[j]) * t;
                }
                result.add(cut);
            }
        }
        return result;
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, TextureAtlasSprite sprite, float[] point, float normal, int light, float mirror) {
        float u = mirror == 0.0F ? point[2] : mirror - point[2];
        consumer.addVertex(pose, point[0] / 16.0F, point[1] / 16.0F, GEAR_Z / 16.0F)
                .setColor(-1)
                .setUv(sprite.getU(u / 16.0F), sprite.getV(point[3] / 16.0F))
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 0.0F, normal);
    }

    private static int surroundingLight(WindmillBearingBlockEntity bearing, int fallback) {
        if (bearing.getLevel() == null) {
            return fallback;
        }
        int block = 0;
        int sky = 0;
        for (Direction direction : Direction.values()) {
            int packed = LevelRenderer.getLightColor(bearing.getLevel(), bearing.getBlockPos().relative(direction));
            block = Math.max(block, LightTexture.block(packed));
            sky = Math.max(sky, LightTexture.sky(packed));
        }
        return LightTexture.pack(block, sky);
    }

    @Override
    public boolean shouldRenderOffScreen(WindmillBearingBlockEntity bearing) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    public AABB getRenderBoundingBox(WindmillBearingBlockEntity bearing) {
        return new AABB(bearing.getBlockPos()).inflate(WindmillBearingBlockEntity.MAX_RADIUS + 1);
    }
}
