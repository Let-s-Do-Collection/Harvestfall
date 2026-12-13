package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public class PrairieGrassBlock extends TallGrassBlock {
    public static final MapCodec<TallGrassBlock> CODEC = simpleCodec(PrairieGrassBlock::new);

    public PrairieGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<TallGrassBlock> codec() {
        return CODEC;
    }

    private Block tall() {
        return this == ObjectRegistry.BUFFALO_GRASS.get() ? ObjectRegistry.TALL_BUFFALO_GRASS.get() : ObjectRegistry.TALL_GRAMA_GRASS.get();
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return tall().defaultBlockState().canSurvive(level, pos) && level.getBlockState(pos.above()).isAir();
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockState tall = tall().defaultBlockState();
        if (tall.canSurvive(level, pos) && level.isEmptyBlock(pos.above())) {
            DoublePlantBlock.placeAt(level, tall, pos, Block.UPDATE_CLIENTS);
        }
    }
}
