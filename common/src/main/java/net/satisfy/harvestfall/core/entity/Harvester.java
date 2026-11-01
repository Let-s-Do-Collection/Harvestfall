package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.world.structure.MineTracker;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public class Harvester extends Monster {
    public static final byte ACTION_NONE = 0;
    public static final byte ACTION_HARVEST = 1;
    public static final byte ACTION_ATTACK = 2;
    public static final byte ACTION_CRITICAL = 3;
    public static final byte ACTION_KICK = 4;
    private static final int DEATH_REST = 18;
    private static final EntityDimensions REMAINS_DIMENSIONS = EntityDimensions.scalable(1.4F, 1.7F);

    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> REMAINS = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> REPAIR = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COMPANION_TICKS = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FRENZIED = SynchedEntityData.defineId(Harvester.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation FRENZY_SPEED = Harvestfall.identifier("frenzy_speed");
    private static final ResourceLocation FRENZY_HEALTH = Harvestfall.identifier("frenzy_health");
    private static final double FRENZY_SPEED_BONUS = 0.25D;
    private static final double FRENZY_HEALTH_SHARE = -0.6D;
    private static final int OWNER_ASSIST_WINDOW = 100;
    public static final int WAKE_TICKS = 40;
    public static final float RISE_BACK = 0.35F;
    private static final int TWITCH_TICKS = 10;
    public static final List<RepairStep> REPAIR_STEPS = List.of(
            new RepairStep(ObjectRegistry.RUSTY_PLATES::get, 4),
            new RepairStep(() -> ObjectRegistry.REDSTONE_CABLE.get().asItem(), 4),
            new RepairStep(ObjectRegistry.RUSTY_PLATES::get, 4),
            new RepairStep(() -> ObjectRegistry.TRANSFORMER.get().asItem(), 1));

    public final AnimationState harvestAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState criticalAnimationState = new AnimationState();
    public final AnimationState kickAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private int wakeTicks;
    private boolean wasRemains;
    private float wakeFrom;
    private float rise;
    private float prevRise;
    private float eyeGlow = 1.0F;
    private float prevEyeGlow = 1.0F;
    private int twitchStart = Integer.MIN_VALUE / 2;
    private int twitchPart;
    private float twitchSign = 1.0F;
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
        builder.define(FRENZIED, false);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (REMAINS.equals(key)) {
            this.refreshDimensions();
            boolean remains = isRemains();
            if (this.level().isClientSide() && this.wasRemains && !remains) {
                this.wakeFrom = this.rise;
                this.wakeTicks = WAKE_TICKS;
            }
            this.wasRemains = remains;
        }
    }

    @Override
    public @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        return isRemains() ? REMAINS_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.fieldBound = isField(this.blockPosition());
        this.aggressive = this.random.nextFloat() < DifficultyScale.chance(this.level(), PlatformHelper.getHarvesterAggressiveChance());
        if (this.aggressive) {
            DifficultyScale.toughen(this);
        }
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        if (MineTracker.mineAt(level.getLevel(), this.blockPosition()) != null) {
            frenzy();
        }
        return data;
    }

    public boolean isFrenzied() {
        return this.entityData.get(FRENZIED);
    }

    private void frenzy() {
        this.aggressive = true;
        this.entityData.set(FRENZIED, true);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && !speed.hasModifier(FRENZY_SPEED)) {
            speed.addPermanentModifier(new AttributeModifier(FRENZY_SPEED, FRENZY_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && !health.hasModifier(FRENZY_HEALTH)) {
            health.addPermanentModifier(new AttributeModifier(FRENZY_HEALTH, FRENZY_HEALTH_SHARE, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        this.setHealth(this.getMaxHealth());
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
            return canChargeArrow(player, player.getItemInHand(hand)) ? chargeArrow(player, hand) : super.mobInteract(player, hand);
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
            hitBurst(serverLevel, this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D));
            if (getRepairStep() == null) {
                awaken(serverLevel, player);
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    public boolean canChargeArrow(Player player, ItemStack stack) {
        return stack.is(Items.ARROW) && isCompanion() && !isWaking() && getCompanionTicks() > PlatformHelper.getHarvesterArrowChargeCost() && ownerId != null && ownerId.equals(player.getUUID());
    }

    private InteractionResult chargeArrow(Player player, InteractionHand hand) {
        if (this.level() instanceof ServerLevel serverLevel) {
            player.getItemInHand(hand).consume(1, player);
            ItemStack charged = new ItemStack(ObjectRegistry.SHOCKED_ARROW.get());
            if (!player.getInventory().add(charged)) {
                player.drop(charged, false);
            }
            this.entityData.set(COMPANION_TICKS, getCompanionTicks() - PlatformHelper.getHarvesterArrowChargeCost());
            Vec3 at = player.getEyePosition().add(this.position().add(0.0D, this.getBbHeight() * 0.6D, 0.0D)).scale(0.5D);
            serverLevel.sendParticles(ParticleTypeRegistry.ELECTRIC_SPARK.get(), at.x, at.y, at.z, 14, 0.2D, 0.2D, 0.2D, 0.15D);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.NEUTRAL, 0.25F, 1.8F + this.random.nextFloat() * 0.2F);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    private void awaken(ServerLevel level, Player player) {
        setRemains(false);
        this.setNoAi(true);
        this.wakeTicks = WAKE_TICKS;
        this.ownerId = player.getUUID();
        this.aggressive = false;
        this.fieldBound = false;
        this.entityData.set(COMPANION_TICKS, PlatformHelper.getHarvesterCompanionDuration());
        this.setHealth(this.getMaxHealth());
        this.setTarget(null);
        level.sendParticles(ParticleTypeRegistry.ELECTRIC_SPARK.get(), this.getX(), this.getY() + 1.2D, this.getZ(), 30, 0.6D, 0.6D, 0.6D, 0.2D);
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
            if (this.wakeTicks > 0 && --this.wakeTicks == 0 && !isRemains()) {
                this.setNoAi(false);
            }
            if (isCompanion() && this.isAlive()) {
                tickCompanion();
            }
            return;
        }
        this.prevRise = this.rise;
        this.prevEyeGlow = this.eyeGlow;
        if (isRemains()) {
            tickRemains();
            smoke();
            return;
        }
        if (this.wakeTicks > 0) {
            this.wakeTicks--;
            this.eyeGlow = Math.min(1.0F, this.eyeGlow + 0.05F);
            if (this.random.nextInt(3) == 0) {
                sparks(1 + this.random.nextInt(3), 0.4D + this.random.nextDouble() * 1.2D);
            }
            return;
        }
        this.eyeGlow = 1.0F;
        if (isFrenzied()) {
            frenzyParticles();
        }
        if (this.isDeadOrDying()) {
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }
        byte action = getAction();
        this.harvestAnimationState.animateWhen(action == ACTION_HARVEST, this.tickCount);
        this.attackAnimationState.animateWhen(action == ACTION_ATTACK, this.tickCount);
        this.criticalAnimationState.animateWhen(action == ACTION_CRITICAL, this.tickCount);
        this.kickAnimationState.animateWhen(action == ACTION_KICK, this.tickCount);
    }

    private void tickRemains() {
        float total = Math.max(1, getRepairTotal());
        this.rise += (getRepair() / total - this.rise) * 0.08F;
        float chance = Mth.lerp(this.rise, 1.0F / 90.0F, 1.0F / 12.0F);
        boolean twitched = false;
        if (this.random.nextFloat() < chance) {
            this.twitchStart = this.tickCount;
            this.twitchPart = this.random.nextInt(5);
            this.twitchSign = this.random.nextBoolean() ? 1.0F : -1.0F;
            sparks(3 + this.random.nextInt(6), 0.35D);
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.NEUTRAL, 0.3F, 1.6F + this.random.nextFloat() * 0.4F, false);
            twitched = true;
        }
        float base = 0.08F + 0.55F * this.rise;
        float target;
        if (twitched) {
            target = Math.min(1.0F, base + 0.6F);
        } else if (this.random.nextInt(30) == 0) {
            target = 0.0F;
        } else if (this.random.nextInt(8) == 0) {
            target = base * this.random.nextFloat() * 1.5F;
        } else {
            target = base * (0.85F + this.random.nextFloat() * 0.15F);
        }
        this.eyeGlow += (target - this.eyeGlow) * (twitched ? 1.0F : 0.5F);
    }

    public float getRise(float partialTick) {
        return Mth.lerp(partialTick, this.prevRise, this.rise);
    }

    public float getEyeGlow(float partialTick) {
        return Mth.lerp(partialTick, this.prevEyeGlow, this.eyeGlow);
    }

    public boolean isWaking() {
        return this.wakeTicks > 0;
    }

    public float getWakeProgress(float partialTick) {
        return Mth.clamp((WAKE_TICKS - this.wakeTicks + partialTick) / WAKE_TICKS, 0.0F, 1.0F);
    }

    public float getWakeFrom() {
        return this.wakeFrom;
    }

    public int getTwitchPart() {
        return this.twitchPart;
    }

    public float getTwitch(float ageInTicks) {
        float elapsed = ageInTicks - this.twitchStart;
        if (elapsed < 0.0F || elapsed > TWITCH_TICKS) {
            return 0.0F;
        }
        return this.twitchSign * Mth.sin(elapsed * 1.6F) * (1.0F - elapsed / TWITCH_TICKS);
    }

    private void frenzyParticles() {
        if (this.random.nextInt(2) == 0) {
            double x = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
            double z = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            this.level().addParticle(DustParticleOptions.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D);
        }
        if (this.random.nextInt(4) == 0) {
            sparks(1, 0.4D + this.random.nextDouble() * 1.2D);
        }
    }

    private void sparks(int count, double height) {
        for (int i = 0; i < count; i++) {
            double x = this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            double y = this.getY() + height + this.random.nextDouble() * 0.3D;
            double z = this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth();
            this.level().addParticle(ParticleTypeRegistry.ELECTRIC_SPARK.get(), x, y, z, (this.random.nextDouble() - 0.5D) * 0.15D, 0.12D + this.random.nextDouble() * 0.15D, (this.random.nextDouble() - 0.5D) * 0.15D);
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

    private Vec3 hitPoint(DamageSource source) {
        AABB box = this.getBoundingBox();
        Entity direct = source.getDirectEntity();
        if (direct != null && direct != source.getEntity()) {
            Vec3 at = direct.position().add(0.0D, direct.getBbHeight() * 0.5D, 0.0D);
            return new Vec3(Mth.clamp(at.x, box.minX, box.maxX), Mth.clamp(at.y, box.minY, box.maxY), Mth.clamp(at.z, box.minZ, box.maxZ));
        }
        if (source.getEntity() instanceof LivingEntity attacker) {
            Vec3 eye = attacker.getEyePosition();
            Vec3 reach = eye.add(attacker.getViewVector(1.0F).scale(8.0D));
            Optional<Vec3> clip = box.inflate(0.1D).clip(eye, reach);
            if (clip.isPresent()) {
                return clip.get();
            }
            return new Vec3(Mth.clamp(eye.x, box.minX, box.maxX), Mth.clamp(eye.y, box.minY, box.maxY), Mth.clamp(eye.z, box.minZ, box.maxZ));
        }
        return box.getCenter();
    }

    private void hitBurst(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypeRegistry.ELECTRIC_SPARK.get(), at.x, at.y, at.z, 10 + this.random.nextInt(6), 0.12D, 0.12D, 0.12D, 0.15D);
        level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 8, 0.12D, 0.12D, 0.12D, 0.02D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 2, 0.08D, 0.08D, 0.08D, 0.01D);
    }

    @Override
    protected void updateWalkAnimation(float partialTick) {
        float speed = this.getPose() == Pose.STANDING && !isBusy() ? Math.min(partialTick * 6.0F, 1.0F) : 0.0F;
        this.walkAnimation.update(speed, 0.2F);
    }

    public DeathStyle getDeathStyle() {
        DeathStyle[] styles = DeathStyle.values();
        return styles[Math.floorMod(this.getUUID().getLeastSignificantBits(), styles.length)];
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        return this.isDeadOrDying() ? animStep : super.tickHeadTurn(yRot, animStep);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        DeathStyle style = getDeathStyle();
        if (this.level().isClientSide()) {
            if (this.deathTime < style.impact && this.random.nextInt(style == DeathStyle.OVERLOAD ? 1 : 3) == 0) {
                sparks(1 + this.deathTime / 12, 0.6D + this.random.nextDouble() * 1.2D);
            } else if (this.deathTime == style.impact) {
                sparks(70, 0.5D);
                sparks(30, 1.4D);
            } else if (this.deathTime > style.impact) {
                sparks(2, 0.3D);
            }
            return;
        }
        if (style == DeathStyle.POWER_DOWN && this.deathTime == 2) {
            this.playSound(SoundEvents.BEACON_DEACTIVATE, 1.0F, 0.7F);
        } else if (style == DeathStyle.OVERLOAD && this.deathTime % 4 == 1 && this.deathTime < style.impact - 10) {
            this.playSound(SoundEvents.REDSTONE_TORCH_BURNOUT, 0.8F, 0.8F + this.random.nextFloat() * 0.6F);
        } else if (style == DeathStyle.BUCKLE && this.deathTime == 2) {
            this.playSound(SoundEvents.CHAIN_BREAK, 1.2F, 0.6F);
        }
        if (this.deathTime == style.impact) {
            this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 1.2F, 1.2F);
        }
        if (this.deathTime >= style.impact + DEATH_REST && !this.isRemoved()) {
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
                hitBurst(serverLevel, hitPoint(source));
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.IRON_GOLEM_DAMAGE, this.getSoundSource(), 0.6F, 1.4F);
            }
            return false;
        }
        if (isCompanion() && ownerId != null && source.getEntity() instanceof Player player && ownerId.equals(player.getUUID())) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.level() instanceof ServerLevel serverLevel) {
            hitBurst(serverLevel, hitPoint(source));
        }
        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Remains", isRemains());
        tag.putBoolean("Aggressive", aggressive);
        tag.putBoolean("FieldBound", fieldBound);
        tag.putBoolean("Frenzied", isFrenzied());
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
        this.entityData.set(FRENZIED, tag.getBoolean("Frenzied"));
        this.entityData.set(REPAIR, tag.getInt("Repair"));
        this.entityData.set(COMPANION_TICKS, tag.getInt("CompanionTicks"));
        ownerId = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.8F, 1.3F + Mth.clamp(this.random.nextFloat() * 0.2F, 0.0F, 0.2F));
        this.playSound(SoundEvents.RAVAGER_STEP, 0.4F, 0.6F + this.random.nextFloat() * 0.1F);
        BlockState ground = state.isAir() ? this.level().getBlockState(pos.below()) : state;
        if (this.level() instanceof ServerLevel serverLevel && !ground.isAir()) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.05D, this.getZ(), 10, 0.4D, 0.02D, 0.4D, 0.05D);
        }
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

    public enum DeathStyle {
        SIT(42), POWER_DOWN(32), OVERLOAD(28), BUCKLE(22);

        public final int impact;

        DeathStyle(int impact) {
            this.impact = impact;
        }
    }
}
