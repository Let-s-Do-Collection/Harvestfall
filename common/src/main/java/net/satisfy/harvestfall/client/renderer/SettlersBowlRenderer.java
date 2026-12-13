package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.SettlersBowlBlockEntity;

public class SettlersBowlRenderer implements BlockEntityRenderer<SettlersBowlBlockEntity> {
    private static final ResourceLocation INNER_TEXTURE = Harvestfall.identifier("block/bowl_inner");
    private static final float INNER_MIN = 4.0F / 16.0F;
    private static final float INNER_MAX = 12.0F / 16.0F;
    private static final float FLOOR = 1.2F / 16.0F;
    private static final float BRIM = 5.6F / 16.0F;

    public SettlersBowlRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SettlersBowlBlockEntity bowl, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        float wobble = bowl.getWobble(partialTick);
        renderIngredients(bowl, wobble, poseStack, buffers, light, overlay);
        float fill = bowl.getFill(partialTick);
        if (fill < 0.01F) {
            return;
        }
        float slosh = Mth.sin(wobble * 1.7F) * Math.min(1.0F, bowl.getWhiskSpeed()) * 0.25F / 16.0F;
        float height = FLOOR + fill * (BRIM - FLOOR) + slosh;
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(INNER_TEXTURE);
        VertexConsumer consumer = buffers.getBuffer(Sheets.cutoutBlockSheet());
        PoseStack.Pose pose = poseStack.last();
        float u0 = sprite.getU(INNER_MIN);
        float u1 = sprite.getU(INNER_MAX);
        float v0 = sprite.getV(INNER_MIN);
        float v1 = sprite.getV(INNER_MAX);
        vertex(consumer, pose, INNER_MIN, height, INNER_MIN, u0, v0, light, overlay);
        vertex(consumer, pose, INNER_MIN, height, INNER_MAX, u0, v1, light, overlay);
        vertex(consumer, pose, INNER_MAX, height, INNER_MAX, u1, v1, light, overlay);
        vertex(consumer, pose, INNER_MAX, height, INNER_MIN, u1, v0, light, overlay);
    }

    private void renderIngredients(SettlersBowlBlockEntity bowl, float wobble, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = bowl.getIngredient(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float angle = wobble + slot * Mth.HALF_PI;
            poseStack.pushPose();
            poseStack.translate(0.5F + Mth.cos(angle) * 0.13F, FLOOR + 0.5F / 16.0F + slot * 0.004F, 0.5F + Mth.sin(angle) * 0.13F);
            poseStack.mulPose(Axis.YP.rotation(-angle));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.3F, 0.3F, 0.3F);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, buffers, bowl.getLevel(), (int) bowl.getBlockPos().asLong() + slot);
            poseStack.popPose();
        }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light, int overlay) {
        consumer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
