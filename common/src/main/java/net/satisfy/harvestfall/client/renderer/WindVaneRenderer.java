package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.client.ExtraModels;
import net.satisfy.harvestfall.core.block.entity.WindVaneBlockEntity;

public class WindVaneRenderer implements BlockEntityRenderer<WindVaneBlockEntity> {
    public WindVaneRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WindVaneBlockEntity vane, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = vane.getBlockState();
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(vane.getAngle(partialTick)));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), state, ExtraModels.get(ExtraModels.WIND_VANE_ARROW), 1.0F, 1.0F, 1.0F, light, overlay);
        poseStack.popPose();
    }
}
