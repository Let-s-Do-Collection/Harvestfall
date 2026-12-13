package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.TransformerBlock;
import net.satisfy.harvestfall.core.block.entity.TransformerBlockEntity;

@Environment(EnvType.CLIENT)
public class TransformerRenderer implements BlockEntityRenderer<TransformerBlockEntity> {
    private static final ResourceLocation PARTS_TEXTURE = Harvestfall.identifier("block/transformer_parts");
    private static final float SHAKE = 0.25F / 16.0F;
    private static final float PURR_BUZZ = 0.12F / 16.0F;
    private static final float PURR_SQUASH = 0.02F;
    private static final float PUFF_HOP = 0.6F / 16.0F;
    private static final float PUFF_SQUASH = 0.06F;
    private static final float NEEDLE_REST = -50.0F;
    private static final float NEEDLE_SWING = 100.0F;

    public TransformerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TransformerBlockEntity transformer, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (transformer.getLevel() == null) {
            return;
        }
        BlockState state = transformer.getBlockState();
        long gameTime = transformer.getLevel().getGameTime();
        float time = gameTime + partialTick;

        poseStack.pushPose();
        float shake = transformer.getShake(partialTick) * SHAKE;
        poseStack.translate(Mth.sin(time * 2.9F) * shake + transformer.getJoltX(partialTick) * SHAKE, Math.abs(Mth.sin(time * 4.3F)) * shake * 0.5F, Mth.cos(time * 3.7F) * shake + transformer.getJoltZ(partialTick) * SHAKE);
        float purr = Mth.clamp(transformer.getShake(partialTick) * 2.0F, 0.0F, 1.0F);
        if (purr > 0.01F && !state.getValue(TransformerBlock.BROKEN)) {
            float buzz = Mth.sin(time * 9.0F) * PURR_BUZZ * purr;
            float squash = Mth.sin(time * 0.9F) * PURR_SQUASH * purr;
            poseStack.translate(buzz, 0.0F, -buzz);
            poseStack.translate(0.5F, 0.0F, 0.5F);
            poseStack.scale(1.0F - squash * 0.5F, 1.0F + squash, 1.0F - squash * 0.5F);
            poseStack.translate(-0.5F, 0.0F, -0.5F);
        }
        float puff = transformer.getPuff(partialTick);
        if (puff > 0.01F) {
            float hop = puff * (1.0F - puff) * 4.0F;
            poseStack.translate(0.0F, hop * PUFF_HOP, 0.0F);
            poseStack.translate(0.5F, 0.0F, 0.5F);
            poseStack.scale(1.0F + puff * PUFF_SQUASH, 1.0F - puff * PUFF_SQUASH * 1.5F + hop * PUFF_SQUASH * 2.0F, 1.0F + puff * PUFF_SQUASH);
            poseStack.translate(-0.5F, 0.0F, -0.5F);
        }
        float danger = transformer.getDanger(partialTick);
        if (danger > 0.01F) {
            float beat = transformer.getHeartbeat(partialTick) % 1.0F;
            float thump = bump(beat, 0.0F) + 0.6F * bump(beat, 0.22F) + bump(beat, 1.0F);
            float scale = 1.0F + 0.07F * danger * thump;
            poseStack.translate(0.5F, 0.0F, 0.5F);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5F, 0.0F, -0.5F);
        }
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        int tint = state.getValue(TransformerBlock.COLOR).tint();
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()), state, dispatcher.getBlockModel(state), FastColor.ARGB32.red(tint) / 255.0F, FastColor.ARGB32.green(tint) / 255.0F, FastColor.ARGB32.blue(tint) / 255.0F, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(TransformerBlock.FACING).toYRot()));
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        poseStack.translate(8.5D / 16.0D, 6.5D / 16.0D, 1.94D / 16.0D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(NEEDLE_REST + NEEDLE_SWING * transformer.getNeedle(partialTick)));
        renderNeedle(poseStack, buffer, packedLight);
        poseStack.popPose();
    }

    private static float bump(float value, float center) {
        float d = (value - center) / 0.06F;
        return (float) Math.exp(-d * d);
    }

    private static void renderNeedle(PoseStack poseStack, MultiBufferSource buffer, int light) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(PARTS_TEXTURE);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        PoseStack.Pose pose = poseStack.last();
        float half = 0.5F / 16.0F;
        float length = 3.5F / 16.0F;
        float u0 = sprite.getU(13.0F / 16.0F);
        float u1 = sprite.getU(14.0F / 16.0F);
        float v0 = sprite.getV(6.0F / 16.0F);
        float v1 = sprite.getV(9.5F / 16.0F);
        vertex(consumer, pose, half, 0.0F, u0, v1, light);
        vertex(consumer, pose, -half, 0.0F, u1, v1, light);
        vertex(consumer, pose, -half, length, u1, v0, light);
        vertex(consumer, pose, half, length, u0, v0, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v, int light) {
        consumer.addVertex(pose, x, y, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, -1.0F);
    }
}
