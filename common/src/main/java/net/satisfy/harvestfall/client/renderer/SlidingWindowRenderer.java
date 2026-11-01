package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WindowBlock;
import net.satisfy.harvestfall.core.block.entity.SlidingWindowBlockEntity;

public class SlidingWindowRenderer implements BlockEntityRenderer<SlidingWindowBlockEntity> {
    private static final float INSET = 1.0F / 16.0F;
    private static final float MIN_INSET = 0.002F;
    private final RandomSource random = RandomSource.create();

    public SlidingWindowRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SlidingWindowBlockEntity window, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = window.getBlockState();
        if (!(state.getBlock() instanceof WindowBlock) || !WindowBlock.isMoving(state) || window.getLevel() == null) {
            return;
        }
        float slide = window.getSlide(partialTick);
        boolean alongX = state.getValue(IronBarsBlock.EAST) || state.getValue(IronBarsBlock.WEST);
        boolean alongZ = state.getValue(IronBarsBlock.NORTH) || state.getValue(IronBarsBlock.SOUTH);
        float inset = MIN_INSET + (INSET - MIN_INSET) * Math.min(1.0F, slide * 6.0F);
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.translate(alongZ && !alongX ? inset : 0.0F, slide * WindowBlock.maxSlide(state), alongX ? inset : 0.0F);
        dispatcher.getModelRenderer().tesselateBlock(window.getLevel(), dispatcher.getBlockModel(state), state, window.getBlockPos(), poseStack, buffers.getBuffer(Sheets.cutoutBlockSheet()), true, this.random, state.getSeed(window.getBlockPos()), overlay);
        poseStack.popPose();
    }
}
