package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.WaterTankBlock;
import net.satisfy.harvestfall.core.block.entity.WaterTankBlockEntity;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class WaterTankRenderer implements BlockEntityRenderer<WaterTankBlockEntity> {
    private static final ResourceLocation WINDOW_TEXTURE = Harvestfall.identifier("block/water_tank_window");
    private static final ResourceLocation WINDOW_CONNECTED_TEXTURE = Harvestfall.identifier("block/water_tank_window_connected");
    private static final float INSET = 1.0F;
    private static final float WINDOW_MIN = 4.0F;
    private static final float WINDOW_MAX = 12.0F;
    private static final float INNER_SHADE = 0.55F;
    private static final float WATER_ALPHA = 0.8F;
    private static final int STRIDE = 8;
    private final RandomSource random = RandomSource.create();
    private final Map<WaterTankBlockEntity, View> views = new WeakHashMap<>();

    public WaterTankRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WaterTankBlockEntity tank, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Level level = tank.getLevel();
        BlockState state = tank.getBlockState();
        if (level == null || !WaterTankBlock.isWindowed(state)) {
            return;
        }
        BlockPos pos = tank.getBlockPos();
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer solid = buffers.getBuffer(Sheets.cutoutBlockSheet());
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        TextureAtlasSprite wall = model.getParticleIcon();
        View view = view(tank, level);
        int inner = view.light();

        for (Direction direction : Direction.values()) {
            if (!Block.shouldRenderFace(state, level, pos, direction, pos.relative(direction))) {
                continue;
            }
            int faceLight = LevelRenderer.getLightColor(level, pos.relative(direction));
            float shade = level.getShade(direction, true);
            random.setSeed(42L);
            List<BakedQuad> quads = model.getQuads(state, direction, random);
            if (WaterTankBlock.hasGlass(state, direction)) {
                for (BakedQuad quad : quads) {
                    renderWindowWall(pose, solid, quad, direction, windowBottom(level, pos, direction), windowTop(level, pos, direction), shade, faceLight);
                }
            } else {
                for (BakedQuad quad : quads) {
                    solid.putBulkData(pose, quad, shade, shade, shade, 1.0F, faceLight, overlay);
                }
            }
        }

        float[] insets = new float[6];
        for (Direction direction : Direction.values()) {
            insets[direction.get3DDataValue()] = WaterTankBlock.isWindowed(level.getBlockState(pos.relative(direction))) ? 0.0F : INSET;
        }
        float x0 = insets[Direction.WEST.get3DDataValue()], x1 = 16.0F - insets[Direction.EAST.get3DDataValue()];
        float y0 = insets[Direction.DOWN.get3DDataValue()], y1 = 16.0F - insets[Direction.UP.get3DDataValue()];
        float z0 = insets[Direction.NORTH.get3DDataValue()], z1 = 16.0F - insets[Direction.SOUTH.get3DDataValue()];

        float wu0 = wall.getU(8.0F / 16.0F), wu1 = wall.getU(12.0F / 16.0F);
        float wv0 = wall.getV(4.0F / 16.0F), wv1 = wall.getV(8.0F / 16.0F);
        for (Direction direction : Direction.values()) {
            if (insets[direction.get3DDataValue()] > 0.0F) {
                float s = level.getShade(direction.getOpposite(), true) * INNER_SHADE;
                boxFace(pose, solid, direction, x0, y0, z0, x1, y1, z1, true, wu0, wv0, wu1, wv1, s, s, s, 1.0F, inner);
            }
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (WaterTankBlock.hasGlass(state, direction) && Block.shouldRenderFace(state, level, pos, direction, pos.relative(direction))) {
                renderReveal(pose, solid, direction, windowBottom(level, pos, direction), windowTop(level, pos, direction), wu0, wv0, wu1, wv1, inner);
                renderFrame(pose, solid, direction, windowBottom(level, pos, direction), windowTop(level, pos, direction), LevelRenderer.getLightColor(level, pos.relative(direction)), level.getShade(direction, true));
            }
        }

        float fill = view.fill();
        if (fill <= 0.0F) {
            return;
        }
        boolean covered = fill >= 1.0F && insets[Direction.UP.get3DDataValue()] == 0.0F
                && level.getBlockEntity(pos.above()) instanceof WaterTankBlockEntity above && above.getWater() > 0;
        float surface = y0 + (y1 - y0) * Math.min(fill, 1.0F);
        TextureAtlasSprite still = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getBlockModel(Blocks.WATER.defaultBlockState()).getParticleIcon();
        int color = BiomeColors.getAverageWaterColor(level, pos);
        float r = (color >> 16 & 0xFF) / 255.0F, g = (color >> 8 & 0xFF) / 255.0F, b = (color & 0xFF) / 255.0F;
        VertexConsumer translucent = buffers.getBuffer(RenderType.translucentMovingBlock());
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN || (direction == Direction.UP ? covered : insets[direction.get3DDataValue()] == 0.0F)) {
                continue;
            }
            float s = level.getShade(direction, true);
            float height = direction.getAxis().isHorizontal() ? (surface - y0) / 16.0F : 1.0F;
            boxFace(pose, translucent, direction, x0, y0, z0, x1, surface, z1, false, still.getU(0.0F), still.getV(1.0F - height), still.getU(1.0F), still.getV(1.0F), r * s, g * s, b * s, WATER_ALPHA, inner);
        }
    }

    private static boolean windowTop(Level level, BlockPos pos, Direction direction) {
        return WaterTankBlock.hasGlass(level.getBlockState(pos.above()), direction);
    }

    private static boolean windowBottom(Level level, BlockPos pos, Direction direction) {
        return WaterTankBlock.hasGlass(level.getBlockState(pos.below()), direction);
    }

    private static float windowLow(boolean down) {
        return down ? 0.0F : WINDOW_MIN;
    }

    private static float windowHigh(boolean up) {
        return up ? 16.0F : WINDOW_MAX;
    }

    private View view(WaterTankBlockEntity tank, Level level) {
        long tick = level.getGameTime();
        View view = views.get(tank);
        if (view != null && view.tick() == tick) {
            return view;
        }
        WaterTankBlockEntity.Group group = WaterTankBlockEntity.group(level, tank.getBlockPos());
        int block = 0, sky = 0;
        for (WaterTankBlockEntity member : group.tanks()) {
            BlockState state = member.getBlockState();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (WaterTankBlock.hasGlass(state, direction)) {
                    int packed = LevelRenderer.getLightColor(level, member.getBlockPos().relative(direction));
                    block = Math.max(block, LightTexture.block(packed));
                    sky = Math.max(sky, LightTexture.sky(packed));
                }
            }
        }
        view = new View(tick, group.layerFill(tank.getBlockPos().getY()), LightTexture.pack(block, sky));
        views.put(tank, view);
        return view;
    }

    private static void renderWindowWall(PoseStack.Pose pose, VertexConsumer consumer, BakedQuad quad, Direction direction, boolean down, boolean up, float shade, int light) {
        int[] data = quad.getVertices();
        float[] bl = null, br = null, tl = null;
        for (int i = 0; i < 4; i++) {
            int o = i * STRIDE;
            float[] ab = toFace(direction, Float.intBitsToFloat(data[o]) * 16.0F, Float.intBitsToFloat(data[o + 1]) * 16.0F, Float.intBitsToFloat(data[o + 2]) * 16.0F);
            float[] uv = {Float.intBitsToFloat(data[o + 4]), Float.intBitsToFloat(data[o + 5])};
            boolean right = ab[0] > 8.0F, top = ab[1] > 8.0F;
            if (!right && !top) {
                bl = uv;
            } else if (right && !top) {
                br = uv;
            } else if (!right) {
                tl = uv;
            }
        }
        if (bl == null || br == null || tl == null) {
            return;
        }
        float low = windowLow(down), high = windowHigh(up);
        wallRect(pose, consumer, direction, 0.0F, 0.0F, WINDOW_MIN, 16.0F, bl, br, tl, shade, light);
        wallRect(pose, consumer, direction, WINDOW_MAX, 0.0F, 16.0F, 16.0F, bl, br, tl, shade, light);
        if (high < 16.0F) {
            wallRect(pose, consumer, direction, WINDOW_MIN, high, WINDOW_MAX, 16.0F, bl, br, tl, shade, light);
        }
        if (low > 0.0F) {
            wallRect(pose, consumer, direction, WINDOW_MIN, 0.0F, WINDOW_MAX, low, bl, br, tl, shade, light);
        }
    }

    private static void wallRect(PoseStack.Pose pose, VertexConsumer consumer, Direction direction, float a0, float b0, float a1, float b1, float[] bl, float[] br, float[] tl, float shade, int light) {
        float[][] corners = {{a0, b1}, {a0, b0}, {a1, b0}, {a1, b1}};
        float[][] points = new float[4][];
        float[][] uvs = new float[4][];
        for (int i = 0; i < 4; i++) {
            float a = corners[i][0] / 16.0F, b = corners[i][1] / 16.0F;
            points[i] = toBlock(direction, corners[i][0], corners[i][1], 0.0F);
            uvs[i] = new float[]{bl[0] + (br[0] - bl[0]) * a + (tl[0] - bl[0]) * b, bl[1] + (br[1] - bl[1]) * a + (tl[1] - bl[1]) * b};
        }
        quad(pose, consumer, points, uvs, direction.getStepX(), direction.getStepY(), direction.getStepZ(), shade, shade, shade, 1.0F, light);
    }

    private static void renderReveal(PoseStack.Pose pose, VertexConsumer consumer, Direction direction, boolean down, boolean up, float u0, float v0, float u1, float v1, int light) {
        float low = windowLow(down), high = windowHigh(up);
        float s = INNER_SHADE;
        float[][] uvs = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
        float[] left = axis(direction, 1, 0), right = axis(direction, -1, 0);
        quad(pose, consumer, new float[][]{toBlock(direction, WINDOW_MIN, high, 0.0F), toBlock(direction, WINDOW_MIN, low, 0.0F), toBlock(direction, WINDOW_MIN, low, INSET), toBlock(direction, WINDOW_MIN, high, INSET)}, uvs, left[0], left[1], left[2], s, s, s, 1.0F, light);
        quad(pose, consumer, new float[][]{toBlock(direction, WINDOW_MAX, high, INSET), toBlock(direction, WINDOW_MAX, low, INSET), toBlock(direction, WINDOW_MAX, low, 0.0F), toBlock(direction, WINDOW_MAX, high, 0.0F)}, uvs, right[0], right[1], right[2], s, s, s, 1.0F, light);
        if (!up) {
            quad(pose, consumer, new float[][]{toBlock(direction, WINDOW_MIN, high, 0.0F), toBlock(direction, WINDOW_MIN, high, INSET), toBlock(direction, WINDOW_MAX, high, INSET), toBlock(direction, WINDOW_MAX, high, 0.0F)}, uvs, 0.0F, -1.0F, 0.0F, s, s, s, 1.0F, light);
        }
        if (!down) {
            quad(pose, consumer, new float[][]{toBlock(direction, WINDOW_MIN, low, INSET), toBlock(direction, WINDOW_MIN, low, 0.0F), toBlock(direction, WINDOW_MAX, low, 0.0F), toBlock(direction, WINDOW_MAX, low, INSET)}, uvs, 0.0F, 1.0F, 0.0F, s, s, s, 1.0F, light);
        }
    }

    private static void renderFrame(PoseStack.Pose pose, VertexConsumer consumer, Direction direction, boolean down, boolean up, int light, float shade) {
        TextureAtlasSprite single = sprite(WINDOW_TEXTURE);
        TextureAtlasSprite connected = sprite(WINDOW_CONNECTED_TEXTURE);
        if (!down && !up) {
            frameRect(pose, consumer, direction, WINDOW_MIN, WINDOW_MAX, single, WINDOW_MIN, WINDOW_MIN, WINDOW_MAX, WINDOW_MAX, shade, light);
            return;
        }
        if (down && up) {
            frameRect(pose, consumer, direction, 0.0F, 16.0F, connected, 8.0F, 0.0F, 16.0F, 16.0F, shade, light);
            return;
        }
        if (down) {
            frameRect(pose, consumer, direction, WINDOW_MIN, WINDOW_MAX, connected, 0.0F, 0.0F, 8.0F, 8.0F, shade, light);
            frameRect(pose, consumer, direction, 0.0F, WINDOW_MIN, connected, 8.0F, 16.0F - WINDOW_MIN, 16.0F, 16.0F, shade, light);
        } else {
            frameRect(pose, consumer, direction, WINDOW_MIN, WINDOW_MAX, connected, 0.0F, 8.0F, 8.0F, 16.0F, shade, light);
            frameRect(pose, consumer, direction, WINDOW_MAX, 16.0F, connected, 8.0F, 0.0F, 16.0F, 16.0F - WINDOW_MAX, shade, light);
        }
    }

    private static void frameRect(PoseStack.Pose pose, VertexConsumer consumer, Direction direction, float b0, float b1, TextureAtlasSprite sprite, float u0, float v0, float u1, float v1, float shade, int light) {
        float[][] points = {toBlock(direction, WINDOW_MIN, b1, 0.0F), toBlock(direction, WINDOW_MIN, b0, 0.0F), toBlock(direction, WINDOW_MAX, b0, 0.0F), toBlock(direction, WINDOW_MAX, b1, 0.0F)};
        float su0 = sprite.getU(u0 / 16.0F), su1 = sprite.getU(u1 / 16.0F), sv0 = sprite.getV(v0 / 16.0F), sv1 = sprite.getV(v1 / 16.0F);
        float[][] uvs = {{su0, sv0}, {su0, sv1}, {su1, sv1}, {su1, sv0}};
        quad(pose, consumer, points, uvs, direction.getStepX(), direction.getStepY(), direction.getStepZ(), shade, shade, shade, 1.0F, light);
    }

    private static TextureAtlasSprite sprite(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
    }

    private static float[] axis(Direction direction, int a, int b) {
        float[] origin = toBlock(direction, 0.0F, 0.0F, 0.0F);
        float[] step = toBlock(direction, a, b, 0.0F);
        return new float[]{(step[0] - origin[0]) * 16.0F, (step[1] - origin[1]) * 16.0F, (step[2] - origin[2]) * 16.0F};
    }

    private static float[] toBlock(Direction direction, float a, float b, float d) {
        float x, y, z;
        switch (direction) {
            case SOUTH -> { x = a; y = b; z = 16.0F - d; }
            case WEST -> { x = d; y = b; z = a; }
            case EAST -> { x = 16.0F - d; y = b; z = 16.0F - a; }
            case UP -> { x = a; y = 16.0F - d; z = 16.0F - b; }
            case DOWN -> { x = a; y = d; z = b; }
            default -> { x = 16.0F - a; y = b; z = d; }
        }
        return new float[]{x / 16.0F, y / 16.0F, z / 16.0F};
    }

    private static float[] toFace(Direction direction, float x, float y, float z) {
        return switch (direction) {
            case SOUTH -> new float[]{x, y};
            case WEST -> new float[]{z, y};
            case EAST -> new float[]{16.0F - z, y};
            case UP -> new float[]{x, 16.0F - z};
            case DOWN -> new float[]{x, z};
            default -> new float[]{16.0F - x, y};
        };
    }

    private static void boxFace(PoseStack.Pose pose, VertexConsumer consumer, Direction direction, float x0, float y0, float z0, float x1, float y1, float z1, boolean inside,
                                float u0, float v0, float u1, float v1, float r, float g, float b, float alpha, int light) {
        x0 /= 16.0F; y0 /= 16.0F; z0 /= 16.0F; x1 /= 16.0F; y1 /= 16.0F; z1 /= 16.0F;
        float[][] points = switch (direction) {
            case SOUTH -> new float[][]{{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}};
            case WEST -> new float[][]{{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}};
            case EAST -> new float[][]{{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}};
            case UP -> new float[][]{{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}};
            case DOWN -> new float[][]{{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}};
            default -> new float[][]{{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}};
        };
        float[][] uvs = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
        int sign = inside ? -1 : 1;
        if (inside) {
            points = new float[][]{points[3], points[2], points[1], points[0]};
            uvs = new float[][]{uvs[3], uvs[2], uvs[1], uvs[0]};
        }
        quad(pose, consumer, points, uvs, sign * direction.getStepX(), sign * direction.getStepY(), sign * direction.getStepZ(), r, g, b, alpha, light);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer consumer, float[][] points, float[][] uvs, float nx, float ny, float nz, float r, float g, float b, float alpha, int light) {
        for (int i = 0; i < 4; i++) {
            consumer.addVertex(pose, points[i][0], points[i][1], points[i][2])
                    .setColor(r, g, b, alpha)
                    .setUv(uvs[i][0], uvs[i][1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }

    private record View(long tick, float fill, int light) {
    }
}
