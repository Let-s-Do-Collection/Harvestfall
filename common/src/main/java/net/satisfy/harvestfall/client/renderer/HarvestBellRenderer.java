package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.block.HarvestBellModel;
import net.satisfy.harvestfall.core.block.entity.HarvestBellBlockEntity;

public class HarvestBellRenderer implements BlockEntityRenderer<HarvestBellBlockEntity> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/harvest_bell.png");
    private final HarvestBellModel model;

    public HarvestBellRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new HarvestBellModel(context.bakeLayer(HarvestBellModel.LAYER_LOCATION));
    }

    @Override
    public void render(HarvestBellBlockEntity bell, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(bell.getAngleX(partialTick)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(bell.getAngleZ(partialTick)));
        poseStack.mulPose(Axis.YP.rotationDegrees(bell.getTwist(partialTick)));
        poseStack.translate(0.0F, 0.5F, 0.0F);
        poseStack.scale(1.0F, -1.0F, -1.0F);
        model.renderToBuffer(poseStack, buffers.getBuffer(model.renderType(TEXTURE)), light, overlay);
        poseStack.popPose();
    }
}
