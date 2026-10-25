package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.satisfy.harvestfall.core.entity.ai.FieldNodeEvaluator;
import net.satisfy.harvestfall.core.entity.ai.HarvesterAttackGoal;
import net.satisfy.harvestfall.core.entity.ai.HarvesterFollowOwnerGoal;
import net.satisfy.harvestfall.core.entity.ai.HarvesterHarvestGoal;
import net.satisfy.harvestfall.core.entity.ai.HarvesterStrollGoal;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class Harvester extends Monster {
    public static final byte ACTION_NONE = 0;
    public static final byte ACTION_HARVEST = 1;
    public static final byte ACTION_ATTACK = 2;
    public static final byte ACTION_CRITICAL = 3;
    public static final byte ACTION_KICK = 4;
    public static final int DEATH_LENGTH = 60;
    private static final int DEATH_IMPACT = 42;
    private static final EntityDimensions REMAINS_DIMENSIONS = EntityDimensions.scalable(1.4F, 1.7F);

    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> REMAINS = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> REPAIR = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COMPANION_TICKS = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.INT);
    private static final int OWNER_ASSIST_WINDOW = 100;
    public static final List<RepairStep> REPAIR_STEPS = List.of(
            new RepairStep(ObjectRegistry.RUSTY_PLATES::get, 4),
            new RepairStep(() -> Items.REDSTONE, 4),
            new RepairStep(ObjectRegistry.RUSTY_PLATES::get, 4),
            new RepairStep(() -> Items.COMPARATOR, 1));

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState harvestAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState criticalAnimationState = new AnimationState();
    public final AnimationState kickAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private boolean aggressive = true;
    private boolean fieldBound;
    @Nullable
    private UUID ownerId;

    public Harvester(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getHarvesterHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, PlatformHelper.getHarvesterAttackDamage())
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, PlatformHelper.getHarvesterArmor())
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    public static boolean isField(int x, int z) {
        return HarvestfallRoadLayer.sample(x, z).ground().isField();
    }

    public static boolean isField(BlockPos pos) {
        return isField(pos.getX(), pos.getZ());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new HarvesterAttackGoal(this));
        this.goalSelector.addGoal(3, new HarvesterHarvestGoal(this));
        this.goalSelector.addGoal(4, new HarvesterStrollGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(2, new HarvesterFollowOwnerGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, target -> Harvester.this.aggressive && !Harvester.this.isCompanion()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false, target -> Harvester.this.isCompanion() && !(target instanceof Creeper) && !(target instanceof Harvester harvester && harvester.isCompanion())));
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new GroundPathNavigation(this, level) {
            @Override
            protected @NotNull PathFinder createPathFinder(int maxVisitedNodes) {
                this.nodeEvaluator = new FieldNodeEvaluator(Harvester.this);
                this.nodeEvaluator.setCanPassDoors(false);
                return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
            }
        };
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, ACTION_NONE);
        builder.define(REMAINS, false);
        builder.define(REPAIR, 0);
        builder.define(COMPANION_TICKS, 0);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (REMAINS.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        return isRemains() ? REMAINS_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.fieldBound = isField(this.blockPosition());
        this.aggressive = this.random.nextFloat() < PlatformHelper.getHarvesterAggressiveChance();
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    public boolean isFieldBound() {
        return fieldBound;
    }

    public boolean canStandAt(int x, int z) {
        return !fieldBound || isField(x, z);
    }

    public byte getAction() {
        return this.entityData.get(ACTION);
    }

    public void setAction(byte action) {
        this.entityData.set(ACTION, action);
    }

    public boolean isBusy() {
        return getAction() != ACTION_NONE;
    }

    public boolean isRemains() {
        return this.entityData.get(REMAINS);
    }

    public void setRemains(boolean remains) {
        this.entityData.set(REMAINS, remains);
        this.setNoAi(remains);
        this.setInvulnerable(remains);
        this.setSilent(remains);
        if (remains) {
            this.setPersistenceRequired();
        }
        this.refreshDimensions();
    }

    public int getRepair() {
        return this.entityData.get(REPAIR);
    }

    public static int getRepairTotal() {
        return REPAIR_STEPS.stream().mapToInt(RepairStep::count).sum();
    }

    public @Nullable RepairStep getRepairStep() {
        int done = getRepair();
        for (RepairStep step : REPAIR_STEPS) {
            if (done < step.count()) {
                return step;
            }
            done -= step.count();
        }
        return null;
    }

    public int getRepairStepRemaining() {
        int done = getRepair();
        for (RepairStep step : REPAIR_STEPS) {
            if (done < step.count()) {
                return step.count() - done;
            }
            done -= step.count();
        }
        return 0;
    }

    public boolean isCompanion() {
        return getCompanionTicks() > 0;
    }

    public int getCompanionTicks() {
        return this.entityData.get(COMPANION_TICKS);
    }

    public @Nullable Player getOwner() {
        return ownerId == null ? null : this.level().getPlayerByUUID(ownerId);
    }

    @Override
    protected @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        if (!isRemains()) {
            return super.mobInteract(player, hand);
        }
        RepairStep step = getRepairStep();
        ItemStack stack = player.getItemInHand(hand);
        if (step == null || !stack.is(step.item().get())) {
            return InteractionResult.PASS;
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            stack.consume(1, player);
            this.entityData.set(REPAIR, getRepair() + 1);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.NEUTRAL, 1.0F, 0.8F + this.random.nextFloat() * 0.3F);
            hitBurst(serverLevel);
            if (getRepairStep() == null) {
                awaken(serverLevel, player);
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    private void awaken(ServerLevel level, Player player) {
        setRemains(false);
        this.ownerId = player.getUUID();
        this.aggressive = false;
        this.fieldBound = false;
        this.entityData.set(COMPANION_TICKS, PlatformHelper.getHarvesterCompanionDuration());
        this.setHealth(this.getMaxHealth());
        this.setTarget(null);
        level.sendParticles(ParticleTypeRegistry.GOLDEN_SPARK.get(), this.getX(), this.getY() + 1.2D, this.getZ(), 30, 0.6D, 0.6D, 0.6D, 0.2D);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.8F, 0.7F);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEventRegistry.HARVESTER_AMBIENT.get(), SoundSource.NEUTRAL, 1.2F, 1.0F);
    }

    private void tickCompanion() {
        int ticks = getCompanionTicks() - 1;
        this.entityData.set(COMPANION_TICKS, ticks);
        if (ticks <= 0) {
            this.kill();
            return;
        }
        Player owner = getOwner();
        if (owner == null) {
            return;
        }
        if (this.getTarget() == owner) {
            this.setTarget(null);
        }
        LivingEntity threat = owner.getLastHurtByMob();
        if (threat == null || threat == this || !threat.isAlive()) {
            threat = owner.getLastHurtMob();
            if (threat != null && owner.tickCount - owner.getLastHurtMobTimestamp() > OWNER_ASSIST_WINDOW) {
                threat = null;
            }
        }
        if (threat != null && threat != this && threat.isAlive() && !(threat instanceof Player) && this.getTarget() == null) {
            this.setTarget(threat);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            if (isCompanion() && this.isAlive()) {
                tickCompanion();
            }
            return;
        }
        if (isRemains()) {
            if (this.random.nextInt(50) == 0) {
                sparks(3 + this.random.nextInt(6), 0.35D);
            }
            smoke();
            return;
        }
        if (this.isDeadOrDying()) {
            this.deathAnimationState.startIfStopped(this.tickCount);
            this.idleAnimationState.stop();
            return;
        }
        byte action = getAction();
        this.idleAnimationState.animateWhen(action == ACTION_NONE && !this.walkAnimation.isMoving(), this.tickCount);
        this.harvestAnimationState.animateWhen(action == ACTION_HARVEST, this.tickCount);
        this.attackAnimationState.animateWhen(action == ACTION_ATTACK, this.tickCount);
        this.criticalAnimationState.animateWhen(action == ACTION_CRITICAL, this.tickCount);
        this.kickAnimationState.animateWhen(action == ACTION_KICK, this.tickCount);
    }

    private void sparks(int count, double height) {
        for (int i = 0; i < count; i++) {
            double x = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            double y = this.getY() + height + this.random.nextDouble() * 0.3D;
            double z = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            this.level().addParticle(ParticleTypeRegistry.GOLDEN_SPARK.get(), x, y, z, (this.random.nextDouble() - 0.5D) * 0.15D, 0.12D + this.random.nextDouble() * 0.15D, (this.random.nextDouble() - 0.5D) * 0.15D);
        }
    }

    private void smoke() {
        if (this.random.nextInt(3) == 0) {
            double x = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 0.6D;
            double y = this.getY() + 0.6D + this.random.nextDouble() * 0.4D;
            double z = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth() * 0.6D;
            this.level().addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.04D + this.random.nextDouble() * 0.03D, 0.0D);
        }
        if (this.random.nextInt(18) == 0) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.9D, this.getZ(), 0.0D, 0.05D, 0.0D);
        }
    }

    private void hitBurst(ServerLevel level) {
        double y = this.getY() + this.getBbHeight() * 0.5D;
        level.sendParticles(ParticleTypeRegistry.GOLDEN_SPARK.get(), this.getX(), y, this.getZ(), 10 + this.random.nextInt(6), this.getBbWidth() * 0.3D, 0.3D, this.getBbWidth() * 0.3D, 0.15D);
        level.sendParticles(ParticleTypes.SMOKE, this.getX(), y, this.getZ(), 8, this.getBbWidth() * 0.3D, 0.3D, this.getBbWidth() * 0.3D, 0.02D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), y, this.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.01D);
    }

    @Override
    protected void updateWalkAnimation(float partialTick) {
        float speed = this.getPose() == Pose.STANDING && !isBusy() ? Math.min(partialTick * 6.0F, 1.0F) : 0.0F;
        this.walkAnimation.update(speed, 0.2F);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.level().isClientSide()) {
            if (this.deathTime < DEATH_IMPACT && this.random.nextInt(3) == 0) {
                sparks(1 + this.deathTime / 12, 0.6D + this.random.nextDouble() * 1.2D);
            } else if (this.deathTime == DEATH_IMPACT) {
                sparks(70, 0.5D);
                sparks(30, 1.4D);
            } else if (this.deathTime > DEATH_IMPACT) {
                sparks(2, 0.3D);
            }
            return;
        }
        if (this.deathTime == DEATH_IMPACT) {
            this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 1.2F, 1.2F);
        }
        if (this.deathTime >= DEATH_LENGTH && !this.isRemoved()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.5D, this.getZ(), 20, 0.6D, 0.4D, 0.6D, 0.02D);
            }
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean isPushable() {
        return !isRemains() && super.isPushable();
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return !isRemains();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isRemains() && !isCompanion() && super.removeWhenFarAway(distance);
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (isRemains() && !source.isCreativePlayer()) {
            if (this.level() instanceof ServerLevel serverLevel && source.getEntity() != null) {
                hitBurst(serverLevel);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.IRON_GOLEM_DAMAGE, this.getSoundSource(), 0.6F, 1.4F);
            }
            return false;
        }
        if (isCompanion() && ownerId != null && source.getEntity() instanceof Player player && ownerId.equals(player.getUUID())) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.level() instanceof ServerLevel serverLevel) {
            hitBurst(serverLevel);
        }
        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Remains", isRemains());
        tag.putBoolean("Aggressive", aggressive);
        tag.putBoolean("FieldBound", fieldBound);
        tag.putInt("Repair", getRepair());
        tag.putInt("CompanionTicks", getCompanionTicks());
        if (ownerId != null) {
            tag.putUUID("Owner", ownerId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Remains")) {
            setRemains(true);
        }
        aggressive = !tag.contains("Aggressive") || tag.getBoolean("Aggressive");
        fieldBound = tag.getBoolean("FieldBound");
        this.entityData.set(REPAIR, tag.getInt("Repair"));
        this.entityData.set(COMPANION_TICKS, tag.getInt("CompanionTicks"));
        ownerId = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.8F, 1.3F + Mth.clamp(this.random.nextFloat() * 0.2F, 0.0F, 0.2F));
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundEventRegistry.HARVESTER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEventRegistry.HARVESTER_DEATH.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isBusy() ? null : SoundEventRegistry.HARVESTER_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    public record RepairStep(Supplier<Item> item, int count) {
    }
}
