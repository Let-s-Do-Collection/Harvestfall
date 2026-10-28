package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

public class PaperStackBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<PaperStackBlock> CODEC = simpleCodec(PaperStackBlock::new);
    public static final IntegerProperty STACK = IntegerProperty.create("stack", 0, 5);
    private static final VoxelShape[] NORTH_SHAPES = {
            Block.box(0, 0, 0, 16, 16, 16),
            Shapes.or(Block.box(5, 0, 5, 15, 14, 15), Block.box(0, 0, 8, 8, 6, 16), Block.box(4, 0, 1, 14, 4, 11)),
            Shapes.or(Block.box(5.75, 0, 4, 13.75, 12, 12), Block.box(3.75, 0, 1, 8.75, 8, 5), Block.box(1.75, 0, 3, 13.75, 2, 15))
    };
    private static final int[] SHAPE_FOR_STACK = {0, 1, 2, 2, 0, 1};
    private static final Map<Direction, VoxelShape[]> SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            VoxelShape[] shapes = new VoxelShape[NORTH_SHAPES.length];
            for (int i = 0; i < shapes.length; i++) {
                shapes[i] = rotate(NORTH_SHAPES[i], direction);
            }
            SHAPES.put(direction, shapes);
        }
    }

    public PaperStackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STACK, 0));
    }

    private static VoxelShape rotate(VoxelShape shape, Direction direction) {
        VoxelShape[] result = {Shapes.empty()};
        int turns = direction.get2DDataValue() - Direction.NORTH.get2DDataValue();
        int steps = (turns % 4 + 4) % 4;
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double x1 = minX, z1 = minZ, x2 = maxX, z2 = maxZ;
            for (int i = 0; i < steps; i++) {
                double nx1 = 1 - z2, nz1 = x1, nx2 = 1 - z1, nz2 = x2;
                x1 = nx1; z1 = nz1; x2 = nx2; z2 = nz2;
            }
            result[0] = Shapes.or(result[0], Shapes.box(x1, minY, z1, x2, maxY, z2));
        });
        return result[0];
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STACK);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(STACK, Math.floorMod(Mth.getSeed(context.getClickedPos()), 6));
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING))[SHAPE_FOR_STACK[state.getValue(STACK)]];
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel serverLevel) {
            double height = getShape(state, level, pos, CollisionContext.empty()).max(Direction.Axis.Y);
            ItemParticleOption paper = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.PAPER));
            for (int i = 0; i < 80; i++) {
                double x = pos.getX() + 0.5 + (serverLevel.random.nextDouble() - 0.5) * 0.8;
                double y = pos.getY() + serverLevel.random.nextDouble() * height;
                double z = pos.getZ() + 0.5 + (serverLevel.random.nextDouble() - 0.5) * 0.8;
                double dx = (serverLevel.random.nextDouble() - 0.5) * 0.5;
                double dy = 0.15 + serverLevel.random.nextDouble() * 0.35;
                double dz = (serverLevel.random.nextDouble() - 0.5) * 0.5;
                serverLevel.sendParticles(paper, x, y, z, 0, dx, dy, dz, 1.0);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
