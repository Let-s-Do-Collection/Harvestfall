package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.block.MailBoxModel;
import net.satisfy.harvestfall.core.block.MailBoxBlock;
import net.satisfy.harvestfall.core.block.entity.MailBoxBlockEntity;

public class MailBoxRenderer implements BlockEntityRenderer<MailBoxBlockEntity> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/mailbox.png");
    private static final float OPEN_ANGLE = 85.0F;
    private final MailBoxModel<?> model;
    private final ItemRenderer itemRenderer;

    public MailBoxRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new MailBoxModel<>(context.bakeLayer(MailBoxModel.LAYER_LOCATION));
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(MailBoxBlockEntity mailbox, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = mailbox.getBlockState();
        if (!state.hasProperty(MailBoxBlock.FACING) || state.getValue(MailBoxBlock.HALF) != Half.BOTTOM) {
            return;
        }
        Direction facing = state.getValue(MailBoxBlock.FACING);
        float angle = switch (facing) {
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            case EAST -> 90.0F;
            default -> 0.0F;
        };

        float time = (mailbox.getLevel() != null ? mailbox.getLevel().getGameTime() : 0L) + partialTick;
        float shake = mailbox.getShake(partialTick);
        float wobble = shake * Mth.sin(time * 1.9F);

        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.translate(0.5D, -1.5D, -0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.translate(0.0D, 1.5D, 0.0D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(wobble * 3.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(shake * Mth.cos(time * 1.3F) * 2.0F));
        poseStack.translate(0.0D, -1.5D, 0.0D);

        float flutter = shake * 0.6F * Mth.sin(time * 1.4F) + Mth.clamp(mailbox.getOpenVelocity() * 2.5F, -0.6F, 0.6F);
        model.bannerAnim.xRot = 0.1F * Mth.sin(time * 0.1F) + 0.04F * Mth.sin(time * 0.37F) + flutter;
        model.opening.xRot = mailbox.getOpenness(partialTick) * OPEN_ANGLE * Mth.DEG_TO_RAD;

        VertexConsumer vertex = bufferSource.getBuffer(model.renderType(TEXTURE));
        model.renderToBuffer(poseStack, vertex, packedLight, packedOverlay);
        poseStack.popPose();

        ItemStack item = mailbox.getItem();
        if (item.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        float hop = mailbox.getHop(partialTick);
        poseStack.translate(0.5D, 0.64D + hop * 0.12D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-angle));
        poseStack.mulPose(Axis.ZP.rotationDegrees(wobble * 3.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F + hop * 15.0F));
        poseStack.scale(0.45F, 0.45F, 0.45F);
        itemRenderer.renderStatic(item, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, bufferSource, mailbox.getLevel(), (int) mailbox.getBlockPos().asLong());
        poseStack.popPose();
    }
}
