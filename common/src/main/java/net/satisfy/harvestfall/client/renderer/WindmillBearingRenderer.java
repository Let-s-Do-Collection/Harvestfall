package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.client.sound.WindmillSoundInstance;
import net.satisfy.harvestfall.core.block.WindmillSailBlock;
import net.satisfy.harvestfall.core.block.entity.WindmillBearingBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public class WindmillBearingRenderer implements BlockEntityRenderer<WindmillBearingBlockEntity> {
    public WindmillBearingRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WindmillBearingBlockEntity bearing, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = bearing.getFacing();
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        BlockState bearingState = bearing.getBlockState();
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        if (bearing.isRunning() && bearing.getLevel() != null) {
            float time = bearing.getLevel().getGameTime() + partialTick;
            float strength = Mth.clamp((bearing.getSpeed() - 1.5F) / 4.5F, 0.0F, 1.0F);
            float wobble = strength * (Mth.sin(time * 0.9F) + 0.5F * Mth.sin(time * 2.3F + 1.1F)) * 0.6F;
            poseStack.mulPose((facing.getAxis().isHorizontal() ? Axis.YP : Axis.XP).rotationDegrees(wobble));
        }
        poseStack.mulPose(WindmillBearingBlockEntity.rotation(facing, bearing.getAngle(partialTick)));
        poseStack.pushPose();
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(RenderType.solid()), bearingState, dispatcher.getBlockModel(bearingState), 1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        if (!bearing.isRunning() || bearing.getSails().isEmpty()) {
            poseStack.popPose();
            return;
        }
        WindmillSoundInstance.ensurePlaying(bearing);
        BlockState sail = ObjectRegistry.WINDMILL_SAIL.get().defaultBlockState().setValue(WindmillSailBlock.FACING, facing);
        BakedModel model = dispatcher.getBlockModel(sail);
        for (BlockPos offset : bearing.getSails()) {
            poseStack.pushPose();
            poseStack.translate(offset.getX() - 0.5F, offset.getY() - 0.5F, offset.getZ() - 0.5F);
            int sailLight = bearing.getLevel() == null ? light : LevelRenderer.getLightColor(bearing.getLevel(), bearing.getBlockPos().offset(offset));
            dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(RenderType.cutout()), sail, model, 1.0F, 1.0F, 1.0F, sailLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(WindmillBearingBlockEntity bearing) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    public AABB getRenderBoundingBox(WindmillBearingBlockEntity bearing) {
        return new AABB(bearing.getBlockPos()).inflate(WindmillBearingBlockEntity.MAX_RADIUS + 1);
    }
}
