package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.ai.AnimationAttackGoal;
import net.satisfy.harvestfall.core.entity.ai.IronwardenChargeGoal;
import net.satisfy.harvestfall.core.entity.ai.RaiderPatrolGoal;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;

public class Ironwarden extends Outlaw {
    public static final byte ACTION_BLOCK = 4;
    public static final byte ACTION_CHARGE = 5;
    private static final int BLOCK_LENGTH = 10;
    private static final AttributeModifier SHOCKED_ARMOR = new AttributeModifier(Harvestfall.identifier("ironwarden_shocked_armor"), -0.35D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final int SHIELD_DISABLED_TICKS = 100;
    private static final double BLOCK_DOT = 0.3D;

    private int blockTicks;
    private int shieldDisabledTicks;
    private boolean escort;

    public Ironwarden(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        DifficultyScale.toughen(this);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getIronwardenHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, PlatformHelper.getIronwardenAttackDamage())
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, PlatformHelper.getIronwardenArmor())
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new IronwardenChargeGoal(this));
        this.goalSelector.addGoal(3, new AnimationAttackGoal(this, 1.0D, true, ATTACK_LENGTH, ATTACK_HIT_TICK));
        this.goalSelector.addGoal(4, new RaiderPatrolGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Outlaw.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !Ironwarden.this.isEscort() && super.canUse();
            }
        });
        this.targetSelector.addGoal(HarvestBrawlStars.TARGET_PRIORITY, HarvestBrawlStars.brawlTargetGoal(this));
    }

    @Override
    protected void populateDefaultEquipmentSlots(@NotNull RandomSource random, @NotNull DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
    }

    @Override
    protected void updateNightLight() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.shieldDisabledTicks > 0) {
            this.shieldDisabledTicks--;
        }
        if (getAction() == ACTION_BLOCK && ++this.blockTicks >= BLOCK_LENGTH) {
            setAction(ACTION_NONE);
        }
    }

    public boolean isEscort() {
        return this.escort;
    }

    public void setEscort(boolean escort) {
        this.escort = escort;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Escort", this.escort);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.escort = tag.getBoolean("Escort");
    }

    @Override
    public void die(@NotNull DamageSource source) {
        super.die(source);
        if (this.escort && !this.level().isClientSide()) {
            for (Courier courier : this.level().getEntitiesOfClass(Courier.class, this.getBoundingBox().inflate(48.0D))) {
                courier.removeEscort(this.getUUID());
            }
        }
    }

    @Override
    protected float laughPitch() {
        return 0.6F + this.random.nextFloat() * 0.1F;
    }

    public boolean isBlocking() {
        return getAction() == ACTION_BLOCK;
    }

    public boolean isCharging() {
        return getAction() == ACTION_CHARGE;
    }

    @Override
    public void setAttacking(boolean attacking) {
        if (isBlocking() || isCharging()) {
            return;
        }
        super.setAttacking(attacking);
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (!this.level().isClientSide() && canBlock(source)) {
            block(source);
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide()) {
            this.playSound(SoundEvents.BLAZE_HURT, 0.8F, 0.8F + this.random.nextFloat() * 0.2F);
            if (source.getDirectEntity() instanceof ShockedArrow) {
                loseShield();
            }
        }
        return hurt;
    }

    private boolean canBlock(DamageSource source) {
        if (this.shieldDisabledTicks > 0 || source.getDirectEntity() instanceof ShockedArrow || HarvestBrawlStars.isPillager(source.getEntity()) || source.is(DamageTypeTags.BYPASSES_SHIELD) || !this.getOffhandItem().is(Items.SHIELD)) {
            return false;
        }
        int action = getAction();
        if (action == ACTION_ATTACK || action == ACTION_CRITICAL || action == ACTION_CHARGE) {
            return false;
        }
        Vec3 from = source.getSourcePosition();
        if (from == null) {
            return false;
        }
        Vec3 toSource = from.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (toSource.lengthSqr() < 1.0E-4D) {
            return false;
        }
        Vec3 facing = this.calculateViewVector(0.0F, this.yBodyRot);
        if (toSource.normalize().dot(facing) < BLOCK_DOT) {
            return false;
        }
        return isBlocking() || this.random.nextFloat() < DifficultyScale.chance(this.level(), PlatformHelper.getIronwardenBlockChance());
    }

    private void loseShield() {
        if (this.getOffhandItem().is(Items.SHIELD) && this.level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, this.getOffhandItem()), this.getX(), this.getY(1.0D), this.getZ(), 16, 0.3D, 0.3D, 0.3D, 0.1D);
            this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            this.playSound(SoundEvents.SHIELD_BREAK, 1.0F, 0.7F);
            if (isBlocking()) {
                setAction(ACTION_NONE);
            }
        }
        AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
        if (armor != null && !armor.hasModifier(SHOCKED_ARMOR.id())) {
            armor.addPermanentModifier(SHOCKED_ARMOR);
        }
    }

    private void block(DamageSource source) {
        this.blockTicks = 0;
        setAction(ACTION_BLOCK);
        if (source.getDirectEntity() instanceof LivingEntity attacker) {
            if (attacker.getMainHandItem().getItem() instanceof AxeItem) {
                this.shieldDisabledTicks = SHIELD_DISABLED_TICKS;
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                return;
            }
            Vec3 push = attacker.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            attacker.knockback(0.5D, -push.x, -push.z);
            if (this.getTarget() == null && !(attacker instanceof Player player && (player.isCreative() || player.isSpectator()))) {
                this.setTarget(attacker);
            }
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 facing = this.calculateViewVector(0.0F, this.yBodyRot);
            serverLevel.sendParticles(ParticleTypes.CRIT, this.getX() + facing.x * 0.6D, this.getY() + 1.3D, this.getZ() + facing.z * 0.6D, 6, 0.15D, 0.2D, 0.15D, 0.1D);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_AMBIENT;
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        super.playStepSound(pos, state);
        this.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.25F, 0.7F + this.random.nextFloat() * 0.2F);
    }
}
