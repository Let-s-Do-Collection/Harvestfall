package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.LevelEvent;
import net.satisfy.harvestfall.core.entity.Outlaw;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;

import java.util.EnumSet;

public class RaiderRangedStrikeGoal extends Goal {
    public static final int LENGTH = 35;
    public static final int HIT_TICK = 27;
    private static final double MIN_DISTANCE = 8.0D;
    private static final double MAX_DISTANCE = 16.0D;
    private static final double REACH = 20.0D;
    private static final float DAMAGE = 2.0F;
    private static final int STAGGER_DURATION = 20 * 3;
    private final Outlaw raider;
    private int ticks;

    public RaiderRangedStrikeGoal(Outlaw raider) {
        this.raider = raider;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = raider.getTarget();
        if (raider.isHidden() || raider.isArcher() || raider.isRangedStrikeUsed() || target == null || !target.isAlive() || !raider.onGround()) {
            return false;
        }
        double distance = raider.distanceTo(target);
        return distance >= MIN_DISTANCE && distance <= MAX_DISTANCE && raider.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < LENGTH && raider.isAlive();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
        raider.getNavigation().stop();
        raider.setAction(Outlaw.ACTION_RANGED);
    }

    @Override
    public void tick() {
        ticks++;
        LivingEntity target = raider.getTarget();
        if (target != null) {
            raider.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (ticks == HIT_TICK) {
                strike(target);
            }
        }
    }

    private void strike(LivingEntity target) {
        if (!target.isAlive() || raider.distanceTo(target) > REACH || !raider.getSensing().hasLineOfSight(target)) {
            return;
        }
        target.hurt(raider.damageSources().mobAttack(raider), DAMAGE);
        target.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.STAGGERED), MobEffectRegistry.duration(MobEffectRegistry.STAGGERED, STAGGER_DURATION), 0, false, false, true), raider);
        if (raider.level() instanceof ServerLevel serverLevel) {
            serverLevel.levelEvent(LevelEvent.PARTICLES_SMASH_ATTACK, target.getOnPos(), 300);
            serverLevel.playSound(null, target.blockPosition(), SoundEvents.MACE_SMASH_GROUND, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }

    @Override
    public void stop() {
        if (raider.getAction() == Outlaw.ACTION_RANGED) {
            raider.setAction(Outlaw.ACTION_NONE);
        }
        raider.setRangedStrikeUsed(true);
    }
}
