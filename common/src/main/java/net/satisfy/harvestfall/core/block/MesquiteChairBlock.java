package net.satisfy.harvestfall.core.block;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.block.ChairBlock;
import org.jetbrains.annotations.NotNull;

public class MesquiteChairBlock extends ChairBlock {
    public MesquiteChairBlock(Properties properties) {
        super(properties, -0.2);
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
