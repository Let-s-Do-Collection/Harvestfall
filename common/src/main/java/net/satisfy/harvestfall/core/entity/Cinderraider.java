package net.satisfy.harvestfall.core.entity;

import net.satisfy.harvestfall.platform.PlatformHelper;
import net.satisfy.harvestfall.core.registry.EnchantmentRegistry;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ServerLevelAccessor;
import net.satisfy.harvestfall.core.entity.ai.CinderraiderHealGoal;
import net.satisfy.harvestfall.core.entity.ai.RetreatAndEatGoal;
import net.satisfy.harvestfall.core.entity.ai.CinderraiderCastGoal;
import net.satisfy.harvestfall.core.entity.ai.CinderraiderFollowPatrolGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class Cinderraider extends Monster {
    public static final byte ACTION_NONE = 0;
    public static final byte ACTION_CAST = 1;
    public static final byte ACTION_RING = 2;
    public static final int CAST_LENGTH = 34;
    public static final int CAST_RELEASE_TICK = 24;
    private static final int INTERRUPT_DAZE = 50;
    public static final int RING_LENGTH = 18;
    public static final int RING_IMPACT_TICK = 10;
    private static final double RING_RADIUS = 4.0D;
    private static final int VANISH_COOLDOWN = 20 * 20;
    private static final float VANISH_HEALTH = 0.4F;

    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(Cinderraider.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> HEALER = SynchedEntityData.defineId(Cinderraider.class, EntityDataSerializers.BOOLEAN);


    private int actionTicks;
    private int vanishCooldown;
    @Nullable
    private static final double PATROL_DESPAWN_DISTANCE = 16384.0D;
    private UUID patrolLeaderId;

    public Cinderraider(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getCinderraiderHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, PlatformHelper.getCinderraiderAttackDamage())
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RetreatAndEatGoal(this, () -> this.vanishCooldown > 0 && this.getAction() == ACTION_NONE));
        this.goalSelector.addGoal(2, new CinderraiderHealGoal(this));
        this.goalSelector.addGoal(3, new CinderraiderCastGoal(this));
        this.goalSelector.addGoal(4, new CinderraiderFollowPatrolGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class, Cinderraider.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(HarvestBrawlStars.TARGET_PRIORITY, HarvestBrawlStars.brawlTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, ACTION_NONE);
        builder.define(HEALER, false);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (ACTION.equals(accessor)) {
            this.actionTicks = 0;
        }
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.entityData.set(HEALER, level.getRandom().nextFloat() < DifficultyScale.chance(this.level(), PlatformHelper.getCinderraiderHealerChance()));
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    public boolean isHealer() {
        return this.entityData.get(HEALER);
    }

    public void setHealer(boolean healer) {
        this.entityData.set(HEALER, healer);
    }

    public void setBouncer() {
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.LANTERN));
        this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
    }

    public void throwHealing(LivingEntity target) {
        ThrownPotion potion = new ThrownPotion(this.level(), this);
        potion.setItem(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.HEALING));
        if (target == this) {
            potion.setPos(this.getX(), this.getY() + 0.3D, this.getZ());
            potion.shoot(0.0D, -1.0D, 0.0D, 0.3F, 0.0F);
        } else {
            double dx = target.getX() + target.getDeltaMovement().x - this.getX();
            double dy = target.getY() - 0.5D - this.getEyeY() + 1.1D;
            double dz = target.getZ() + target.getDeltaMovement().z - this.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            potion.setXRot(potion.getXRot() + 20.0F);
            potion.shoot(dx, dy + horizontal * 0.2D, dz, 0.75F, 4.0F);
        }
        this.level().addFreshEntity(potion);
        this.playSound(SoundEvents.WITCH_THROW, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
    }

    public byte getAction() {
        return this.entityData.get(ACTION);
    }

    public boolean isBusy() {
        return getAction() != ACTION_NONE;
    }

    public boolean isCasting() {
        return getAction() == ACTION_CAST;
    }

    public int getActionTicks() {
        return this.actionTicks;
    }

    public boolean isDazed() {
        return this.hasEffect(MobEffectRegistry.holder(MobEffectRegistry.CONCUSSED));
    }

    public void startCast() {
        if (isDazed()) {
            return;
        }
        this.entityData.set(ACTION, ACTION_CAST);
        this.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.0F, 0.8F + this.random.nextFloat() * 0.2F);
    }

    public void startRing() {
        if (isDazed()) {
            return;
        }
        this.entityData.set(ACTION, ACTION_RING);
        this.playSound(SoundEvents.BLAZE_AMBIENT, 1.0F, 0.6F);
    }

    public void stopAction() {
        this.entityData.set(ACTION, ACTION_NONE);
    }

    public @Nullable UUID getPatrolLeaderId() {
        return this.patrolLeaderId;
    }

    public void setPatrolLeaderId(@Nullable UUID id) {
        this.patrolLeaderId = id;
    }

    public @Nullable Raider findPatrolLeader() {
        if (this.patrolLeaderId == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity entity = serverLevel.getEntity(this.patrolLeaderId);
        if (entity instanceof Raider leader && leader.isAlive()) {
            return leader;
        }
        Raider successor = Raider.findSuccessor(this, this.patrolLeaderId);
        this.patrolLeaderId = successor != null ? successor.getUUID() : null;
        return successor;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return this.patrolLeaderId == null || distance > PATROL_DESPAWN_DISTANCE;
    }

    @Override
    public void travel(@NotNull Vec3 movement) {
        super.travel(isBusy() ? new Vec3(0.0D, movement.y, 0.0D) : movement);
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        return this.isDeadOrDying() ? animStep : super.tickHeadTurn(yRot, animStep);
    }

    @Override
    protected void tickDeath() {
        HumanoidDeath.tick(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (isBusy()) {
            this.actionTicks++;
        }
        if (this.level().isClientSide()) {
            byte action = getAction();
            if (action == ACTION_CAST && isHealer()) {
                healParticles();
            } else if (action == ACTION_CAST) {
                castParticles();
            } else if (action == ACTION_RING) {
                ringParticles();
            }
            return;
        }
        if (HarvestBrawlStars.hasLostTarget(this)) {
            this.setTarget(null);
        }
        this.setAggressive(this.getTarget() != null);
        if (this.vanishCooldown > 0) {
            this.vanishCooldown--;
        }
        if (getAction() == ACTION_RING) {
            if (this.actionTicks == RING_IMPACT_TICK) {
                emberRing();
            }
            if (this.actionTicks >= RING_LENGTH) {
                stopAction();
            }
        }
    }

    private void ringParticles() {
        if (this.actionTicks < RING_IMPACT_TICK) {
            for (int i = 0; i < 2; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double radius = 0.4D + this.random.nextDouble() * 0.4D;
                this.level().addParticle(ParticleTypes.FLAME, this.getX() + Math.cos(angle) * radius, this.getY() + 0.1D, this.getZ() + Math.sin(angle) * radius, 0.0D, 0.06D, 0.0D);
            }
        }
    }

    private void emberRing() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (int i = 0; i < 48; i++) {
            double angle = i / 48.0D * Math.PI * 2.0D;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            serverLevel.sendParticles(ParticleTypes.FLAME, this.getX() + cos * 0.6D, this.getY() + 0.15D, this.getZ() + sin * 0.6D, 0, cos, 0.02D, sin, 0.35D);
            if (i % 3 == 0) {
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX() + cos * 0.8D, this.getY() + 0.2D, this.getZ() + sin * 0.8D, 0, cos, 0.05D, sin, 0.2D);
            }
        }
        serverLevel.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3D, this.getZ(), 10, 0.6D, 0.1D, 0.6D, 0.0D);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 1.4F);
        this.playSound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.7F);
        AABB area = this.getBoundingBox().inflate(RING_RADIUS, 1.0D, RING_RADIUS);
        for (LivingEntity entity : serverLevel.getEntitiesOfClass(LivingEntity.class, area, candidate -> candidate != this && !(candidate instanceof Raider) && !(candidate instanceof Cinderraider) && candidate.isAlive())) {
            double distance = entity.distanceTo(this);
            if (distance > RING_RADIUS + 0.5D) {
                continue;
            }
            Vec3 push = entity.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            double strength = 1.4D * (1.0D - distance / (RING_RADIUS + 1.0D)) + 0.4D;
            if (entity.hurt(this.damageSources().indirectMagic(this, this), PlatformHelper.getCinderraiderRingDamage())) {
                entity.igniteForTicks(60);
            }
            entity.push(push.x * strength, 0.45D, push.z * strength);
            entity.hurtMarked = true;
        }
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (HarvestBrawlStars.isPillager(source.getEntity())) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide() && this.isAlive() && isCasting() && Weaknesses.isMeleeAxe(source)) {
            stopAction();
            this.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.CONCUSSED), MobEffectRegistry.duration(MobEffectRegistry.CONCUSSED, INTERRUPT_DAZE), 0, false, false, true), source.getEntity());
            this.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 0.5F);
        }
        if (hurt && !this.level().isClientSide() && this.isAlive() && this.vanishCooldown <= 0 && getAction() != ACTION_RING && this.getHealth() <= this.getMaxHealth() * VANISH_HEALTH) {
            ashVeil();
        }
        return hurt;
    }

    private void ashVeil() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double fromX = this.getX();
        double fromY = this.getY();
        double fromZ = this.getZ();
        boolean moved = false;
        for (int attempt = 0; attempt < 16 && !moved; attempt++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = 6.0D + this.random.nextDouble() * 5.0D;
            double x = fromX + Math.cos(angle) * distance;
            double z = fromZ + Math.sin(angle) * distance;
            moved = this.randomTeleport(x, fromY + this.random.nextInt(5) - 2, z, false);
        }
        if (!moved) {
            return;
        }
        this.vanishCooldown = DifficultyScale.duration(this.level(), VANISH_COOLDOWN, 1.5D, 0.7D);
        stopAction();
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, fromX, fromY + 1.0D, fromZ, 40, 0.5D, 0.8D, 0.5D, 0.03D);
        serverLevel.sendParticles(ParticleTypes.ASH, fromX, fromY + 1.0D, fromZ, 60, 0.8D, 1.0D, 0.8D, 0.02D);
        serverLevel.sendParticles(ParticleTypes.FLAME, fromX, fromY + 0.5D, fromZ, 16, 0.4D, 0.4D, 0.4D, 0.04D);
        serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.0D, this.getZ(), 20, 0.3D, 0.6D, 0.3D, 0.02D);
        serverLevel.playSound(null, BlockPos.containing(fromX, fromY, fromZ), SoundEvents.FIRE_EXTINGUISH, this.getSoundSource(), 1.0F, 0.8F);
        this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 50, 0, false, false));
    }

