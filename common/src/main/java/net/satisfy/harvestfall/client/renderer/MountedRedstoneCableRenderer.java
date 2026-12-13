package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.MountedRedstoneCableBlock;
import net.satisfy.harvestfall.core.block.entity.MountedRedstoneCableBlockEntity;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.Map;

public class MountedRedstoneCableRenderer implements BlockEntityRenderer<MountedRedstoneCableBlockEntity> {
    private static final ResourceLocation DOT_TEXTURE = Harvestfall.identifier("block/redstone_cable_dot");
    private static final ResourceLocation LINE0_TEXTURE = Harvestfall.identifier("block/redstone_cable_line0");
    private static final ResourceLocation LINE1_TEXTURE = Harvestfall.identifier("block/redstone_cable_line1");
    private static final float ARM_HEIGHT = 0.25F / 16.0F;
    private static final float DOT_HEIGHT = 0.3F / 16.0F;
    private static final float MIN = 5.0F / 16.0F;
    private static final float MAX = 11.0F / 16.0F;
    private static final float MID = 0.5F;
    private static final float HOUSING_REACH = 3.0F / 16.0F;
    private static final Map<Direction, Direction[]> PLANES = new EnumMap<>(Direction.class);

    static {
        PLANES.put(Direction.DOWN, new Direction[]{Direction.NORTH, Direction.EAST});
        PLANES.put(Direction.UP, new Direction[]{Direction.SOUTH, Direction.EAST});
        PLANES.put(Direction.SOUTH, new Direction[]{Direction.DOWN, Direction.EAST});
        PLANES.put(Direction.WEST, new Direction[]{Direction.DOWN, Direction.SOUTH});
        PLANES.put(Direction.NORTH, new Direction[]{Direction.DOWN, Direction.WEST});
        PLANES.put(Direction.EAST, new Direction[]{Direction.DOWN, Direction.NORTH});
    }

    public MountedRedstoneCableRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MountedRedstoneCableBlockEntity cable, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = cable.getLevel();
        if (level == null) {
            return;
        }
        BlockPos pos = cable.getBlockPos();
        BlockState state = cable.getBlockState();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        TextureAtlasSprite dot = sprite(DOT_TEXTURE);
        TextureAtlasSprite line0 = sprite(LINE0_TEXTURE);
        TextureAtlasSprite line1 = sprite(LINE1_TEXTURE);
        PoseStack.Pose pose = poseStack.last();
        for (Direction side : Direction.values()) {
            if (!MountedRedstoneCableBlock.hasFace(state, side)) {
                continue;
            }
            Direction north = PLANES.get(side)[0];
            Direction east = PLANES.get(side)[1];
            boolean n = MountedRedstoneCableBlock.connects(level, pos, state, side, north);
            boolean s = MountedRedstoneCableBlock.connects(level, pos, state, side, north.getOpposite());
            boolean e = MountedRedstoneCableBlock.connects(level, pos, state, side, east);
            boolean w = MountedRedstoneCableBlock.connects(level, pos, state, side, east.getOpposite());
            Face face = new Face(side, north, east);
            if (n) {
                face.quad(pose, consumer, line0, MIN, 0.0F, MAX, MID, ARM_HEIGHT, false, packedLight);
            }
            if (s) {
                face.quad(pose, consumer, line0, MIN, MID, MAX, 1.0F, ARM_HEIGHT, false, packedLight);
            }
            if (e) {
                face.quad(pose, consumer, line1, MID, MIN, 1.0F, MAX, ARM_HEIGHT, true, packedLight);
            }
            if (w) {
                face.quad(pose, consumer, line1, 0.0F, MIN, MID, MAX, ARM_HEIGHT, true, packedLight);
            }
            if (n && MountedRedstoneCableBlock.reachesHousing(level, pos, side, north)) {
                face.quad(pose, consumer, line0, MIN, -HOUSING_REACH, MAX, 0.0F, ARM_HEIGHT, false, 0.0F, 1.0F, packedLight);
            }
            if (s && MountedRedstoneCableBlock.reachesHousing(level, pos, side, north.getOpposite())) {
                face.quad(pose, consumer, line0, MIN, 1.0F, MAX, 1.0F + HOUSING_REACH, ARM_HEIGHT, false, 0.0F, -1.0F, packedLight);
            }
            if (e && MountedRedstoneCableBlock.reachesHousing(level, pos, side, east)) {
                face.quad(pose, consumer, line1, 1.0F, MIN, 1.0F + HOUSING_REACH, MAX, ARM_HEIGHT, true, -1.0F, 0.0F, packedLight);
            }
            if (w && MountedRedstoneCableBlock.reachesHousing(level, pos, side, east.getOpposite())) {
                face.quad(pose, consumer, line1, -HOUSING_REACH, MIN, 0.0F, MAX, ARM_HEIGHT, true, 1.0F, 0.0F, packedLight);
            }
            boolean straight = (n && s && !e && !w) || (e && w && !n && !s);
            if (!straight) {
                face.quad(pose, consumer, dot, MIN, MIN, MAX, MAX, DOT_HEIGHT, false, packedLight);
            }
        }
    }

    private static TextureAtlasSprite sprite(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
    }

    private record Face(Direction side, Direction north, Direction east) {
        private Vector3f point(float x, float z, float height) {
            float offsetSide = MID - height;
            float offsetNorth = MID - z;
            float offsetEast = x - MID;
            return new Vector3f(
                    MID + side.getStepX() * offsetSide + north.getStepX() * offsetNorth + east.getStepX() * offsetEast,
                    MID + side.getStepY() * offsetSide + north.getStepY() * offsetNorth + east.getStepY() * offsetEast,
                    MID + side.getStepZ() * offsetSide + north.getStepZ() * offsetNorth + east.getStepZ() * offsetEast);
        }

        private void quad(PoseStack.Pose pose, VertexConsumer consumer, TextureAtlasSprite sprite, float x0, float z0, float x1, float z1, float height, boolean rotated, int light) {
            quad(pose, consumer, sprite, x0, z0, x1, z1, height, rotated, 0.0F, 0.0F, light);
        }

        private void quad(PoseStack.Pose pose, VertexConsumer consumer, TextureAtlasSprite sprite, float x0, float z0, float x1, float z1, float height, boolean rotated, float shiftX, float shiftZ, int light) {
            float[][] corners = {{x0, z0}, {x0, z1}, {x1, z1}, {x1, z0}};
            Direction normal = side.getOpposite();
            for (float[] corner : corners) {
                Vector3f point = point(corner[0], corner[1], height);
                float u = rotated ? corner[1] + shiftZ : corner[0] + shiftX;
                float v = rotated ? corner[0] + shiftX : corner[1] + shiftZ;
                consumer.addVertex(pose, point.x(), point.y(), point.z())
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(sprite.getU(u), sprite.getV(v))
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(pose, normal.getStepX(), normal.getStepY(), normal.getStepZ());
            }
        }
    }
}
