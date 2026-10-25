package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.HarvestBellBlock;
import net.satisfy.harvestfall.core.block.entity.HarvestBellBlockEntity;

public class HarvestBellRenderer implements BlockEntityRenderer<HarvestBellBlockEntity> {
    public HarvestBellRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(HarvestBellBlockEntity bell, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = bell.getBlockState();
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.getValue(HarvestBellBlock.FACING).toYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(bell.getSwingAngle(partialTick)));
        poseStack.mulPose(Axis.YP.rotationDegrees(state.getValue(HarvestBellBlock.FACING).toYRot()));
        poseStack.translate(-0.5F, -1.0F, -0.5F);
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(RenderType.cutout()), state, dispatcher.getBlockModel(state), 1.0F, 1.0F, 1.0F, light, overlay);
        poseStack.popPose();
    }
}
