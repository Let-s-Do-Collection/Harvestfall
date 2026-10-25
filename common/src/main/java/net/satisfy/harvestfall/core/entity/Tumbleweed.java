package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class Tumbleweed extends Entity {
    private static final int MAX_AGE = 20 * 60;
    private static final int MAX_STUCK = 40;
    private static final double GRAVITY = 0.04D;
    private static final double RADIUS = 0.45D;
    private int age;
    private int stuck;
    private float speed = 0.16F;
    public float roll;
    public float rollO;
    public float squash;
    public float squashO;
    private float squashVelocity;
    private double fallSpeed;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private float lerpYRot;

    public Tumbleweed(EntityType<? extends Tumbleweed> type, Level level) {
        super(type, level);
    }

    public void setWind(float yaw, float speed) {
        this.setYRot(yaw);
        this.yRotO = yaw;
        this.speed = speed;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        this.rollO = this.roll;
        if (!this.level().isClientSide) {
            this.age++;
            if (this.age > MAX_AGE || this.isInWater() || this.isInLava() || this.stuck > MAX_STUCK) {
                this.crumble();
                return;
            }
            float yaw = this.getYRot() + (this.random.nextFloat() - 0.5F) * 4.0F;
            this.setYRot(yaw);
            double windX = -Mth.sin(yaw * Mth.DEG_TO_RAD) * this.speed;
            double windZ = Mth.cos(yaw * Mth.DEG_TO_RAD) * this.speed;
            Vec3 motion = this.getDeltaMovement();
            double motionY = motion.y - GRAVITY;
            if (this.onGround() && motionY <= 0.0D) {
                motionY = this.random.nextFloat() < 0.35F ? 0.25D + this.random.nextFloat() * 0.25D : 0.08D;
            }
            if (this.horizontalCollision && this.onGround()) {
                motionY = 0.45D;
                this.stuck++;
            } else if (!this.horizontalCollision) {
                this.stuck = Math.max(0, this.stuck - 1);
            }
            this.setDeltaMovement(Mth.lerp(0.2D, motion.x, windX), motionY, Mth.lerp(0.2D, motion.z, windZ));
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.98D, 0.98D, 0.98D));
        } else {
            if (this.lerpSteps > 0) {
                double step = this.lerpSteps;
                this.setPos(this.getX() + (this.lerpX - this.getX()) / step, this.getY() + (this.lerpY - this.getY()) / step, this.getZ() + (this.lerpZ - this.getZ()) / step);
                this.setYRot(Mth.rotLerp(1.0F / this.lerpSteps, this.getYRot(), this.lerpYRot));
                this.lerpSteps--;
            }
            double moved = Math.sqrt(Mth.square(this.getX() - this.xo) + Mth.square(this.getZ() - this.zo));
            this.roll += (float) (moved / RADIUS) * Mth.RAD_TO_DEG;
            double dy = this.getY() - this.yo;
            if (this.fallSpeed < -0.05D && dy > -0.01D) {
                this.squashVelocity += (float) Math.min(0.5D, -this.fallSpeed * 2.0D);
            } else if (this.fallSpeed <= 0.01D && dy > 0.15D) {
                this.squashVelocity -= 0.12F;
            }
            this.fallSpeed = dy;
            this.squashO = this.squash;
            this.squashVelocity = (this.squashVelocity - this.squash * 0.3F) * 0.72F;
            this.squash = Mth.clamp(this.squash + this.squashVelocity, -0.4F, 0.6F);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYRot = yRot;
        this.lerpSteps = steps + 1;
    }

    @Override
    public double lerpTargetX() {
        return this.lerpSteps > 0 ? this.lerpX : this.getX();
    }

    @Override
    public double lerpTargetY() {
        return this.lerpSteps > 0 ? this.lerpY : this.getY();
    }

    @Override
    public double lerpTargetZ() {
        return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return this.lerpSteps > 0 ? this.lerpYRot : this.getYRot();
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (!this.level().isClientSide && !this.isRemoved()) {
            this.crumble();
        }
        return true;
    }

    private void crumble() {
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEAD_BUSH.defaultBlockState()), this.getX(), this.getY() + 0.4D, this.getZ(), 16, 0.3D, 0.3D, 0.3D, 0.05D);
            server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.AMBIENT, 0.8F, 0.8F + this.random.nextFloat() * 0.3F);
        }
        this.discard();
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        this.age = tag.getInt("Age");
        this.speed = tag.contains("Speed") ? tag.getFloat("Speed") : this.speed;
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putInt("Age", this.age);
        tag.putFloat("Speed", this.speed);
    }
}
