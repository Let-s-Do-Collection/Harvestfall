package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.NotNull;

public class PipeSupportBlock extends FacingShapeBlock {
    public static final MapCodec<PipeSupportBlock> CODEC = simpleCodec(PipeSupportBlock::new);

    public PipeSupportBlock(Properties properties) {
        super(properties, Shapes.or(Block.box(0, 0, 6, 4, 16, 10), Block.box(12, 0, 6, 16, 16, 10), Block.box(4, 0, 7.5, 12, 16, 8.5)));
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
