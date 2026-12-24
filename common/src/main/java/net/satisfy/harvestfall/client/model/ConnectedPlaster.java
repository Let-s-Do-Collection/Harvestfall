package net.satisfy.harvestfall.client.model;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ConnectedPlaster {
    private static final String[] SUFFIXES = {"", "_horizontal", "_vertical", "_corner", "_full"};
    private static final int FACE_BITS = 8;
    private static final int FACE_MASK = 0xFF;
    private static final int RIGHT = 1;
    private static final int LEFT = 1 << 1;
    private static final int UP = 1 << 2;
    private static final int DOWN = 1 << 3;
    private static final int FIRST_DIAGONAL = 4;

    private final TextureAtlasSprite[] sprites = new TextureAtlasSprite[SUFFIXES.length];
    @SuppressWarnings("unchecked")
    private final List<BakedQuad>[][] cache = new List[Direction.values().length][FACE_MASK + 1];

    public ConnectedPlaster(BakedModel model, Function<Material, TextureAtlasSprite> textures) {
        ResourceLocation base = model.getParticleIcon().contents().name();
        for (int i = 0; i < SUFFIXES.length; i++) {
            sprites[i] = textures.apply(new Material(InventoryMenu.BLOCK_ATLAS, base.withSuffix(SUFFIXES[i])));
        }
    }

    public static List<Block> blocks() {
        return List.of(ObjectRegistry.FRAMED_PARCHED_PLASTER.get(), ObjectRegistry.CROSS_TIMBERED_PARCHED_PLASTER.get(), ObjectRegistry.DIAGONAL_TIMBERED_PARCHED_PLASTER.get(), ObjectRegistry.GRID_TIMBERED_PARCHED_PLASTER.get());
    }

    public static long connections(BlockGetter level, BlockPos pos, BlockState state) {
        long connections = 0L;
        for (Direction face : Direction.values()) {
            connections |= (long) faceConnections(level, pos, state, face) << face.ordinal() * FACE_BITS;
        }
        return connections;
    }

    public List<BakedQuad> quads(Direction face, long connections) {
        int mask = (int) (connections >> face.ordinal() * FACE_BITS) & FACE_MASK;
        List<BakedQuad> quads = cache[face.ordinal()][mask];
        if (quads == null) {
            quads = bake(face, mask);
            cache[face.ordinal()][mask] = quads;
        }
        return quads;
    }

    private static int faceConnections(BlockGetter level, BlockPos pos, BlockState state, Direction face) {
        Direction right = right(face);
        Direction up = up(face);
        int mask = 0;
        if (connects(level, pos.relative(right), state, face)) mask |= RIGHT;
        if (connects(level, pos.relative(right.getOpposite()), state, face)) mask |= LEFT;
        if (connects(level, pos.relative(up), state, face)) mask |= UP;
        if (connects(level, pos.relative(up.getOpposite()), state, face)) mask |= DOWN;
        for (int quadrant = 0; quadrant < 4; quadrant++) {
            int sides = horizontal(quadrant) | vertical(quadrant);
            if ((mask & sides) != sides) continue;
            Direction side = horizontal(quadrant) == RIGHT ? right : right.getOpposite();
            Direction end = vertical(quadrant) == UP ? up : up.getOpposite();
            if (connects(level, pos.relative(side).relative(end), state, face)) mask |= 1 << FIRST_DIAGONAL + quadrant;
        }
        return mask;
    }

    private static boolean connects(BlockGetter level, BlockPos pos, BlockState state, Direction face) {
        return matches(state, level.getBlockState(pos)) && !matches(state, level.getBlockState(pos.relative(face)));
    }

    private static boolean matches(BlockState state, BlockState other) {
        if (!other.is(state.getBlock())) return false;
        return !state.hasProperty(HorizontalDirectionalBlock.FACING) || state.getValue(HorizontalDirectionalBlock.FACING).getAxis() == other.getValue(HorizontalDirectionalBlock.FACING).getAxis();
    }

    private List<BakedQuad> bake(Direction face, int mask) {
        int[] variants = new int[4];
        boolean uniform = true;
        for (int quadrant = 0; quadrant < 4; quadrant++) {
            variants[quadrant] = variant(mask, quadrant);
            uniform &= variants[quadrant] == variants[0];
        }
        if (uniform) return List.of(quad(face, sprites[variants[0]], 0, 0, 16));
        List<BakedQuad> quads = new ArrayList<>(4);
        for (int quadrant = 0; quadrant < 4; quadrant++) {
            quads.add(quad(face, sprites[variants[quadrant]], (quadrant & 1) * 8, (quadrant >> 1) * 8, 8));
        }
        return List.copyOf(quads);
    }

    private static int variant(int mask, int quadrant) {
        boolean horizontal = (mask & horizontal(quadrant)) != 0;
        boolean vertical = (mask & vertical(quadrant)) != 0;
        if (horizontal && vertical) return (mask & 1 << FIRST_DIAGONAL + quadrant) != 0 ? 4 : 3;
        if (horizontal) return 1;
        return vertical ? 2 : 0;
    }

    private static int horizontal(int quadrant) {
        return (quadrant & 1) == 0 ? LEFT : RIGHT;
    }

    private static int vertical(int quadrant) {
        return quadrant >> 1 == 0 ? UP : DOWN;
    }

    private static BakedQuad quad(Direction face, TextureAtlasSprite sprite, int u, int v, int size) {
        Vector3f from = new Vector3f(0.0F, 0.0F, 0.0F);
        Vector3f to = new Vector3f(16.0F, 16.0F, 16.0F);
        clip(from, to, right(face), u, size);
        clip(from, to, up(face).getOpposite(), v, size);
        BlockFaceUV uv = new BlockFaceUV(new float[]{u, v, u + size, v + size}, 0);
        BlockElementFace element = new BlockElementFace(face, -1, "", uv);
        return new FaceBakery().bakeQuad(from, to, element, sprite, face, BlockModelRotation.X0_Y0, null, true);
    }

    private static void clip(Vector3f from, Vector3f to, Direction direction, int start, int size) {
        int min = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? start : 16 - start - size;
        from.setComponent(direction.getAxis().ordinal(), min);
        to.setComponent(direction.getAxis().ordinal(), min + size);
    }

    private static Direction right(Direction face) {
        return face.getAxis().isVertical() ? Direction.EAST : face.getCounterClockWise();
    }

    private static Direction up(Direction face) {
        return switch (face) {
            case UP -> Direction.NORTH;
            case DOWN -> Direction.SOUTH;
            default -> Direction.UP;
        };
    }
}
