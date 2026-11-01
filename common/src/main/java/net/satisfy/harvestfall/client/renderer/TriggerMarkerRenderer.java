package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.harvestfall.Harvestfall;

public class TriggerMarkerRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private final ResourceLocation texture;

    private TriggerMarkerRenderer(String texture) {
        this.texture = Harvestfall.identifier("block/" + texture);
    }

    public static <T extends BlockEntity> BlockEntityRendererProvider<T> of(String texture) {
        return context -> new TriggerMarkerRenderer<>(texture);
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (MarkerCube.isVisible()) {
            MarkerCube.render(poseStack, buffer, packedLight, texture, 0xFFFFFF);
        }
    }
}
