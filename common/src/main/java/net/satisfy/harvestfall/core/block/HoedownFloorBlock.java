package net.satisfy.harvestfall.core.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class HoedownFloorBlock extends RedstoneLampBlock {
    public static final EnumProperty<Tile> TILE = EnumProperty.create("tile", Tile.class);
    private static final int LIGHT = 4;

    public HoedownFloorBlock(Properties properties) {
        super(properties.lightLevel(state -> glowing(state) ? LIGHT : 0).emissiveRendering((state, level, pos) -> glowing(state)).hasPostProcess((state, level, pos) -> glowing(state)));
        this.registerDefaultState(this.defaultBlockState().setValue(TILE, Tile.NEUTRAL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TILE);
    }

    private static boolean glowing(BlockState state) {
        return state.getValue(LIT) || state.getValue(TILE) != Tile.NEUTRAL;
    }

    public enum Tile implements StringRepresentable {
        NEUTRAL, GREEN, RED, BLUE;

        @Override
        public @NotNull String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