@Override
    public boolean isInvisibleTo(Player player) {
        if (EnchantmentRegistry.hasTruesight(player)) {
            return false;
        }
        return super.isInvisibleTo(player);
    }

    private void healParticles() {
        if (this.actionTicks < CAST_RELEASE_TICK) {
            for (int i = 0; i < 2; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getX() + Math.cos(angle) * 0.6D, this.getY() + 0.4D + this.random.nextDouble() * 1.6D, this.getZ() + Math.sin(angle) * 0.6D, 0.0D, 0.05D, 0.0D);
            }
        } else if (this.actionTicks == CAST_RELEASE_TICK) {
            for (int i = 0; i < 12; i++) {
                this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.8D, this.getZ(), (this.random.nextDouble() - 0.5D) * 0.2D, this.random.nextDouble() * 0.15D, (this.random.nextDouble() - 0.5D) * 0.2D);
            }
        }
    }

    private void castParticles() {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double sideX = Mth.cos(yaw);
        double sideZ = Mth.sin(yaw);
        double forwardX = -Mth.sin(yaw);
        double forwardZ = Mth.cos(yaw);
        if (this.actionTicks < CAST_RELEASE_TICK) {
            float progress = this.actionTicks / (float) CAST_RELEASE_TICK;
            double spread = 0.75D - progress * 0.45D;
            double height = 1.6D + progress * 0.7D;
            for (int side = -1; side <= 1; side += 2) {
                double angle = this.tickCount * 0.6D + side;
                double hx = this.getX() + sideX * spread * side + forwardX * 0.25D;
                double hz = this.getZ() + sideZ * spread * side + forwardZ * 0.25D;
                double ox = Math.cos(angle) * 0.18D;
                double oz = Math.sin(angle) * 0.18D;
                this.level().addParticle(ParticleTypes.FLAME, hx + ox, this.getY() + height, hz + oz, 0.0D, 0.02D, 0.0D);
                if (this.random.nextInt(3) == 0) {
                    this.level().addParticle(ParticleTypes.SMOKE, hx, this.getY() + height + 0.15D, hz, 0.0D, 0.03D, 0.0D);
                }
            }
            if (progress > 0.5F && this.random.nextInt(2) == 0) {
                double cx = this.getX() + forwardX * 0.5D;
                double cz = this.getZ() + forwardZ * 0.5D;
                this.level().addParticle(ParticleTypes.LAVA, cx, this.getY() + 2.3D, cz, 0.0D, 0.0D, 0.0D);
            }
        } else if (this.actionTicks == CAST_RELEASE_TICK) {
            for (int i = 0; i < 24; i++) {
                double speed = 0.15D + this.random.nextDouble() * 0.2D;
                double vx = forwardX * speed + (this.random.nextDouble() - 0.5D) * 0.15D;
                double vz = forwardZ * speed + (this.random.nextDouble() - 0.5D) * 0.15D;
                this.level().addParticle(ParticleTypes.FLAME, this.getX() + forwardX * 0.6D, this.getY() + 1.6D, this.getZ() + forwardZ * 0.6D, vx, (this.random.nextDouble() - 0.3D) * 0.1D, vz);
            }
        }
    }

    public void releaseFireballs(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 origin = new Vec3(this.getX() - Mth.sin(yaw) * 0.6D, this.getY() + 1.7D, this.getZ() + Mth.cos(yaw) * 0.6D);
        for (int i = -1; i <= 1; i++) {
            serverLevel.addFreshEntity(new CinderBolt(serverLevel, this, target, origin, 0.32D, i * 2.1D));
        }
        this.playSound(SoundEvents.BLAZE_SHOOT, 1.2F, 0.8F + this.random.nextFloat() * 0.2F);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Healer", isHealer());
        if (this.patrolLeaderId != null) {
            tag.putUUID("PatrolLeaderId", this.patrolLeaderId);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(HEALER, tag.getBoolean("Healer"));
        this.patrolLeaderId = tag.hasUUID("PatrolLeaderId") ? tag.getUUID("PatrolLeaderId") : null;
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return HarvestBrawlStars.isPillager(entity) || super.isAlliedTo(entity);
    }
}
