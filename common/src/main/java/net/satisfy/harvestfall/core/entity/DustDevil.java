package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.entity.ai.DustDevilDriftGoal;
import net.satisfy.harvestfall.core.entity.ai.DustDevilShootGoal;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;

public class DustDevil extends Monster {

    private static final double HUNT_RANGE = 16.0D;
    private static final double NIGHT_HUNT_RANGE = 24.0D;
    private static final float CHARGE_SPEED = 0.7F;
    private static final byte SHOOT_EVENT = 90;
    private static final EntityDataAccessor<Boolean> ANGRY = SynchedEntityData.defineId(DustDevil.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Long> BORN = SynchedEntityData.defineId(DustDevil.class, EntityDataSerializers.LONG);
    private static final float GROW_TICKS = 30.0F;
    private static final float LEAN_PER_SPEED = 160.0F;
    private static final float MAX_LEAN = 22.0F;

    private float leanX;
    private float leanZ;
    private float prevLeanX;
    private float prevLeanZ;
    private float windSpeed = 0.02F;
    private float windScroll;
    private float prevWindScroll;
    private float windSpin;
    private float prevWindSpin;

    public final AnimationState shootAnimationState = new AnimationState();

    public DustDevil(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            this.entityData.set(BORN, level.getGameTime());
        }
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getDustDevilHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, NIGHT_HUNT_RANGE)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new DustDevilShootGoal(this));
        this.goalSelector.addGoal(5, new DustDevilDriftGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, DustDevil.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, target -> HarvestBrawlStars.isPillager(target) && (this.level().isNight() || this.distanceToSqr(target) <= HUNT_RANGE * HUNT_RANGE)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, target -> this.level().isNight() || this.distanceToSqr(target) <= HUNT_RANGE * HUNT_RANGE));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANGRY, false);
        builder.define(BORN, 0L);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("Born", this.entityData.get(BORN));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(BORN, tag.getLong("Born"));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.tickClient();
        }
    }

    private void tickClient() {
        this.prevLeanX = this.leanX;
        this.prevLeanZ = this.leanZ;
        float targetX = (float) (this.getX() - this.xo) * LEAN_PER_SPEED;
        float targetZ = (float) (this.getZ() - this.zo) * LEAN_PER_SPEED;
        float length = Mth.sqrt(targetX * targetX + targetZ * targetZ);
        if (length > MAX_LEAN) {
            targetX *= MAX_LEAN / length;
            targetZ *= MAX_LEAN / length;
        }
        this.leanX += (targetX - this.leanX) * 0.08F;
        this.leanZ += (targetZ - this.leanZ) * 0.08F;

        this.windSpeed += ((this.isAngry() ? 0.06F : 0.02F) - this.windSpeed) * 0.05F;
        this.prevWindScroll = this.windScroll;
        this.windScroll += this.windSpeed;
        if (this.windScroll > 1.0F) {
            this.windScroll -= 1.0F;
            this.prevWindScroll -= 1.0F;
        }
        this.prevWindSpin = this.windSpin;
        this.windSpin += this.windSpeed * 6.0F;
        if (this.windSpin > Mth.TWO_PI) {
            this.windSpin -= Mth.TWO_PI;
            this.prevWindSpin -= Mth.TWO_PI;
        }

        this.emitDust();
    }

    private void emitDust() {
        BlockState ground = this.level().getBlockState(this.blockPosition().below());
        boolean dying = this.deathTime > 0;
        float growth = this.getGrowth(1.0F);
        int groundCount = dying ? (this.deathTime == 1 ? 30 : 0) : (this.isAngry() ? 3 : 1) + (growth < 1.0F ? 3 : 0);
        if (!ground.isAir() && ground.getRenderShape() != RenderShape.INVISIBLE) {
            BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, ground);
            for (int i = 0; i < groundCount; i++) {
                double angle = this.random.nextDouble() * Mth.TWO_PI;
                double radius = 0.3D + this.random.nextDouble() * 0.5D;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                double out = dying ? 0.25D : 0.0D;
                this.level().addParticle(option, this.getX() + cos * radius, this.getY() + 0.05D, this.getZ() + sin * radius, -sin * 0.2D + cos * out, 0.12D + this.random.nextDouble() * 0.1D, cos * 0.2D + sin * out);
            }
        }
        int swirlCount = dying ? (this.deathTime == 1 ? 24 : 0) : this.random.nextFloat() < (this.isAngry() ? 0.9F : 0.5F) * growth ? 1 + (this.isAngry() ? 1 : 0) : 0;
        for (int i = 0; i < swirlCount; i++) {
            double height = dying ? this.random.nextDouble() * this.getBbHeight() : this.random.nextDouble() * 0.4D;
            double radius = dying ? 0.6D + this.random.nextDouble() * 0.6D : 0.25D + this.random.nextDouble() * 0.2D;
            double rise = dying ? 0.0D : 0.04D + this.random.nextDouble() * 0.03D;
            this.level().addParticle(ParticleTypeRegistry.DUST_SWIRL.get(), this.getX(), this.getY() + height, this.getZ(), radius, rise, this.random.nextDouble() * Mth.TWO_PI);
        }
    }

    public boolean isAngry() {
        return this.entityData.get(ANGRY);
    }

    public float getGrowth(float partialTick) {
        float t = Mth.clamp((this.level().getGameTime() - this.entityData.get(BORN) + partialTick) / GROW_TICKS, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public float getLeanX(float partialTick) {
        return Mth.lerp(partialTick, this.prevLeanX, this.leanX);
    }

    public float getLeanZ(float partialTick) {
        return Mth.lerp(partialTick, this.prevLeanZ, this.leanZ);
    }

    public float getWindScroll(float partialTick) {
        return Mth.lerp(partialTick, this.prevWindScroll, this.windScroll);
    }

    public float getWindSpin(float partialTick) {
        return Mth.lerp(partialTick, this.prevWindSpin, this.windSpin);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.entityData.set(ANGRY, this.getTarget() != null);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SHOOT_EVENT) {
            this.shootAnimationState.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public void startShooting() {
        this.level().broadcastEntityEvent(this, SHOOT_EVENT);
        this.playSound(SoundEvents.BREEZE_INHALE, 1.0F, 0.8F + this.random.nextFloat() * 0.2F);
    }

    public void shootAt(LivingEntity target) {
        DustCharge charge = new DustCharge(this, this.level());
        double x = target.getX() - this.getX();
        double y = target.getY(target.isPassenger() ? 0.8D : 0.3D) - charge.getY();
        double z = target.getZ() - this.getZ();
        charge.shoot(x, y, z, CHARGE_SPEED, 5 - this.level().getDifficulty().getId() * 4);
        this.level().addFreshEntity(charge);
        this.playSound(SoundEvents.BREEZE_SHOOT, 1.5F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    public double getSnoutY() {
        return this.getEyeY() - 0.4D;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.getEntity() instanceof DustDevil || super.isInvulnerableTo(source);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BREEZE_IDLE_GROUND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BREEZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BREEZE_DEATH;
    }
}
