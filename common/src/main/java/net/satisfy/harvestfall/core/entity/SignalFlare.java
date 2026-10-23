package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class SignalFlare extends ThrowableItemProjectile {
    private static final double ASCENT_SPEED = 1.4D;
    private static final double FORWARD_SPEED = 0.3D;
    private static final double ARC_GRAVITY = 0.03D;
    private static final double DIVE_GRAVITY = 0.006D;
    private static final double DIVE_SPEED = -0.1D;
    private static final int MAX_AGE = 20 * 40;
    private static final EntityDataAccessor<Boolean> BURST = SynchedEntityData.defineId(SignalFlare.class, EntityDataSerializers.BOOLEAN);

    public SignalFlare(EntityType<? extends SignalFlare> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public SignalFlare(Level level, LivingEntity owner) {
        super(EntityTypeRegistry.SIGNAL_FLARE.get(), owner, level);
        this.setNoGravity(true);
        this.setPos(owner.getX(), owner.getEyeY(), owner.getZ());
        Vec3 forward = new Vec3(owner.getLookAngle().x, 0.0D, owner.getLookAngle().z);
        forward = forward.lengthSqr() < 1.0E-4D ? Vec3.ZERO : forward.normalize().scale(FORWARD_SPEED);
        this.setDeltaMovement(forward.x, ASCENT_SPEED, forward.z);
    }

    public static SignalFlare launch(Level level, LivingEntity owner) {
        SignalFlare flare = new SignalFlare(level, owner);
        level.addFreshEntity(flare);
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 0.6F, 1.8F);
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.NEUTRAL, 3.0F, 0.9F);
        return flare;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BURST, false);
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return ObjectRegistry.FLARE_GUN.get();
    }

    public boolean isBurst() {
        return this.entityData.get(BURST);
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.level();
        if (level.isClientSide()) {
            spawnTrail(level);
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        if (!isBurst()) {
            this.setDeltaMovement(motion.x, motion.y - ARC_GRAVITY, motion.z);
            if (motion.y <= 0.0D) {
                burst((ServerLevel) level);
            }
        } else {
            this.setDeltaMovement(motion.x * 0.97D, Math.max(DIVE_SPEED, motion.y - DIVE_GRAVITY), motion.z * 0.97D);
            light(level);
        }
        if (this.tickCount > MAX_AGE || this.isInWater()) {
            this.discard();
        }
    }

    private void spawnTrail(Level level) {
        if (isBurst()) {
            level.addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0.0D, -0.02D, 0.0D);
            if (this.random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
            if (this.random.nextInt(2) == 0) {
                level.addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.2D, this.getZ(), 0.0D, 0.03D, 0.0D);
            }
        } else {
            level.addParticle(ParticleTypes.FIREWORK, this.getX(), this.getY() - 0.3D, this.getZ(), this.random.nextGaussian() * 0.03D, -0.1D, this.random.nextGaussian() * 0.03D);
            level.addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() - 0.3D, this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    private void burst(ServerLevel level) {
        this.entityData.set(BURST, true);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIREWORK_ROCKET_BLAST_FAR, SoundSource.HOSTILE, 4.0F, 0.8F);
        level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 40, 0.4D, 0.4D, 0.4D, 0.15D);
    }

    private void light(Level level) {
        BlockPos pos = this.blockPosition();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() && !state.is(ObjectRegistry.TORCH_LIGHT.get())) {
            level.setBlock(pos, ObjectRegistry.TORCH_LIGHT.get().defaultBlockState(), 3);
        }
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        if (result.getType() == HitResult.Type.ENTITY) {
            return;
        }
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.5F, 1.2F);
            this.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Burst", isBurst());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(BURST, tag.getBoolean("Burst"));
    }
}
