package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.entity.ai.AnimationAttackGoal;
import net.satisfy.foundation.entity.ai.AttackAnimationMob;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Strawlurker extends Monster implements AttackAnimationMob {
    public static final byte ACTION_NONE = 0;
    public static final byte ACTION_ATTACK = 1;
    public static final byte ACTION_CRITICAL = 2;
    public static final byte ACTION_JUMP = 3;
    public static final int ATTACK_LENGTH = 35;
    public static final int ATTACK_HIT_TICK = 8;
    private static final int CRITICAL_HIT_DELAY = 20;
    public static final int JUMP_LENGTH = 30;
    private static final float CRITICAL_CHANCE = 0.25F;
    private static final float CRITICAL_DAMAGE = 9.0F;
    private static final double CRITICAL_PUSH = 0.38D;

    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(Strawlurker.class, EntityDataSerializers.BYTE);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState criticalAnimationState = new AnimationState();
    public final AnimationState jumpAnimationState = new AnimationState();

    private int jumpTicks;
    private int criticalDelay;

    public Strawlurker(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public static void emerge(ServerLevel level, BlockPos pos, @Nullable Player player) {
        Strawlurker lurker = EntityTypeRegistry.STRAWLURKER.get().create(level);
        if (lurker == null) {
            return;
        }
        float yaw = player != null ? (float) (Math.toDegrees(Math.atan2(player.getZ() - (pos.getZ() + 0.5D), player.getX() - (pos.getX() + 0.5D))) - 90.0D) : level.getRandom().nextFloat() * 360.0F;
        lurker.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        lurker.setYBodyRot(yaw);
        lurker.setYHeadRot(yaw);
        lurker.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
        Vec3 leap = player != null ? new Vec3(player.getX() - lurker.getX(), 0.0D, player.getZ() - lurker.getZ()).normalize().scale(0.25D) : Vec3.ZERO;
        lurker.setDeltaMovement(leap.x, 0.55D, leap.z);
        lurker.startJump();
        if (player != null && !player.isCreative() && !player.isSpectator()) {
            lurker.setTarget(player);
        }
        level.addFreshEntity(lurker);
        level.sendParticles(ParticleTypeRegistry.STRAW.get(), pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D, 40, 0.5D, 0.5D, 0.5D, 0.12D);
        level.playSound(null, pos, SoundEventRegistry.HAY_PILE_RUSTLE.get(), SoundSource.BLOCKS, 1.4F, 0.7F);
        level.playSound(null, pos, SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 1.0F, 0.7F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new AnimationAttackGoal(this, 1.15D, true, ATTACK_LENGTH, ATTACK_HIT_TICK) {
            @Override
            public boolean canUse() {
                return !Strawlurker.this.isJumping() && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, ACTION_NONE);
    }

    public byte getAction() {
        return this.entityData.get(ACTION);
    }

    public void setAction(byte action) {
        this.entityData.set(ACTION, action);
    }

    public boolean isJumping() {
        return getAction() == ACTION_JUMP;
    }

    public void startJump() {
        this.jumpTicks = JUMP_LENGTH;
        setAction(ACTION_JUMP);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            byte action = getAction();
            this.idleAnimationState.animateWhen(action == ACTION_NONE && !this.walkAnimation.isMoving(), this.tickCount);
            this.attackAnimationState.animateWhen(action == ACTION_ATTACK, this.tickCount);
            this.criticalAnimationState.animateWhen(action == ACTION_CRITICAL, this.tickCount);
            this.jumpAnimationState.animateWhen(action == ACTION_JUMP, this.tickCount);
            if (this.random.nextInt(40) == 0) {
                this.level().addParticle(ParticleTypeRegistry.STRAW.get(), this.getRandomX(0.6D), this.getY(0.3D + this.random.nextDouble() * 0.5D), this.getRandomZ(0.6D), 0.0D, 0.0D, 0.0D);
            }
            return;
        }
        if (criticalDelay > 0 && --criticalDelay == 0) {
            LivingEntity target = getTarget();
            if (target != null && target.isAlive() && this.distanceToSqr(target) <= 9.0D) {
                criticalHit(target);
            }
        }
        if (jumpTicks > 0 && --jumpTicks == 0 && isJumping()) {
            setAction(ACTION_NONE);
        }
    }

    @Override
    protected void updateWalkAnimation(float partialTick) {
        float speed = this.getPose() == Pose.STANDING && !isJumping() ? Math.min(partialTick * 6.0F, 1.0F) : 0.0F;
        this.walkAnimation.update(speed, 0.2F);
    }

    @Override
    public @Nullable LivingEntity getAttackTarget() {
        return getTarget();
    }

    @Override
    public void setAttacking(boolean attacking) {
        byte action = getAction();
        if (isJumping()) {
            return;
        }
        if (attacking && action == ACTION_NONE) {
            setAction(this.random.nextFloat() < CRITICAL_CHANCE ? ACTION_CRITICAL : ACTION_ATTACK);
        } else if (!attacking && action != ACTION_NONE) {
            setAction(ACTION_NONE);
        }
    }

    @Override
    public void performAttack(LivingEntity target) {
        if (getAction() != ACTION_CRITICAL) {
            this.doHurtTarget(target);
            return;
        }
        criticalDelay = CRITICAL_HIT_DELAY;
    }

    private void criticalHit(LivingEntity target) {
        if (target.hurt(this.damageSources().mobAttack(this), CRITICAL_DAMAGE)) {
            Vec3 direction = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
            direction = direction.lengthSqr() < 1.0E-4D ? this.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize() : direction.normalize();
            double resistance = 1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            target.setDeltaMovement(direction.x * CRITICAL_PUSH * resistance, 0.3D, direction.z * CRITICAL_PUSH * resistance);
            target.hasImpulse = true;
            target.hurtMarked = true;
            this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.9F);
        }
    }

    @Override
    public float getVoicePitch() {
        return 0.7F + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }
}
