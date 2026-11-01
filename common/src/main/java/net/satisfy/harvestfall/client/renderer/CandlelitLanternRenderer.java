package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.client.ExtraModels;
import net.satisfy.harvestfall.core.block.CandlelitLanternBlock;
import net.satisfy.harvestfall.core.block.entity.CandlelitLanternBlockEntity;

public class CandlelitLanternRenderer implements BlockEntityRenderer<CandlelitLanternBlockEntity> {
    private static final float SWAY_DEGREES = 3.5F;

    public CandlelitLanternRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CandlelitLanternBlockEntity lantern, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = lantern.getBlockState();
        if (!state.hasProperty(CandlelitLanternBlock.HANGING) || !state.getValue(CandlelitLanternBlock.HANGING) || lantern.getLevel() == null) {
            return;
        }
        BakedModel body = ExtraModels.get(state.getValue(CandlelitLanternBlock.LIT) ? ExtraModels.CANDLELIT_LANTERN_HANGING_LIT : ExtraModels.CANDLELIT_LANTERN_HANGING);
        float time = lantern.getLevel().getGameTime() + partialTick + lantern.getPhase();
        float swayX = Mth.sin(time * 0.05F) * SWAY_DEGREES + lantern.getAngleX(partialTick);
        float swayZ = Mth.sin(time * 0.037F + 1.3F) * SWAY_DEGREES * 0.6F + lantern.getAngleZ(partialTick);
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(swayX));
        poseStack.mulPose(Axis.ZP.rotationDegrees(swayZ));
        poseStack.translate(-0.5F, -1.0F, -0.5F);
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), state, body, 1.0F, 1.0F, 1.0F, light, overlay);
        poseStack.popPose();
    }
}
