package net.satisfy.harvestfall.core.entity;

import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CinderBolt extends ThrowableProjectile implements ItemSupplier {
    private static final double SPEED = 0.55D;
    private static final double HOMING = 0.08D;
    private static final double WAVE_FREQUENCY = 0.32D;
    private static final int LIFETIME = 100;
    private static final int BURN_TICKS = 100;

    @Nullable
    private LivingEntity target;
    private Vec3 heading = Vec3.ZERO;
    private double amplitude;
    private double phase;
    private int life;

    public CinderBolt(EntityType<? extends CinderBolt> type, Level level) {
        super(type, level);
    }

    public CinderBolt(Level level, LivingEntity owner, LivingEntity target, Vec3 origin, double amplitude, double phase) {
        this(EntityTypeRegistry.CINDER_BOLT.get(), level);
        this.setOwner(owner);
        this.target = target;
        this.amplitude = amplitude;
        this.phase = phase;
        this.setPos(origin);
        this.heading = target.getEyePosition().subtract(origin).normalize();
        this.setDeltaMovement(this.heading.scale(SPEED));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide()) {
            steer();
        }
        super.tick();
        if (this.isRemoved()) {
            return;
        }
        if (this.level().isClientSide()) {
            trail();
        } else if (++this.life > LIFETIME) {
            fizzle();
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0D;
    }

    private void steer() {
        if (this.target != null && this.target.isAlive()) {
            Vec3 wanted = this.target.getEyePosition().subtract(this.position()).normalize();
            this.heading = this.heading.add(wanted.subtract(this.heading).scale(HOMING)).normalize();
        }
        Vec3 side = new Vec3(-this.heading.z, 0.0D, this.heading.x);
        if (side.lengthSqr() < 1.0E-4D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        }
        side = side.normalize();
        double fade = Math.min(1.0D, this.life / 6.0D) * Math.max(0.25D, 1.0D - this.life / 60.0D);
        double sway = Mth.cos((float) (this.life * WAVE_FREQUENCY + this.phase)) * this.amplitude * fade;
        this.setDeltaMovement(this.heading.scale(SPEED).add(side.scale(sway)));
        this.hasImpulse = true;
    }

    private void trail() {
        this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 0.15D, this.getZ(), 0.0D, 0.0D, 0.0D);
        if (this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.15D, this.getZ(), 0.0D, 0.01D, 0.0D);
        }
        if (this.random.nextInt(6) == 0) {
            this.level().addParticle(ParticleTypes.LAVA, this.getX(), this.getY() + 0.15D, this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected boolean canHitEntity(@NotNull Entity entity) {
        return super.canHitEntity(entity) && !(entity instanceof Cinderraider) && !(entity instanceof Outlaw) && !(entity instanceof CinderBolt);
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        Entity entity = result.getEntity();
        Entity owner = this.getOwner();
        if (entity.hurt(new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FIREBALL), this, owner), PlatformHelper.getCinderraiderBoltDamage())) {
            entity.igniteForTicks(BURN_TICKS);
        }
        fizzle();
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        super.onHitBlock(result);
        fizzle();
    }

    private void fizzle() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.15D, this.getZ(), 14, 0.15D, 0.15D, 0.15D, 0.06D);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.15D, this.getZ(), 4, 0.1D, 0.1D, 0.1D, 0.02D);
            this.playSound(SoundEvents.FIRECHARGE_USE, 0.8F, 1.2F + this.random.nextFloat() * 0.3F);
        }
        this.discard();
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        return false;
    }

    @Override
    public @NotNull ItemStack getItem() {
        return new ItemStack(Items.FIRE_CHARGE);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", this.life);
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.life = tag.getInt("Life");
    }
}
