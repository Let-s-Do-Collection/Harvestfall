package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class ShadedModel {
    private static final RandomSource RANDOM = RandomSource.create();
    private static final Direction[] SIDES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};

    private ShadedModel() {
    }

    public static void render(BlockAndTintGetter level, PoseStack.Pose pose, VertexConsumer consumer, BlockState state, BakedModel model, int light, int overlay) {
        for (Direction side : SIDES) {
            RANDOM.setSeed(42L);
            for (BakedQuad quad : model.getQuads(state, side, RANDOM)) {
                float shade = level.getShade(quad.getDirection(), quad.isShade());
                consumer.putBulkData(pose, quad, shade, shade, shade, 1.0F, light, overlay);
            }
        }
    }
}
