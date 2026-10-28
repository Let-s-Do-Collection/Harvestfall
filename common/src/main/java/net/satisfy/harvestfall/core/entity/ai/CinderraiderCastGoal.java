package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.Cinderraider;

import java.util.EnumSet;

public class CinderraiderCastGoal extends Goal {
    private static final double MIN_DISTANCE = 6.0D;
    private static final double MAX_DISTANCE = 16.0D;
    private static final double COMFORT_DISTANCE = 10.0D;
    private static final int REPOSITION_TICKS = 60;
    private static final double RING_DISTANCE = 3.0D;
    private static final int COOLDOWN = 200;
    private static final int RING_COOLDOWN = 80;

    private final Cinderraider mob;
    private int cooldown;
    private int ringCooldown;
    private int repositionTicks;
    private float drift = 1.0F;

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

    private void reposition(LivingEntity target) {
        Vec3 fromTarget = this.mob.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
        if (fromTarget.lengthSqr() < 1.0E-4D) {
            return;
        }
        double turn = (40.0D + this.mob.getRandom().nextDouble() * 40.0D) * (this.mob.getRandom().nextBoolean() ? 1.0D : -1.0D) * Mth.DEG_TO_RAD;
        double radius = 7.0D + this.mob.getRandom().nextDouble() * 2.0D;
        Vec3 direction = fromTarget.normalize().yRot((float) turn).scale(radius);
        Vec3 spot = target.position().add(direction);
        if (this.mob.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.1D)) {
            this.repositionTicks = REPOSITION_TICKS;
            this.drift = turn > 0.0D ? 1.0F : -1.0F;
        }
    }

    @Override
    public void stop() {
        if (this.mob.isCasting()) {
            this.mob.stopAction();
        }
        this.mob.getMoveControl().strafe(0.0F, 0.0F);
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
            this.mob.setXxa(0.0F);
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
                if (target != null) {
                    this.reposition(target);
                }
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
            this.repositionTicks = 0;
            Vec3 away = this.mob.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            Vec3 side = new Vec3(away.z, 0.0D, -away.x).scale(this.drift * 0.5D);
            Vec3 spot = away.add(side).normalize().scale(6.0D).add(this.mob.position());
            if (this.mob.getNavigation().isDone() || this.mob.tickCount % 10 == 0) {
                this.mob.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.2D);
            }
        } else if (distance > COMFORT_DISTANCE || !sees) {
            this.repositionTicks = 0;
            this.mob.getNavigation().moveTo(target, 1.0D);
        } else if (this.repositionTicks > 0) {
            this.repositionTicks--;
            if (this.mob.getNavigation().isDone()) {
                this.repositionTicks = 0;
            }
        } else {
            this.mob.getNavigation().stop();
            this.mob.lookAt(target, 30.0F, 30.0F);
            if (this.mob.tickCount % 40 == 0) {
                this.drift = -this.drift;
            }
            this.mob.getMoveControl().strafe(0.0F, this.drift * 0.3F);
        }
        if (this.cooldown > 0) {
            this.cooldown--;
        } else if (sees && distance <= MAX_DISTANCE + 4.0D) {
            this.mob.startCast();
        }
    }
}
