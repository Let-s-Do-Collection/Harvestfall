package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.Ironwarden;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;

import java.util.EnumSet;

public class IronwardenChargeGoal extends Goal {
    private static final int WINDUP = 12;
    private static final int MAX_DASH = 18;
    private static final int COOLDOWN = 20 * 8;
    private static final double MIN_DISTANCE = 5.0D;
    private static final double MAX_DISTANCE = 14.0D;
    private static final double DASH_SPEED = 0.85D;
    private static final double HIT_DISTANCE = 1.6D;
    private static final double KNOCKBACK = 0.5D;
    private static final float DAMAGE = 4.0F;
    private static final int STUN_DURATION = 30;
    private final Ironwarden mob;
    private int ticks;
    private long nextUse;
    private boolean hit;
    private Vec3 direction = Vec3.ZERO;

    public IronwardenChargeGoal(Ironwarden mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.mob.level().getGameTime() < this.nextUse) {
            return false;
        }
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive() || !this.mob.onGround() || this.mob.getAction() != Ironwarden.ACTION_NONE) {
            return false;
        }
        double distance = this.mob.distanceTo(target);
        return distance >= MIN_DISTANCE && distance <= MAX_DISTANCE && this.mob.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.isAlive() && !this.hit && this.ticks < WINDUP + MAX_DASH;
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
        this.ticks = 0;
        this.hit = false;
        this.mob.getNavigation().stop();
        this.mob.setAction(Ironwarden.ACTION_CHARGE);
        this.mob.playSound(SoundEvents.RAVAGER_ROAR, 0.6F, 1.6F);
    }

    @Override
    public void tick() {
        this.ticks++;
        LivingEntity target = this.mob.getTarget();
        if (this.ticks <= WINDUP) {
            if (target != null) {
                this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
                Vec3 toTarget = target.position().subtract(this.mob.position()).multiply(1.0D, 0.0D, 1.0D);
                if (toTarget.lengthSqr() > 1.0E-4D) {
                    this.direction = toTarget.normalize();
                    this.mob.setYRot((float) (Math.atan2(this.direction.z, this.direction.x) * (180.0D / Math.PI)) - 90.0F);
                    this.mob.yBodyRot = this.mob.getYRot();
                }
            }
            if (this.ticks == WINDUP) {
                this.mob.playSound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.2F, 0.8F);
            }
            return;
        }
        this.mob.setDeltaMovement(this.direction.x * DASH_SPEED, this.mob.getDeltaMovement().y, this.direction.z * DASH_SPEED);
        this.mob.hasImpulse = true;
        if (this.mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CLOUD, this.mob.getX(), this.mob.getY() + 0.2D, this.mob.getZ(), 2, 0.2D, 0.1D, 0.2D, 0.01D);
        }
        if (target != null && target.isAlive() && this.mob.distanceTo(target) <= HIT_DISTANCE + this.mob.getBbWidth() * 0.5D) {
            impact(target);
        } else if (this.mob.horizontalCollision) {
            this.hit = true;
            this.mob.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.6F);
        }
    }

    private void impact(LivingEntity target) {
        this.hit = true;
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        boolean blocked = target.isBlocking();
        target.hurt(this.mob.damageSources().mobAttack(this.mob), DAMAGE);
        target.knockback(KNOCKBACK, -this.direction.x, -this.direction.z);
        target.hurtMarked = true;
        if (!blocked) {
            target.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.CONCUSSED), MobEffectRegistry.duration(MobEffectRegistry.CONCUSSED, STUN_DURATION), 0, false, false, true), this.mob);
        }
        this.mob.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.5F, 1.4F);
        this.mob.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.0F, 0.8F);
        if (this.mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(0.5D), target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void stop() {
        this.nextUse = this.mob.level().getGameTime() + COOLDOWN;
        this.mob.setDeltaMovement(this.mob.getDeltaMovement().multiply(0.2D, 1.0D, 0.2D));
        if (this.mob.getAction() == Ironwarden.ACTION_CHARGE) {
            this.mob.setAction(Ironwarden.ACTION_NONE);
        }
    }
}
