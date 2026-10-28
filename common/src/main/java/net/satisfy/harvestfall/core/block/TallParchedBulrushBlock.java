package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;

public class TallParchedBulrushBlock extends DoublePlantBlock {
    public TallParchedBulrushBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return ParchedBulrushBlock.canGrowOn(state);
    }
}
