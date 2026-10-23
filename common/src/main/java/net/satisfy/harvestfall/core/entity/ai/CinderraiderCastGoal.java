package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.Cinderraider;

import java.util.EnumSet;

public class CinderraiderCastGoal extends Goal {
    private static final double MIN_DISTANCE = 6.0D;
    private static final double MAX_DISTANCE = 16.0D;
    private static final double RING_DISTANCE = 3.0D;
    private static final int COOLDOWN = 200;
    private static final int RING_COOLDOWN = 80;

    private final Cinderraider mob;
    private int cooldown;
    private int ringCooldown;

    public CinderraiderCastGoal(Cinderraider mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return !this.mob.isHealer() && target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse() || (!this.mob.isHealer() && this.mob.isBusy());
    }

    @Override
    public void start() {
        this.cooldown = 40 + this.mob.getRandom().nextInt(40);
    }

    @Override
    public void stop() {
        if (this.mob.isCasting()) {
            this.mob.stopAction();
        }
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (this.ringCooldown > 0) {
            this.ringCooldown--;
        }
        if (this.mob.getAction() == Cinderraider.ACTION_RING) {
            this.mob.getNavigation().stop();
            return;
        }
        if (this.mob.isCasting()) {
            this.mob.getNavigation().stop();
            if (target != null) {
                this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            int ticks = this.mob.getActionTicks();
            if (ticks == Cinderraider.CAST_RELEASE_TICK && target != null && target.isAlive()) {
                this.mob.releaseFireballs(target);
            }
            if (ticks >= Cinderraider.CAST_LENGTH) {
                this.mob.stopAction();
                this.cooldown = COOLDOWN - 20 + this.mob.getRandom().nextInt(41);
            }
            return;
        }
        if (target == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = this.mob.distanceTo(target);
        boolean sees = this.mob.getSensing().hasLineOfSight(target);
        if (distance < RING_DISTANCE && this.ringCooldown <= 0) {
            this.mob.getNavigation().stop();
            this.mob.startRing();
            this.ringCooldown = RING_COOLDOWN;
            return;
        }
        if (distance < MIN_DISTANCE) {
            Vec3 away = this.mob.position().subtract(target.position()).normalize().scale(6.0D).add(this.mob.position());
            this.mob.getNavigation().moveTo(away.x, away.y, away.z, 1.15D);
        } else if (distance > MAX_DISTANCE || !sees) {
            this.mob.getNavigation().moveTo(target, 1.0D);
        } else {
            this.mob.getNavigation().stop();
        }
        if (this.cooldown > 0) {
            this.cooldown--;
        } else if (sees && distance <= MAX_DISTANCE + 4.0D) {
            this.mob.startCast();
        }
    }
}
