package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.satisfy.harvestfall.core.entity.DustDevil;

import java.util.EnumSet;

public class DustDevilShootGoal extends Goal {
    private static final double SHOOT_RANGE = 16.0D;
    private static final double MIN_DISTANCE = 5.0D;
    private static final double MAX_DISTANCE = 11.0D;
    private static final double CHASE_SPEED = 1.1D;
    private static final int WINDUP_TICKS = 15;
    private static final int COOLDOWN_TICKS = 40;
    private static final int STRAFE_SWITCH_TICKS = 40;
    private final DustDevil devil;
    private int cooldown;
    private int windup;
    private int strafeTicks;
    private boolean strafeLeft;

    public DustDevilShootGoal(DustDevil devil) {
        this.devil = devil;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = devil.getTarget();
        return target != null && target.isAlive() && devil.canAttack(target);
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        cooldown = COOLDOWN_TICKS / 2;
        windup = 0;
    }

    @Override
    public void stop() {
        devil.getNavigation().stop();
        devil.getMoveControl().strafe(0.0F, 0.0F);
        windup = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = devil.getTarget();
        if (target == null) {
            return;
        }
        devil.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = devil.distanceTo(target);
        boolean sees = devil.getSensing().hasLineOfSight(target);
        if (!sees || distance > MAX_DISTANCE) {
            devil.setXxa(0.0F);
            if (devil.getNavigation().isDone() || devil.tickCount % 10 == 0) {
                devil.getNavigation().moveTo(target, CHASE_SPEED);
            }
        } else {
            devil.getNavigation().stop();
            if (++strafeTicks >= STRAFE_SWITCH_TICKS) {
                strafeTicks = 0;
                strafeLeft = devil.getRandom().nextBoolean();
            }
            float forward = distance < MIN_DISTANCE ? -0.5F : 0.0F;
            devil.getMoveControl().strafe(forward, strafeLeft ? 0.4F : -0.4F);
        }
        if (windup > 0) {
            if (--windup == 0 && sees && distance <= SHOOT_RANGE) {
                devil.shootAt(target);
            }
            return;
        }
        if (--cooldown <= 0 && sees && distance <= SHOOT_RANGE) {
            cooldown = COOLDOWN_TICKS + devil.getRandom().nextInt(20);
            windup = WINDUP_TICKS;
            devil.startShooting();
        }
    }
}
