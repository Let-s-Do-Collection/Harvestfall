package net.satisfy.harvestfall.core.entity;

import net.minecraft.nbt.CompoundTag;
import net.satisfy.harvestfall.client.sound.OccludedSounds;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RavingPillager extends AbstractIllager {
    private static final double LOOK_RANGE = 32.0D;
    private static final float LOOK_SPEED = 30.0F;
    private static final float TURN_SPEED = 15.0F;
    private static final int JUMP_CHANCE = 60;
    private static final int SEARCH_INTERVAL = 20;
    private static final float TORCH_CHANCE = 0.1F;
    private static final float CHEER_VOLUME = 0.3F;
    private static final int CHEER_INTERVAL = 240;
    private static final double WAIT_LOOK_RANGE = 6.0D;
    private static final byte CHEER_EVENT = 90;
    private static final byte AMBIENT_EVENT = 91;
    private static final EntityDataAccessor<Boolean> WAITING = SynchedEntityData.defineId(RavingPillager.class, EntityDataSerializers.BOOLEAN);

    private @Nullable Entity focus;

    public RavingPillager(EntityType<? extends RavingPillager> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCanJoinRaid(false);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getRavingPillagerHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WAITING, false);
    }

    public boolean isWaiting() {
        return this.entityData.get(WAITING);
    }

    public void setWaiting(boolean waiting) {
        this.entityData.set(WAITING, waiting);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Waiting", this.isWaiting());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setWaiting(tag.getBoolean("Waiting"));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isWaiting()) {
            if (this.focus == null || !this.focus.isAlive() || this.tickCount % SEARCH_INTERVAL == 0) {
                this.focus = this.level().getNearestPlayer(this, WAIT_LOOK_RANGE);
            }
            if (this.focus != null) {
                this.getLookControl().setLookAt(this.focus, LOOK_SPEED * 0.3F, LOOK_SPEED);
            }
            return;
        }
        if (this.focus == null || !this.focus.isAlive() || this.tickCount % SEARCH_INTERVAL == 0) {
            this.focus = this.level().getNearestEntity(BigCheese.class, TargetingConditions.forNonCombat().ignoreLineOfSight(), this, this.getX(), this.getY(), this.getZ(), this.getBoundingBox().inflate(LOOK_RANGE));
            if (this.focus == null) {
                this.focus = this.level().getNearestPlayer(this, LOOK_RANGE);
            }
        }
        Entity focus = this.focus;
        if (focus != null) {
            this.getLookControl().setLookAt(focus, LOOK_SPEED, LOOK_SPEED);
            float wanted = (float) (Mth.atan2(focus.getZ() - this.getZ(), focus.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), wanted, TURN_SPEED));
            this.yBodyRot = this.getYRot();
        }
        if (this.onGround() && this.random.nextInt(JUMP_CHANCE) == 0) {
            this.getJumpControl().jump();
        }
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        if (this.random.nextFloat() < TORCH_CHANCE) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.REDSTONE_TORCH));
        }
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        return data;
    }

    public int trait(int salt, int options) {
        return Math.floorMod(Mth.murmurHash3Mixer(this.getUUID().hashCode() * 31 + salt), options);
    }

    @Override
    public @NotNull IllagerArmPose getArmPose() {
        return IllagerArmPose.CELEBRATING;
    }

    @Override
    public void travel(@NotNull Vec3 movement) {
        super.travel(new Vec3(0.0D, movement.y, 0.0D));
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        return (PlatformHelper.isRavingPillagerDamageEnabled() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) && super.hurt(source, amount);
    }

    @Override
    public boolean isPickable() {
        return PlatformHelper.isRavingPillagerDamageEnabled();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    public boolean canJoinPatrol() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void applyRaidBuffs(@NotNull ServerLevel level, int wave, boolean unused) {
    }

    @Override
    public @NotNull SoundEvent getCelebrateSound() {
        return SoundEvents.PILLAGER_CELEBRATE;
    }

    @Override
    protected float getSoundVolume() {
        return CHEER_VOLUME;
    }

    @Override
    public int getAmbientSoundInterval() {
        return CHEER_INTERVAL;
    }

    @Override
    public void playAmbientSound() {
        if (!this.level().isClientSide() && !this.isSilent()) {
            this.level().broadcastEntityEvent(this, this.isWaiting() ? AMBIENT_EVENT : CHEER_EVENT);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == CHEER_EVENT) {
            OccludedSounds.cheer(this, this.getSoundVolume());
        } else if (id == AMBIENT_EVENT) {
            OccludedSounds.play(this, SoundEvents.PILLAGER_AMBIENT, this.getSoundSource(), this.getSoundVolume(), this.getVoicePitch());
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isWaiting() ? SoundEvents.PILLAGER_AMBIENT : SoundEvents.PILLAGER_CELEBRATE;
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
