package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.entity.Outlaw;

import java.util.EnumSet;

public class CinderraiderFollowPatrolGoal extends Goal {
    private static final double FOLLOW_DISTANCE = 25.0D;
    private static final double SPEED = 0.85D;

    private final Cinderraider mob;
    private int recalculate;

    public CinderraiderFollowPatrolGoal(Cinderraider mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mob.getTarget() != null || this.mob.getPatrolLeaderId() == null) {
            return false;
        }
        Outlaw leader = this.mob.findPatrolLeader();
        if (leader == null) {
            return false;
        }
        if (leader.getTarget() != null) {
            this.mob.setTarget(leader.getTarget());
            return false;
        }
        return this.mob.distanceToSqr(leader) > FOLLOW_DISTANCE;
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
        Outlaw leader = this.mob.findPatrolLeader();
        if (leader != null) {
            this.mob.getNavigation().moveTo(leader, SPEED);
        }
    }
}
