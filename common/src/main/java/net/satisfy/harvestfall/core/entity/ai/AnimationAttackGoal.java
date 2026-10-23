package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.entity.ai.AttackAnimationMob;

public class AnimationAttackGoal extends MeleeAttackGoal {
    private static final int TIMEOUT = 20 * 3;
    private static final double BASE_REACH = 0.83D;
    private static final double REACH_GRACE = 1.5D;
    private static final double FRONT_DOT = 0.2D;
    private static final double LUNGE = 0.45D;
    private final AttackAnimationMob animated;
    private final int attackDelay;
    private final int attackTick;
    private int counter;
    private int timeout;

    public <T extends PathfinderMob & AttackAnimationMob> AnimationAttackGoal(T mob, double speedModifier, boolean followingTargetEvenIfNotSeen, int attackDelay, int attackTick) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
        this.animated = mob;
        this.attackDelay = attackDelay;
        this.attackTick = attackTick;
    }

    @Override
    public void start() {
        timeout = 0;
        counter = 0;
        super.start();
    }

    @Override
    public boolean canContinueToUse() {
        return counter != 0 || super.canContinueToUse() && timeout < TIMEOUT;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = mob.getTarget();
        if (counter != 0) {
            counter++;
            if (target != null) {
                mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
                if (counter == attackTick) {
                    strike(target);
                }
            }
            if (counter >= attackDelay) {
                counter = 0;
            }
        }
        animated.setAttacking(counter != 0);
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (mob.isWithinMeleeAttackRange(target) && mob.getSensing().hasLineOfSight(target)) {
            if (counter == 0) {
                counter = 1;
            }
            timeout = 0;
        } else if (counter == 0) {
            timeout++;
        }
    }

    private void strike(LivingEntity target) {
        if (!target.isAlive()) {
            return;
        }
        Vec3 toTarget = new Vec3(target.getX() - mob.getX(), 0.0D, target.getZ() - mob.getZ());
        double reach = (mob.getBbWidth() + target.getBbWidth()) * 0.5D + BASE_REACH + REACH_GRACE;
        if (toTarget.lengthSqr() > reach * reach) {
            return;
        }
        Vec3 direction = toTarget.lengthSqr() < 1.0E-4D ? Vec3.ZERO : toTarget.normalize();
        Vec3 facing = Vec3.directionFromRotation(0.0F, mob.getYRot());
        if (direction != Vec3.ZERO && direction.dot(facing) < FRONT_DOT) {
            return;
        }
        if (mob.onGround()) {
            mob.setDeltaMovement(mob.getDeltaMovement().add(direction.x * LUNGE, 0.05D, direction.z * LUNGE));
        }
        animated.performAttack(target);
    }

    @Override
    public void stop() {
        animated.setAttacking(false);
        counter = 0;
        super.stop();
    }
}
