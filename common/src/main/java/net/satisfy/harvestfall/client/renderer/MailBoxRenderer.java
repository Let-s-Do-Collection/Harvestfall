package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.block.MailBoxModel;
import net.satisfy.harvestfall.core.block.MailBoxBlock;
import org.joml.Quaternionf;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;

public class MailBoxRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private final MailBoxModel<?> model;
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/mailbox.png");

    public MailBoxRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new MailBoxModel<>(context.bakeLayer(MailBoxModel.LAYER_LOCATION));
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = blockEntity.getBlockState();
        if (state.getValue(MailBoxBlock.HALF) != Half.BOTTOM) return;
        if (!state.hasProperty(MailBoxBlock.FACING)) return;

        Direction facing = state.getValue(MailBoxBlock.FACING);
        poseStack.pushPose();

        float angle = switch (facing) {
            case SOUTH -> 180;
            case WEST -> 270;
            case EAST -> 90;
            default -> 0;
        };
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        Quaternionf rotation = new Quaternionf().rotateY((float) Math.toRadians(angle));
        poseStack.translate(0.5D, -1.5D, -0.5D);
        poseStack.mulPose(rotation);

        long gameTime = (blockEntity.getLevel() != null) ? blockEntity.getLevel().getGameTime() : 0;
        float time = gameTime + partialTick;

        float amplitude1 = 0.1F;
        float frequency1 = 0.1F;
        float amplitude2 = 0.1F;
        float frequency2 = 0.1F;

        float rotationAngle1 = amplitude1 * Mth.sin(time * frequency1);
        float rotationAngle2 = amplitude2 * Mth.cos(time * frequency2);

        model.banner1.xRot = rotationAngle1;
        model.banner2.xRot = rotationAngle2;

        VertexConsumer vertex = bufferSource.getBuffer(model.renderType(TEXTURE));
        model.renderToBuffer(poseStack, vertex, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
