package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.entity.ai.AnimationAttackGoal;
import net.satisfy.harvestfall.core.registry.EnchantmentRegistry;
import net.satisfy.foundation.entity.ai.AttackAnimationMob;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.sound.OccludedSounds;
import net.satisfy.harvestfall.core.effect.BleedingEffect;
import net.satisfy.harvestfall.core.entity.ai.RaiderAmbushGoal;
import net.satisfy.harvestfall.core.entity.ai.RaiderPatrolGoal;
import net.satisfy.harvestfall.core.entity.ai.RaiderRangedStrikeGoal;
import net.satisfy.harvestfall.core.entity.ai.RaiderSignalFlareGoal;
import net.satisfy.harvestfall.core.entity.ai.RetreatAndEatGoal;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.structure.MineTracker;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.util.TorchLight;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class Outlaw extends Monster implements AttackAnimationMob, RangedAttackMob {
    public static final byte ACTION_NONE = 0;
    public static final byte ACTION_ATTACK = 1;
    public static final byte ACTION_CRITICAL = 2;
    public static final byte ACTION_RANGED = 3;
    private static final byte REVEAL_EVENT = 90;
    public static final int ATTACK_LENGTH = 15;
    public static final int ATTACK_HIT_TICK = 8;
    private static final AttributeModifier CRITICAL_BONUS = new AttributeModifier(Harvestfall.identifier("outlaw_critical"), 0.5D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private static final float STEALTH_PITCH = 1.7F;
    private static final double SHIMMER_RANGE = 8.0D;
    private static final int RUSTLE_CHANCE = 12;
    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(Outlaw.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> HIDDEN = SynchedEntityData.defineId(Outlaw.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ARCHER = SynchedEntityData.defineId(Outlaw.class, EntityDataSerializers.BOOLEAN);
    private static final float ARCHER_CHANCE = 0.1F;

    private boolean bouncer;
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState criticalAnimationState = new AnimationState();
    public final AnimationState rangedAnimationState = new AnimationState();
    private float sneak;
    private int feintTicks;
    private float prevSneak;

    private static final double PATROL_REGROUP_RANGE = 24.0D;
    private static final double PATROL_DESPAWN_DISTANCE = 16384.0D;
    private boolean patrolLeader;
    private boolean prowler;
    private boolean signalFlareUsed;
    @Nullable
    private UUID patrolLeaderId;
    @Nullable
    private BlockPos patrolTarget;
    private boolean rangedStrikeUsed;

    public Outlaw(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getOutlawHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, PlatformHelper.getOutlawAttackDamage())
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, PlatformHelper.getOutlawArmor())
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RaiderAmbushGoal(this));
        this.goalSelector.addGoal(1, new RaiderSignalFlareGoal(this));
        this.goalSelector.addGoal(1, new RetreatAndEatGoal(this, () -> !this.isHidden() && (!this.isProwler() || this.isSignalFlareUsed())));
        this.goalSelector.addGoal(2, new RaiderRangedStrikeGoal(this));
        this.goalSelector.addGoal(3, new AnimationAttackGoal(this, 1.1D, true, ATTACK_LENGTH, ATTACK_HIT_TICK) {
            @Override
            public boolean canUse() {
                return !Outlaw.this.isArcher() && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new RangedBowAttackGoal<>(this, 1.0D, 30, 15.0F));
        this.goalSelector.addGoal(4, new RaiderPatrolGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Outlaw.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !Outlaw.this.isHidden() && super.canUse();
            }
        });
        this.targetSelector.addGoal(HarvestBrawlStars.TARGET_PRIORITY, HarvestBrawlStars.brawlTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, ACTION_NONE);
        builder.define(HIDDEN, false);
        builder.define(ARCHER, false);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        if (this.getType() == EntityTypeRegistry.OUTLAW.get() && level.getRandom().nextFloat() < ARCHER_CHANCE) {
            setArcher(true);
        }
        return data;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ObjectRegistry.BATTERED_AXE.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public boolean isArcher() {
        return this.entityData.get(ARCHER);
    }

    public void setArcher(boolean archer) {
        this.entityData.set(ARCHER, archer);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(archer ? Items.BOW : ObjectRegistry.BATTERED_AXE.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public void performRangedAttack(@NotNull LivingEntity target, float velocity) {
        AbstractArrow arrow = this.random.nextInt(10) == 0
                ? new ShockedArrow(this.level(), this, new ItemStack(ObjectRegistry.SHOCKED_ARROW.get()), this.getMainHandItem())
                : new Arrow(this.level(), this, new ItemStack(Items.ARROW), this.getMainHandItem());
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.3333D) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + distance * 0.2D, dz, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(arrow);
    }

    @Override
    protected void dropCustomDeathLoot(@NotNull ServerLevel level, @NotNull DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (isArcher()) {
            this.spawnAtLocation(new ItemStack(ObjectRegistry.SHOCKED_ARROW.get(), 1 + this.random.nextInt(2)));
        }
    }

    public boolean isBouncer() {
        return this.bouncer;
    }

    public void setBouncer(boolean bouncer) {
        this.bouncer = bouncer;
        if (bouncer) {
            this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.LANTERN));
            this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        }
    }

    protected void updateNightLight() {
        if (this.bouncer) {
            return;
        }
        boolean inMine = this.level() instanceof ServerLevel serverLevel && MineTracker.mineAt(serverLevel, this.blockPosition()) != null;
        ItemStack light = inMine ? (isArcher() ? ItemStack.EMPTY : new ItemStack(Items.SHIELD)) : HarvestBrawlStars.isNight(this.level()) ? new ItemStack((this.getUUID().getLeastSignificantBits() & 1L) == 0L ? ObjectRegistry.RAIDER_TORCH.get() : Items.LANTERN) : ItemStack.EMPTY;
        if (!ItemStack.isSameItem(this.getOffhandItem(), light)) {
            this.setItemSlot(EquipmentSlot.OFFHAND, light);
            this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        }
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
        if (this.level().isClientSide()) {
            setupAnimationStates();
        } else {
            if (HarvestBrawlStars.hasLostTarget(this)) {
                this.setTarget(null);
            }
            if (this.getTarget() == null) {
                rangedStrikeUsed = false;
            }
            if (this.tickCount % 20 == 0) {
                updateNightLight();
            }
            if (!isHidden()) {
                TorchLight.carry(this);
            } else if (prowler) {
                rustle();
            }
        }
    }

    private void setupAnimationStates() {
        if (this.feintTicks > 0) {
            this.feintTicks--;
        }
        byte action = getAction();
        boolean hidden = isHidden();
        this.attackAnimationState.animateWhen(action == ACTION_ATTACK, this.tickCount);
        this.criticalAnimationState.animateWhen(action == ACTION_CRITICAL, this.tickCount);
        this.rangedAnimationState.animateWhen(action == ACTION_RANGED, this.tickCount);
        this.prevSneak = this.sneak;
        this.sneak += ((hidden ? 1.0F : 0.0F) - this.sneak) * 0.15F;
    }

    protected float laughPitch() {
        return 0.85F + this.random.nextFloat() * 0.15F;
    }

    public float getFeint(float partialTick) {
        if (this.feintTicks <= 0) {
            return 0.0F;
        }
        float progress = 1.0F - Mth.clamp((this.feintTicks - partialTick) / AnimationAttackGoal.FEINT_TICKS, 0.0F, 1.0F);
        return Mth.sin(progress * Mth.PI);
    }

    public float getSneak(float partialTick) {
        return Mth.lerp(partialTick, this.prevSneak, this.sneak);
    }

    @Override
    protected void updateWalkAnimation(float partialTick) {
        float speed = this.getPose() == Pose.STANDING ? Math.min(partialTick * 6.0F, 1.0F) : 0.0F;
        this.walkAnimation.update(speed, 0.2F);
    }

    public byte getAction() {
        return this.entityData.get(ACTION);
    }

    public void setAction(byte action) {
        this.entityData.set(ACTION, action);
    }

    public boolean isHidden() {
        return this.entityData.get(HIDDEN);
    }

    public void setHidden(boolean hidden) {
        if (hidden != isHidden() && !this.level().isClientSide()) {
            playStealthSound();
        }
        this.entityData.set(HIDDEN, hidden);
    }

    public boolean isProwler() {
        return prowler;
    }

    public void setProwler(boolean prowler) {
        this.prowler = prowler;
    }

    public boolean isSignalFlareUsed() {
        return signalFlareUsed;
    }

    public void setSignalFlareUsed(boolean used) {
        this.signalFlareUsed = used;
    }

    private void rustle() {
        if (!this.walkAnimation.isMoving() || this.random.nextInt(RUSTLE_CHANCE) != 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockState state = serverLevel.getBlockState(this.blockPosition());
        if (!(state.getBlock() instanceof BushBlock)) {
            return;
        }
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), this.getX(), this.getY() + 0.5D, this.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.05D);
        serverLevel.playSound(null, this.blockPosition(), SoundEventRegistry.HAY_PILE_RUSTLE.get(), SoundSource.BLOCKS, 0.8F, 0.9F + this.random.nextFloat() * 0.3F);
    }

    private void playStealthSound() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEventRegistry.OUTLAW_STEALTH.get(), SoundSource.HOSTILE, 1.0F, STEALTH_PITCH);
    }

    public void reveal(@Nullable LivingEntity target) {
        if (!isHidden()) {
            return;
        }
        setHidden(false);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1.0D, this.getZ(), 16, 0.3D, 0.6D, 0.3D, 0.02D);
            serverLevel.broadcastEntityEvent(this, REVEAL_EVENT);
        }
        if (target != null && !(target instanceof Player player && (player.isCreative() || player.isSpectator()))) {
            this.setTarget(target);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == AnimationAttackGoal.FEINT_EVENT) {
            this.feintTicks = AnimationAttackGoal.FEINT_TICKS;
            OccludedSounds.play(this, SoundEventRegistry.OUTLAW_LAUGH.get(), SoundSource.HOSTILE, 1.0F, this.laughPitch());
        } else if (id == REVEAL_EVENT) {
            OccludedSounds.play(this, SoundEvents.VINDICATOR_CELEBRATE, SoundSource.HOSTILE, 1.0F, 1.0F);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean isInvisible() {
        return isHidden() || super.isInvisible();
    }

    @Override
    public boolean isInvisibleTo(Player player) {
        if (isHidden() && (EnchantmentRegistry.hasTruesight(player) || player.isCreative() || player.isSpectator() || this.distanceToSqr(player) < SHIMMER_RANGE * SHIMMER_RANGE)) {
            return false;
        }
        return super.isInvisibleTo(player);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (HarvestBrawlStars.isPillager(source.getEntity())) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide() && isHidden()) {
            reveal(source.getEntity() instanceof LivingEntity attacker ? attacker : null);
        }
        return hurt;
    }

    @Override
    public @Nullable LivingEntity getAttackTarget() {
        return getTarget();
    }

    @Override
    public void setAttacking(boolean attacking) {
        byte action = getAction();
        if (attacking && action != ACTION_ATTACK && action != ACTION_CRITICAL) {
            float chance = DifficultyScale.chance(this.level(), PlatformHelper.getOutlawCriticalChance());
            LivingEntity target = this.getTarget();
            if (target != null && target.isBlocking()) {
                chance = Math.min(1.0F, chance + 0.35F);
            }
            boolean critical = this.random.nextFloat() < chance;
            setAction(critical ? ACTION_CRITICAL : ACTION_ATTACK);
        } else if (!attacking && (action == ACTION_ATTACK || action == ACTION_CRITICAL)) {
            setAction(ACTION_NONE);
        }
    }

    @Override
    public void performAttack(LivingEntity target) {
        boolean critical = getAction() == ACTION_CRITICAL;
        if (!critical) {
            this.doHurtTarget(target);
            return;
        }
        AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.addOrReplacePermanentModifier(CRITICAL_BONUS);
        }
        this.doHurtTarget(target);
        if (damage != null) {
            damage.removeModifier(CRITICAL_BONUS.id());
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5D), target.getZ(), 12, 0.3D, 0.4D, 0.3D, 0.2D);
            serverLevel.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.0F, 0.9F);
        }
        if (target.isAlive() && !BleedingEffect.isProtected(target)) {
            target.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.BLEEDING), DifficultyScale.duration(this.level(), PlatformHelper.getBleedingEffectDuration(), 0.5D, 1.5D), 0, false, false, true), this);
        }
    }

    public boolean isRangedStrikeUsed() {
        return rangedStrikeUsed;
    }

    public void setRangedStrikeUsed(boolean used) {
        this.rangedStrikeUsed = used;
    }

    public boolean isPatrolLeader() {
        return patrolLeader;
    }

    public void setPatrolLeader(boolean leader) {
        this.patrolLeader = leader;
    }

    public @Nullable UUID getPatrolLeaderId() {
        return patrolLeaderId;
    }

    public void setPatrolLeaderId(@Nullable UUID id) {
        this.patrolLeaderId = id;
    }

    public @Nullable BlockPos getPatrolTarget() {
        return patrolTarget;
    }

    public void setPatrolTarget(@Nullable BlockPos target) {
        this.patrolTarget = target;
    }

    public boolean isPatrolling() {
        return patrolLeader || patrolLeaderId != null;
    }

    public @Nullable Outlaw findPatrolLeader() {
        if (patrolLeaderId == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity entity = serverLevel.getEntity(patrolLeaderId);
        return entity instanceof Outlaw leader && leader.isAlive() ? leader : null;
    }

    public static @Nullable Outlaw findSuccessor(Mob mob, @Nullable UUID formerLeaderId) {
        Outlaw successor = null;
        for (Outlaw raider : mob.level().getEntitiesOfClass(Outlaw.class, mob.getBoundingBox().inflate(PATROL_REGROUP_RANGE), Outlaw::isAlive)) {
            boolean sameGroup = formerLeaderId != null && formerLeaderId.equals(raider.patrolLeaderId);
            if (!sameGroup && !raider.isPatrolLeader()) {
                continue;
            }
            if (successor == null || raider.getUUID().compareTo(successor.getUUID()) < 0) {
                successor = raider;
            }
        }
        return successor;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isPatrolling() || distance > PATROL_DESPAWN_DISTANCE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Hidden", isHidden());
        tag.putBoolean("PatrolLeader", patrolLeader);
        tag.putBoolean("Prowler", prowler);
        tag.putBoolean("SignalFlareUsed", signalFlareUsed);
        tag.putBoolean("Bouncer", this.bouncer);
        tag.putBoolean("Archer", isArcher());
        if (patrolLeaderId != null) {
            tag.putUUID("PatrolLeaderId", patrolLeaderId);
        }
        if (patrolTarget != null) {
            tag.put("PatrolTarget", NbtUtils.writeBlockPos(patrolTarget));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(HIDDEN, tag.getBoolean("Hidden"));
        patrolLeader = tag.getBoolean("PatrolLeader");
        prowler = tag.getBoolean("Prowler");
        signalFlareUsed = tag.getBoolean("SignalFlareUsed");
        this.bouncer = tag.getBoolean("Bouncer");
        this.entityData.set(ARCHER, tag.getBoolean("Archer"));
        patrolLeaderId = tag.hasUUID("PatrolLeaderId") ? tag.getUUID("PatrolLeaderId") : null;
        patrolTarget = NbtUtils.readBlockPos(tag, "PatrolTarget").orElse(null);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isHidden() ? null : SoundEvents.VINDICATOR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return HarvestBrawlStars.isPillager(entity) || super.isAlliedTo(entity);
    }
}
