package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.RappelAnchorBlockEntity;

public class RappelAnchorRenderer implements BlockEntityRenderer<RappelAnchorBlockEntity> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("block/rappel_anchor");

    public RappelAnchorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(RappelAnchorBlockEntity anchor, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (MarkerCube.isVisible()) {
            MarkerCube.render(poseStack, buffer, packedLight, TEXTURE);
        }
    }
}
