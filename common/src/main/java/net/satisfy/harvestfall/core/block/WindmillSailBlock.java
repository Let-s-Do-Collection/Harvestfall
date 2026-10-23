package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.NotNull;

public class WindmillSailBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<WindmillSailBlock> CODEC = simpleCodec(WindmillSailBlock::new);
    private static final VoxelShape NORTH_SOUTH = Block.box(0, 0, 6, 16, 16, 9);
    private static final VoxelShape EAST_WEST = Block.box(6, 0, 0, 9, 16, 16);

    public WindmillSailBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos against = context.getClickedPos().relative(context.getClickedFace().getOpposite());
        BlockState clicked = context.getLevel().getBlockState(against);
        if (clicked.getBlock() instanceof WindmillSailBlock) {
            return this.defaultBlockState().setValue(FACING, clicked.getValue(FACING));
        }
        if (clicked.getBlock() instanceof WindmillBearingBlock) {
            return this.defaultBlockState().setValue(FACING, clicked.getValue(WindmillBearingBlock.FACING));
        }
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }
}
