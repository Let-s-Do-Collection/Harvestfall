package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.block.SlidingBarnDoorModel;
import net.satisfy.harvestfall.core.block.SlidingBarnDoorBlock;
import net.satisfy.harvestfall.core.block.entity.SlidingBarnDoorBlockEntity;
import org.joml.Vector3f;

public class SlidingBarnDoorRenderer implements BlockEntityRenderer<SlidingBarnDoorBlockEntity> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/sliding_barn_door.png");
    private static final float SLIDE = 26.0F / 16.0F;
    private final SlidingBarnDoorModel model;

    public SlidingBarnDoorRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new SlidingBarnDoorModel(context.bakeLayer(SlidingBarnDoorModel.LAYER_LOCATION));
    }

    @Override
    public void render(SlidingBarnDoorBlockEntity door, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = door.getBlockState();
        Direction facing = state.getValue(SlidingBarnDoorBlock.FACING);
        boolean right = state.getValue(SlidingBarnDoorBlock.HINGE) == SlidingBarnDoorBlock.HingeSide.RIGHT;
        poseStack.pushPose();
        if (right) {
            switch (facing) {
                case EAST -> poseStack.translate(1.375, 1.5, 1.5);
                case WEST -> poseStack.translate(-0.375, 1.5, -0.5);
                case NORTH -> poseStack.translate(1.5, 1.5, -0.375);
                default -> poseStack.translate(-0.5, 1.5, 1.375);
            }
        } else {
            switch (facing) {
                case EAST -> poseStack.translate(1.375, 1.5, 0.5);
                case WEST -> poseStack.translate(-0.375, 1.5, 0.5);
                case NORTH -> poseStack.translate(0.5, 1.5, -0.375);
                default -> poseStack.translate(0.5, 1.5, 1.375);
            }
        }
        float distance = door.getProgress(partialTick) * SLIDE;
        Direction lateral = SlidingBarnDoorBlock.lateral(facing, state.getValue(SlidingBarnDoorBlock.HINGE));
        float forward = distance / 16.0F;
        poseStack.translate(lateral.getStepX() * distance + facing.getStepX() * forward, 0.0, lateral.getStepZ() * distance + facing.getStepZ() * forward);
        poseStack.mulPose(Axis.YN.rotationDegrees(facing.toYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        if (right) {
            poseStack.translate(1.0, 0.0, 0.0);
            poseStack.scale(-1.0F, 1.0F, 1.0F);
        }
        float swing = door.getSwing(partialTick);
        if (swing != 0.0F) {
            Vector3f modelX = poseStack.last().normal().transform(new Vector3f(1.0F, 0.0F, 0.0F));
            float side = Math.signum(modelX.x() * lateral.getStepX() + modelX.z() * lateral.getStepZ());
            poseStack.translate(0.5F, -1.5F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(-side * swing));
            poseStack.translate(-0.5F, 1.5F, 0.0F);
        }
        model.renderToBuffer(poseStack, buffers.getBuffer(model.renderType(TEXTURE)), light, overlay, -1);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SlidingBarnDoorBlockEntity door) {
        return true;
    }
}
