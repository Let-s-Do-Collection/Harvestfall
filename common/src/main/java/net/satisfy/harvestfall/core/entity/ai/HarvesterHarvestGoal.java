package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.entity.Harvester;

import java.util.EnumSet;

public class HarvesterHarvestGoal extends Goal {
    public static final int LENGTH = 87;
    private static final int[] SWING_TICKS = {30, 72};
    private final Harvester harvester;
    private int ticks;

    public HarvesterHarvestGoal(Harvester harvester) {
        this.harvester = harvester;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return !harvester.isCompanion() && harvester.getTarget() == null && !harvester.isBusy() && harvester.onGround() && harvester.getRandom().nextInt(240) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < LENGTH && harvester.getTarget() == null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
        harvester.getNavigation().stop();
        harvester.setAction(Harvester.ACTION_HARVEST);
    }

    @Override
    public void tick() {
        ticks++;
        for (int swing : SWING_TICKS) {
            if (ticks == swing) {
                swing();
            }
        }
    }

    private void swing() {
        BlockPos front = BlockPos.containing(harvester.position().add(harvester.getLookAngle().multiply(1.5D, 0.0D, 1.5D)));
        for (BlockPos pos : new BlockPos[]{front, front.below()}) {
            BlockState state = harvester.level().getBlockState(pos);
            if (state.getBlock() instanceof BushBlock) {
                harvester.level().levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
                return;
            }
        }
    }

    @Override
    public void stop() {
        if (harvester.getAction() == Harvester.ACTION_HARVEST) {
            harvester.setAction(Harvester.ACTION_NONE);
        }
    }
}
