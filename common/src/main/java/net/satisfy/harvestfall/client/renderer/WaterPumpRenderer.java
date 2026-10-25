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
import net.satisfy.harvestfall.core.block.WaterPumpBlock;
import net.satisfy.harvestfall.core.block.entity.WaterPumpBlockEntity;

public class WaterPumpRenderer implements BlockEntityRenderer<WaterPumpBlockEntity> {
    public WaterPumpRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WaterPumpBlockEntity pump, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState wheel = pump.getBlockState().setValue(WaterPumpBlock.WHEEL, true);
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        float recoil = pump.getRecoil(partialTick);
        poseStack.translate(0.5F, Math.max(0.0F, -recoil) * 0.03F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-pump.getAngle(partialTick) - recoil * 12.0F));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(RenderType.cutout()), wheel, dispatcher.getBlockModel(wheel), 1.0F, 1.0F, 1.0F, light, overlay);
        poseStack.popPose();
    }
}
