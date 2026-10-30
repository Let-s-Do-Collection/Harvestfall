package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

public class ArchedGlassBlock extends TransparentBlock {
    public static final MapCodec<ArchedGlassBlock> CODEC = simpleCodec(ArchedGlassBlock::new);
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final EnumProperty<ArchedWindowBlock.Connection> CONNECTION_X = EnumProperty.create("connection_x", ArchedWindowBlock.Connection.class);
    public static final EnumProperty<ArchedWindowBlock.Connection> CONNECTION_Z = EnumProperty.create("connection_z", ArchedWindowBlock.Connection.class);

    public ArchedGlassBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(UP, false).setValue(CONNECTION_X, ArchedWindowBlock.Connection.NONE).setValue(CONNECTION_Z, ArchedWindowBlock.Connection.NONE));
    }

    @Override
    protected @NotNull MapCodec<? extends TransparentBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, CONNECTION_X, CONNECTION_Z);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connect(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return connect(super.updateShape(state, direction, neighborState, level, pos, neighborPos), level, pos);
    }

    private BlockState connect(BlockState state, LevelAccessor level, BlockPos pos) {
        boolean up = level.getBlockState(pos.above()).is(this);
        state = state.setValue(UP, up);
        if (up) {
            return state.setValue(CONNECTION_X, ArchedWindowBlock.Connection.NONE).setValue(CONNECTION_Z, ArchedWindowBlock.Connection.NONE);
        }
        return state.setValue(CONNECTION_X, connection(isTopRow(level, pos.west()), isTopRow(level, pos.east()))).setValue(CONNECTION_Z, connection(isTopRow(level, pos.south()), isTopRow(level, pos.north())));
    }

    private static ArchedWindowBlock.Connection connection(boolean right, boolean left) {
        if (right && left) {
            return ArchedWindowBlock.Connection.MIDDLE;
        }
        if (right) {
            return ArchedWindowBlock.Connection.RIGHT;
        }
        return left ? ArchedWindowBlock.Connection.LEFT : ArchedWindowBlock.Connection.NONE;
    }

    private boolean isTopRow(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(this) && !level.getBlockState(pos.above()).is(this);
    }
}
