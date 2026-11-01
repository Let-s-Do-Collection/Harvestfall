package net.satisfy.harvestfall.core.entity;

import net.satisfy.harvestfall.platform.PlatformHelper;
import net.satisfy.harvestfall.core.registry.EnchantmentRegistry;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.client.sound.OccludedSounds;
import net.satisfy.harvestfall.core.entity.ai.AnimationAttackGoal;
import net.satisfy.harvestfall.core.entity.ai.BurningPanicGoal;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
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
    private static final float TORCH_BURN_SECONDS = 8.0F;
    private static final double CRITICAL_PUSH = 0.38D;
    private static final double LEAP_VELOCITY = 0.6D;
    private static final double AIR_DRAG = 0.91D;
    private static final double LEAP_LEAD = 0.6D;
    private static final double SLAM_RADIUS = 1.6D;
    private static final double SLAM_PUSH = 0.5D;

    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(Strawlurker.class, EntityDataSerializers.BYTE);

    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState criticalAnimationState = new AnimationState();
    public final AnimationState jumpAnimationState = new AnimationState();

    private int jumpTicks;
    private boolean slammed;
    private int criticalDelay;
    private int feintTicks;
    private static final float VANISH_HEALTH = 0.35F;
    private static final int VANISH_LENGTH = 120;
    private static final int VANISH_COOLDOWN = 600;
    private int vanishTicks;
    private int vanishCooldown;
    @Nullable
    private LivingEntity vanishTarget;

    public Strawlurker(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        DifficultyScale.toughen(this);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getStrawlurkerHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, PlatformHelper.getStrawlurkerAttackDamage())
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, PlatformHelper.getStrawlurkerArmor())
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    public static void emerge(ServerLevel level, BlockPos pos, @Nullable Player player) {
        Strawlurker lurker = EntityTypeRegistry.STRAWLURKER.get().create(level);
        if (lurker == null) {
            return;
        }
        float yaw = player != null ? (float) (Math.toDegrees(Math.atan2(player.getZ() - (pos.getZ() + 0.5D), player.getX() - (pos.getX() + 0.5D))) - 90.0D) : level.getRandom().nextFloat() * 360.0F;
        BlockState pile = level.getBlockState(pos);
        double top = pile.getCollisionShape(level, pos).isEmpty() ? 0.0D : pile.getCollisionShape(level, pos).max(Direction.Axis.Y);
        lurker.moveTo(pos.getX() + 0.5D, pos.getY() + top, pos.getZ() + 0.5D, yaw, 0.0F);
        lurker.setYBodyRot(yaw);
        lurker.setYHeadRot(yaw);
        lurker.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
        lurker.setDeltaMovement(player != null ? leapTowards(lurker.position(), player) : new Vec3(0.0D, LEAP_VELOCITY, 0.0D));
        lurker.startJump();
        if (player != null && !player.isCreative() && !player.isSpectator()) {
            lurker.setTarget(player);
        }
        level.addFreshEntity(lurker);
        level.sendParticles(ParticleTypeRegistry.STRAW.get(), pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D, 40, 0.5D, 0.5D, 0.5D, 0.12D);
        level.playSound(null, pos, SoundEventRegistry.HAY_PILE_RUSTLE.get(), SoundSource.BLOCKS, 1.4F, 0.7F);
        level.playSound(null, pos, SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 1.0F, 0.7F);
    }

    private static Vec3 leapTowards(Vec3 from, Player player) {
        Vec3 target = player.position();
        int ticks = flightTicks(target.y - from.y);
        Vec3 movement = player instanceof ServerPlayer serverPlayer ? serverPlayer.getKnownMovement() : player.getDeltaMovement();
        target = target.add(movement.x * ticks * LEAP_LEAD, 0.0D, movement.z * ticks * LEAP_LEAD);
        double dx = target.x - from.x;
        double dz = target.z - from.z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 1.0E-4D) {
            return new Vec3(0.0D, LEAP_VELOCITY, 0.0D);
        }
        double speed = distance * (1.0D - AIR_DRAG) / (1.0D - Math.pow(AIR_DRAG, ticks));
        return new Vec3(dx / distance * speed, LEAP_VELOCITY, dz / distance * speed);
    }

    private static int flightTicks(double height) {
        double y = 0.0D;
        double vy = LEAP_VELOCITY;
        int ticks = 0;
        while (ticks < 60) {
            y += vy;
            vy = (vy - 0.08D) * 0.98D;
            ticks++;
            if (vy < 0.0D && y <= height) {
                break;
            }
        }
        return ticks;
    }

    private void slam() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SLAM_RADIUS, 0.5D, SLAM_RADIUS), entity -> entity != this && entity.isAlive() && !(entity instanceof Strawlurker) && !(entity instanceof Player player && (player.isCreative() || player.isSpectator())))) {
            if (victim.hurt(this.damageSources().mobAttack(this), PlatformHelper.getStrawlurkerSlamDamage())) {
                Vec3 direction = new Vec3(victim.getX() - this.getX(), 0.0D, victim.getZ() - this.getZ());
                direction = direction.lengthSqr() < 1.0E-4D ? this.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize() : direction.normalize();
                double resistance = 1.0D - victim.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                victim.setDeltaMovement(direction.x * SLAM_PUSH * resistance, 0.35D, direction.z * SLAM_PUSH * resistance);
                victim.hasImpulse = true;
                victim.hurtMarked = true;
            }
        }
        serverLevel.sendParticles(ParticleTypeRegistry.STRAW.get(), this.getX(), this.getY() + 0.2D, this.getZ(), 30, SLAM_RADIUS * 0.5D, 0.1D, SLAM_RADIUS * 0.5D, 0.08D);
        this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.7F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BurningPanicGoal(this));
        this.goalSelector.addGoal(2, new AnimationAttackGoal(this, 1.15D, true, ATTACK_LENGTH, ATTACK_HIT_TICK) {
            @Override
            public boolean canUse() {
                return !Strawlurker.this.isJumping() && !Strawlurker.this.isVanished() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !Strawlurker.this.isVanished() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !Strawlurker.this.isVanished() && super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !Strawlurker.this.isVanished() && super.canUse();
            }
        });
        this.targetSelector.addGoal(HarvestBrawlStars.TARGET_PRIORITY, HarvestBrawlStars.brawlTargetGoal(this));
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

    @Override
    public void handleEntityEvent(byte id) {
        if (id == AnimationAttackGoal.FEINT_EVENT) {
            this.feintTicks = AnimationAttackGoal.FEINT_TICKS;
            OccludedSounds.play(this, SoundEventRegistry.RAIDER_LAUGH.get(), SoundSource.HOSTILE, 1.0F, 0.45F + this.random.nextFloat() * 0.1F);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public float getFeint(float partialTick) {
        if (this.feintTicks <= 0) {
            return 0.0F;
        }
        float progress = 1.0F - Mth.clamp((this.feintTicks - partialTick) / AnimationAttackGoal.FEINT_TICKS, 0.0F, 1.0F);
        return Mth.sin(progress * Mth.PI);
    }

    private static boolean isTorch(DamageSource source) {
        if (source.getDirectEntity() instanceof ThrownRaiderTorch) {
            return true;
        }
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || attacker != source.getEntity()) {
            return false;
        }
        ItemStack held = attacker.getMainHandItem();
        return held.is(ObjectRegistry.RAIDER_TORCH.get()) || held.is(Items.TORCH) || held.is(Items.SOUL_TORCH);
    }

    @Override
    protected @NotNull InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
            return super.mobInteract(player, hand);
        }
        if (!this.level().isClientSide()) {
            this.igniteForSeconds(TORCH_BURN_SECONDS);
            this.playSound(stack.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
            if (stack.is(Items.FLINT_AND_STEEL)) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            } else {
                stack.consume(1, player);
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    public boolean isJumping() {
        return getAction() == ACTION_JUMP;
    }

    public void startJump() {
        this.jumpTicks = JUMP_LENGTH;
        this.slammed = false;
        setAction(ACTION_JUMP);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.feintTicks > 0) {
                this.feintTicks--;
            }
            byte action = getAction();
            this.attackAnimationState.animateWhen(action == ACTION_ATTACK, this.tickCount);
            this.criticalAnimationState.animateWhen(action == ACTION_CRITICAL, this.tickCount);
            this.jumpAnimationState.animateWhen(action == ACTION_JUMP, this.tickCount);
            if (this.random.nextInt(40) == 0) {
                this.level().addParticle(ParticleTypeRegistry.STRAW.get(), this.getRandomX(0.6D), this.getY(0.3D + this.random.nextDouble() * 0.5D), this.getRandomZ(0.6D), 0.0D, 0.0D, 0.0D);
            }
            return;
        }
        if (vanishCooldown > 0) {
            vanishCooldown--;
        }
        if (vanishTicks > 0) {
            this.setTarget(null);
            if (--vanishTicks == 0) {
                reappear();
            }
            return;
        }
        if (criticalDelay > 0 && --criticalDelay == 0) {
            LivingEntity target = getTarget();
            if (target != null && target.isAlive() && this.distanceToSqr(target) <= 16.0D) {
                criticalHit(target);
            }
        }
        if (isJumping() && jumpTicks < JUMP_LENGTH - 3 && this.onGround() && !slammed) {
            slammed = true;
            slam();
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
        if (isJumping() || attacking && this.isOnFire()) {
            return;
        }
        if (attacking && action == ACTION_NONE) {
            float chance = DifficultyScale.chance(this.level(), PlatformHelper.getStrawlurkerCriticalChance());
            LivingEntity target = this.getTarget();
            if (target != null && target.isBlocking()) {
                chance = Math.min(1.0F, chance + 0.35F);
            }
            setAction(this.random.nextFloat() < chance ? ACTION_CRITICAL : ACTION_ATTACK);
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
        if (target.hurt(this.damageSources().mobAttack(this), PlatformHelper.getStrawlurkerCriticalDamage())) {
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

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (HarvestBrawlStars.isPillager(source.getEntity())) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide() && isTorch(source)) {
            this.igniteForSeconds(TORCH_BURN_SECONDS);
        }
        if (hurt && !this.level().isClientSide() && this.isAlive() && vanishTicks == 0 && vanishCooldown <= 0 && this.getHealth() <= this.getMaxHealth() * VANISH_HEALTH) {
            vanish(source.getEntity() instanceof LivingEntity attacker ? attacker : getTarget());
        }
        return hurt;
    }

@Override
    public boolean isInvisibleTo(Player player) {
        if (EnchantmentRegistry.hasTruesight(player)) {
            return false;
        }
        return super.isInvisibleTo(player);
    }

    public boolean isVanished() {
        return this.isInvisible();
    }

    private void vanish(@Nullable LivingEntity attacker) {
        vanishTarget = attacker;
        vanishTicks = VANISH_LENGTH;
        vanishCooldown = DifficultyScale.duration(this.level(), VANISH_COOLDOWN, 1.5D, 0.7D);
        criticalDelay = 0;
        setAction(ACTION_NONE);
        stealthBurst();
        this.setInvisible(true);
        this.setTarget(null);
        this.getNavigation().stop();
        if (attacker != null) {
            Vec3 away = DefaultRandomPos.getPosAway(this, 12, 6, attacker.position());
            if (away != null) {
                this.getNavigation().moveTo(away.x, away.y, away.z, 1.3D);
            }
        }
    }

    private void reappear() {
        this.setInvisible(false);
        stealthBurst();
        if (vanishTarget != null && vanishTarget.isAlive() && this.distanceToSqr(vanishTarget) < 32.0D * 32.0D) {
            this.setTarget(vanishTarget);
        }
        vanishTarget = null;
    }

    private void stealthBurst() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypeRegistry.STRAW.get(), this.getX(), this.getY(0.5D), this.getZ(), 60, 0.4D, 0.6D, 0.4D, 0.15D);
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEventRegistry.RAIDER_STEALTH.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return HarvestBrawlStars.isPillager(entity) || super.isAlliedTo(entity);
    }
}
