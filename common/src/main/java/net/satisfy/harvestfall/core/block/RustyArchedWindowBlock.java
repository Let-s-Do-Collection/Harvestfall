package net.satisfy.harvestfall.core.block;

import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.Level;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;

public class RustyArchedWindowBlock extends IronBarsBlock {
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final EnumProperty<Connection> CONNECTION = EnumProperty.create("connection", Connection.class);

    public RustyArchedWindowBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(WATERLOGGED, false)
                .setValue(UP, false)
                .setValue(CONNECTION, Connection.NONE));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        state = state.setValue(UP, level.getBlockState(pos.above()).is(this));
        return state.setValue(CONNECTION, connection(state, level, pos));
    }

    @Override
    public @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction == Direction.UP) {
            updated = updated.setValue(UP, neighborState.is(this));
        }
        return updated.setValue(CONNECTION, connection(updated, level, pos));
    }

    private Connection connection(BlockState state, LevelAccessor level, BlockPos pos) {
        if (state.getValue(UP)) {
            return Connection.NONE;
        }
        boolean east = isTopRow(level.getBlockState(pos.east()));
        boolean west = isTopRow(level.getBlockState(pos.west()));
        if (east || west) {
            return east && west ? Connection.MIDDLE : west ? Connection.RIGHT : Connection.LEFT;
        }
        boolean north = isTopRow(level.getBlockState(pos.north()));
        boolean south = isTopRow(level.getBlockState(pos.south()));
        if (north || south) {
            return north && south ? Connection.MIDDLE : south ? Connection.RIGHT : Connection.LEFT;
        }
        return Connection.NONE;
    }

    private boolean isTopRow(BlockState state) {
        return state.is(this) && !state.getValue(UP);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, WEST, SOUTH, WATERLOGGED, UP, CONNECTION);
    }

    public enum Connection implements StringRepresentable {
        NONE("none"), LEFT("left"), MIDDLE("middle"), RIGHT("right");

        private final String name;

        Connection(String name) {
            this.name = name;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }
}
