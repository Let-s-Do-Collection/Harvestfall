package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

public class CinderraiderHealGoal extends Goal {
    private static final double SEARCH_RANGE = 16.0D;
    private static final double THROW_DISTANCE = 8.0D;
    private static final double FLEE_DISTANCE = 6.0D;
    private static final float INJURED = 0.75F;
    private static final int COOLDOWN = 100;

    private final Cinderraider mob;
    @Nullable
    private LivingEntity patient;
    private int cooldown;

    public CinderraiderHealGoal(Cinderraider mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.mob.isHealer()) {
            return false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        LivingEntity target = this.mob.getTarget();
        return (target != null && target.isAlive()) || (this.cooldown <= 0 && findPatient() != null);
    }

    @Override
    public boolean canContinueToUse() {
        return canUse() || this.mob.isBusy();
    }

    @Override
    public void stop() {
        if (this.mob.isCasting()) {
            this.mob.stopAction();
        }
        this.patient = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.mob.isCasting()) {
            this.mob.getNavigation().stop();
            if (this.patient != null) {
                this.mob.getLookControl().setLookAt(this.patient, 30.0F, 30.0F);
            }
            int ticks = this.mob.getActionTicks();
            if (ticks == Cinderraider.CAST_RELEASE_TICK && this.patient != null && this.patient.isAlive()) {
                this.mob.throwHealing(this.patient);
            }
            if (ticks >= Cinderraider.CAST_LENGTH) {
                this.mob.stopAction();
                this.patient = null;
                this.cooldown = COOLDOWN - 20 + this.mob.getRandom().nextInt(41);
            }
            return;
        }
        LivingEntity target = this.mob.getTarget();
        if (target != null && this.mob.distanceTo(target) < FLEE_DISTANCE) {
            if (this.mob.getNavigation().isDone() || this.mob.tickCount % 10 == 0) {
                Vec3 away = this.mob.position().subtract(target.position()).normalize().scale(6.0D).add(this.mob.position());
                this.mob.getNavigation().moveTo(away.x, away.y, away.z, 1.2D);
            }
            return;
        }
        if (this.cooldown > 0) {
            if (target != null) {
                this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            return;
        }
        this.patient = findPatient();
        if (this.patient == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(this.patient, 30.0F, 30.0F);
        if (this.patient != this.mob && (this.mob.distanceTo(this.patient) > THROW_DISTANCE || !this.mob.getSensing().hasLineOfSight(this.patient))) {
            this.mob.getNavigation().moveTo(this.patient, 1.1D);
            return;
        }
        this.mob.getNavigation().stop();
        this.mob.startCast();
    }

    @Nullable
    private LivingEntity findPatient() {
        if (this.mob.getHealth() < this.mob.getMaxHealth() * INJURED) {
            return this.mob;
        }
        return this.mob.level().getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate(SEARCH_RANGE), entity -> entity != this.mob && entity.isAlive() && HarvestBrawlStars.isPillager(entity) && entity.getHealth() < entity.getMaxHealth() * INJURED)
                .stream().min(Comparator.comparingDouble(entity -> entity.getHealth() / entity.getMaxHealth())).orElse(null);
    }
}
