package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;

public class RedstoneCableBlock extends RedStoneWireBlock {
    public RedstoneCableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace().getOpposite();
        BlockState existing = level.getBlockState(pos);
        boolean cable = existing.getBlock() instanceof MountedRedstoneCableBlock || existing.getBlock() instanceof RedStoneWireBlock;
        if (MountedRedstoneCableBlock.canAttach(level, pos, side)) {
            return MountedRedstoneCableBlock.withFace(cable ? existing : Blocks.AIR.defaultBlockState(), level, pos, side);
        }
        return super.getStateForPlacement(context);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return MountedRedstoneCableBlock.canAddFace(state, context);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int power = state.getValue(POWER);
        if (power <= 0 || random.nextInt(power >= 10 ? 25 : 50) != 0) {
            return;
        }
        double x = pos.getX() + 0.2D + random.nextDouble() * 0.6D;
        double z = pos.getZ() + 0.2D + random.nextDouble() * 0.6D;
        int sparks = 1 + random.nextInt(3);
        for (int i = 0; i < sparks; i++) {
            level.addParticle(ParticleTypeRegistry.ELECTRIC_SPARK.get(), x, pos.getY() + 0.08D, z, (random.nextDouble() - 0.5D) * 0.12D, 0.08D + random.nextDouble() * 0.1D, (random.nextDouble() - 0.5D) * 0.12D);
        }
    }
}
