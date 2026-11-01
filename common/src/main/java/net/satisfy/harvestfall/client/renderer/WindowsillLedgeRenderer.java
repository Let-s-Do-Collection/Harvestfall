package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.satisfy.harvestfall.client.ExtraModels;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.satisfy.harvestfall.core.block.WindowsillLedgeBlock;
import net.satisfy.harvestfall.core.block.entity.WindowsillLedgeBlockEntity;

public class WindowsillLedgeRenderer implements BlockEntityRenderer<WindowsillLedgeBlockEntity> {
    private static final float LEFT_X = 12.0F / 16.0F;
    private static final float RIGHT_X = 4.0F / 16.0F;
    private static final float POT_Z = 11.0F / 16.0F;
    private static final float SOIL_TOP = 21.0F / 16.0F;
    private static final float POT_BASE = 16.0F / 16.0F;
    private static final float SCALE = 0.75F;

    public WindowsillLedgeRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WindowsillLedgeBlockEntity ledge, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = ledge.getBlockState();
        if (ledge.getLevel() == null || !(state.getBlock() instanceof WindowsillLedgeBlock)) {
            return;
        }
        boolean top = state.getValue(WindowsillLedgeBlock.HALF) == Half.TOP;
        int plantLight = top ? LevelRenderer.getLightColor(ledge.getLevel(), ledge.getBlockPos().above()) : light;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.getValue(WindowsillLedgeBlock.FACING).getOpposite().toYRot()));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        if (state.getValue(WindowsillLedgeBlock.LEFT_POT)) {
            renderPot(ledge, true, LEFT_X, top, state, poseStack, buffers, plantLight, overlay, partialTick);
        }
        if (state.getValue(WindowsillLedgeBlock.RIGHT_POT)) {
            renderPot(ledge, false, RIGHT_X, top, state, poseStack, buffers, plantLight, overlay, partialTick);
        }
        poseStack.popPose();
    }

    private static void renderPot(WindowsillLedgeBlockEntity ledge, boolean left, float x, boolean top, BlockState state, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, float partialTick) {
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        float wobble = ledge.getWobble(left, partialTick);
        poseStack.pushPose();
        if (!top) {
            poseStack.translate(0.0F, -14.0F / 16.0F, 0.0F);
        }
        poseStack.translate(x, POT_BASE, POT_Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(-wobble));
        poseStack.mulPose(Axis.ZP.rotationDegrees(wobble * (left ? 0.4F : -0.4F)));
        poseStack.translate(-x, -POT_BASE, -POT_Z);
        BakedModel model = ExtraModels.get(left ? ExtraModels.WINDOWSILL_POT_LEFT : ExtraModels.WINDOWSILL_POT_RIGHT);
        ShadedModel.render(ledge.getLevel(), poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), state, model, light, overlay);
        renderPlant(ledge, ledge.getPlant(left), x, poseStack, buffers, light, overlay);
        poseStack.popPose();
    }

    private static void renderPlant(WindowsillLedgeBlockEntity ledge, ItemStack stack, float x, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        BlockState plant = blockItem.getBlock().defaultBlockState();
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.translate(x, SOIL_TOP, POT_Z);
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        ShadedModel.render(ledge.getLevel(), poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), plant, dispatcher.getBlockModel(plant), light, overlay);
        poseStack.popPose();
    }
}
