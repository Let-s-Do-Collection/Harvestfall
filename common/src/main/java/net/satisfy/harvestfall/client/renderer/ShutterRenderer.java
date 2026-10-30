package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.ShutterBlock;
import net.satisfy.harvestfall.core.block.entity.ShutterBlockEntity;

public class ShutterRenderer implements BlockEntityRenderer<ShutterBlockEntity> {
    private static final float AXIS_INSET = 0.5F - 1.5F / 16.0F;

    public ShutterRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ShutterBlockEntity shutter, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = shutter.getBlockState();
        Direction facing = state.getValue(ShutterBlock.FACING);
        Direction wall = facing.getOpposite();
        Direction hinge = ShutterBlock.hingeSide(state);
        float pivotX = 0.5F + wall.getStepX() * AXIS_INSET + hinge.getStepX() * 0.5F;
        float pivotZ = 0.5F + wall.getStepZ() * AXIS_INSET + hinge.getStepZ() * 0.5F;
        float sign = Math.signum(-hinge.getStepZ() * facing.getStepX() + hinge.getStepX() * facing.getStepZ());
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.translate(pivotX, 0.0F, pivotZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(sign * shutter.getAngle(partialTick)));
        poseStack.translate(-pivotX, 0.0F, -pivotZ);
        ShadedModel.render(shutter.getLevel(), poseStack.last(), buffers.getBuffer(RenderType.cutout()), state, dispatcher.getBlockModel(state), light, overlay);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(ShutterBlockEntity shutter) {
        return true;
    }
}
