package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.satisfy.harvestfall.core.entity.Courier;
import net.satisfy.harvestfall.core.entity.Outlaw;

import java.util.EnumSet;

public class CourierFollowEscortGoal extends Goal {
    private static final double FOLLOW_DISTANCE = 9.0D;
    private static final double SPEED = 0.9D;

    private final Courier mob;
    private int recalculate;

    public CourierFollowEscortGoal(Courier mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mob.isCowering() || this.mob.getEscortLeaderId() == null) {
            return false;
        }
        Outlaw leader = this.mob.findEscortLeader();
        return leader != null && this.mob.distanceToSqr(leader) > FOLLOW_DISTANCE;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        this.recalculate = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--this.recalculate > 0) {
            return;
        }
        this.recalculate = 10;
        Outlaw leader = this.mob.findEscortLeader();
        if (leader != null) {
            this.mob.getNavigation().moveTo(leader, SPEED);
        }
    }
}
