package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.RappelTriggerBlock;
import net.satisfy.harvestfall.core.block.entity.RappelTriggerBlockEntity;

public class RappelTriggerRenderer implements BlockEntityRenderer<RappelTriggerBlockEntity> {
    private static final int AMBUSH_COLOR = 0xFF6060;
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("block/rappel_trigger");

    public RappelTriggerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(RappelTriggerBlockEntity trigger, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (MarkerCube.isVisible()) {
            MarkerCube.render(poseStack, buffer, packedLight, TEXTURE, trigger.getBlockState().getValue(RappelTriggerBlock.AMBUSH) ? AMBUSH_COLOR : 0xFFFFFF);
        }
    }
}
