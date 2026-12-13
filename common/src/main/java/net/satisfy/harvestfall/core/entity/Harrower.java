package net.satisfy.harvestfall.core.entity;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EntityDimensions;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.satisfy.harvestfall.client.sound.OccludedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.satisfy.harvestfall.core.item.RunestoneItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.satisfy.harvestfall.core.entity.ai.HarrowerAlarmGoal;
import net.satisfy.harvestfall.core.entity.ai.HarrowerPressButtonGoal;
import net.satisfy.harvestfall.core.entity.ai.HarrowerRoadWalkGoal;
import net.satisfy.harvestfall.core.entity.ai.HarrowerTradeGoal;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.spawner.RaiderSpawner;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class Harrower extends AbstractIllager implements Merchant {
    public static final int HORN_LENGTH = 40;
    public static final int HORN_SOUND_TICK = 8;
    private static final byte HORN_EVENT = 90;
    private static final float HORN_VOLUME = 16.0F;
    private static final int SQUAD_DELAY = 60;
    private static final int HOME_RADIUS = 12;
    private static final int TICKET_USES = 999;

    private static final EntityDataAccessor<Integer> PROFESSION = SynchedEntityData.defineId(Harrower.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BLOWING = SynchedEntityData.defineId(Harrower.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> COWER = SynchedEntityData.defineId(Harrower.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TICKET_SELLER = SynchedEntityData.defineId(Harrower.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState hornAnimationState = new AnimationState();

    private int hornTicks;
    private int alarmCooldown;
    private boolean alarmist = true;
    private int squadDelay = -1;
    @Nullable
    private UUID alarmTarget;
    @Nullable
    private UUID buttonTarget;
    @Nullable
    private BlockPos home;
    @Nullable
    private Player tradingPlayer;
    @Nullable
    private MerchantOffers offers;

    public Harrower(EntityType<? extends Harrower> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getHarrowerHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new HarrowerTradeGoal(this));
        this.goalSelector.addGoal(1, new HarrowerPressButtonGoal(this));
        this.goalSelector.addGoal(2, new HarrowerAlarmGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Monster.class, 8.0F, 0.6D, 0.75D, HarvestBrawlStars::isUndead));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 10.0F, 0.6D, 0.75D, entity -> !this.isTicketSeller() && entity instanceof Player player && !player.isCreative() && !player.isSpectator() && !isDisguised(player)));
        this.goalSelector.addGoal(4, new HarrowerRoadWalkGoal(this));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.45D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(7, new InteractGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PROFESSION, 0);
        builder.define(BLOWING, false);
        builder.define(TICKET_SELLER, false);
        builder.define(COWER, 0);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (BLOWING.equals(accessor)) {
            this.hornTicks = 0;
        }
        if (COWER.equals(accessor)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        EntityDimensions dimensions = super.getDefaultDimensions(pose);
        return isCowering() ? dimensions.scale(1.0F, Courier.COWER_HEIGHT) : dimensions;
    }


    public HarrowerProfession getProfession() {
        return HarrowerProfession.byId(this.entityData.get(PROFESSION));
    }

    public void setProfession(HarrowerProfession profession) {
        this.entityData.set(PROFESSION, profession.ordinal());
    }

    public boolean isBlowingHorn() {
        return this.entityData.get(BLOWING);
    }

    public int getCowerTicks() {
        return this.entityData.get(COWER);
    }

    public boolean isCowering() {
        return getCowerTicks() > 0;
    }

    public int getHornTicks() {
        return this.hornTicks;
    }

    public void setAlarmist(boolean alarmist) {
        this.alarmist = alarmist;
    }

    public boolean isTicketSeller() {
        return this.entityData.get(TICKET_SELLER);
    }

    public void setTicketSeller(boolean seller) {
        this.entityData.set(TICKET_SELLER, seller);
        if (seller) {
            this.setPersistenceRequired();
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ObjectRegistry.MYSTERIOUS_TICKET.get()));
            this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            if (this.offers != null && this.offers.stream().noneMatch(offer -> offer.getResult().is(ObjectRegistry.MYSTERIOUS_TICKET.get()) && offer.getMaxUses() >= TICKET_USES)) {
                this.offers = null;
            }
        }
    }

    @Override
    public void travel(@NotNull Vec3 movement) {
        super.travel(this.isTicketSeller() || this.isCowering() ? new Vec3(0.0D, movement.y, 0.0D) : movement);
    }

    public static boolean isDisguised(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ObjectRegistry.RAIDER_MASK.get());
    }

    public boolean canSoundAlarm() {
        return this.alarmist && !this.isTicketSeller() && PlatformHelper.isHarrowerAlarmEnabled() && this.alarmCooldown <= 0 && !isBlowingHorn() && this.squadDelay < 0
                && !(this.level() instanceof ServerLevel serverLevel && RaiderSpawner.hasEnoughHelp(serverLevel, this.blockPosition()));
    }

    public void soundAlarm(LivingEntity target) {
        if (!canSoundAlarm()) {
            return;
        }
        if (isTrading()) {
            this.setTradingPlayer(null);
        }
        this.alarmTarget = target.getUUID();
        this.buttonTarget = null;
        this.alarmCooldown = DifficultyScale.duration(this.level(), PlatformHelper.getHarrowerAlarmCooldown(), 1.5D, 0.7D);
        this.getNavigation().stop();
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOAT_HORN));
        this.entityData.set(BLOWING, true);
    }

    public void raiseAlarm(LivingEntity target) {
        if (!canSoundAlarm()) {
            return;
        }
        if (HarrowerPressButtonGoal.findButton(this) == null) {
            soundAlarm(target);
            return;
        }
        if (isTrading()) {
            this.setTradingPlayer(null);
        }
        this.buttonTarget = target.getUUID();
    }

    @Nullable
    public LivingEntity getButtonTarget() {
        if (this.buttonTarget != null && this.level() instanceof ServerLevel serverLevel && serverLevel.getEntity(this.buttonTarget) instanceof LivingEntity living && living.isAlive()) {
            return living;
        }
        this.buttonTarget = null;
        return null;
    }

    public void onButtonPressed() {
        this.buttonTarget = null;
        this.alarmCooldown = DifficultyScale.duration(this.level(), PlatformHelper.getHarrowerAlarmCooldown(), 1.5D, 0.7D);
    }

    public void setHome(BlockPos pos) {
        this.home = pos.immutable();
        this.restrictTo(this.home, HOME_RADIUS);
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
        if (isBlowingHorn()) {
            this.hornTicks++;
        }
        if (this.level().isClientSide()) {
            this.hornAnimationState.animateWhen(isBlowingHorn(), this.tickCount);
            return;
        }
        if (this.alarmCooldown > 0) {
            this.alarmCooldown--;
        }
        int cower = getCowerTicks();
        if (cower > 0) {
            this.getNavigation().stop();
            this.entityData.set(COWER, cower - 1);
        }
        if (isBlowingHorn()) {
            this.getNavigation().stop();
            if (this.hornTicks == HORN_SOUND_TICK) {
                this.level().broadcastEntityEvent(this, HORN_EVENT);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 2.4D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
            if (this.hornTicks >= HORN_LENGTH) {
                this.entityData.set(BLOWING, false);
                this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                this.squadDelay = SQUAD_DELAY;
            }
        }
        if (this.squadDelay >= 0 && --this.squadDelay < 0) {
            summonSquad();
        }
    }

    private void summonSquad() {
        if (!(this.level() instanceof ServerLevel serverLevel) || this.alarmTarget == null) {
            return;
        }
        Entity target = serverLevel.getEntity(this.alarmTarget);
        this.alarmTarget = null;
        if (target instanceof ServerPlayer player && (!player.isAlive() || player.isCreative() || player.isSpectator())) {
            return;
        }
        if (target instanceof LivingEntity living && living.isAlive()) {
            RaiderSpawner.summonSquad(serverLevel, this.blockPosition(), living);
        }
    }

    @Override
    public @NotNull InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
        if (!this.isAlive() || isBlowingHorn() || isTrading()) {
            return super.mobInteract(player, hand);
        }
        if (!isDisguised(player)) {
            if (!this.level().isClientSide()) {
                this.playSound(SoundEvents.VINDICATOR_AMBIENT, 1.0F, this.getVoicePitch());
                if (!player.isCreative()) {
                    raiseAlarm(player);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        if (!this.level().isClientSide() && !this.getOffers().isEmpty()) {
            this.setTradingPlayer(player);
            this.openTradingScreen(player, this.getDisplayName(), 1);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (HarvestBrawlStars.isPillager(source.getEntity())) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide() && this.isAlive()) {
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Player player && (player.isCreative() || player.isSpectator())) && canSoundAlarm()) {
                raiseAlarm(attacker);
            } else if (!isBlowingHorn()) {
                if (isTrading()) {
                    this.setTradingPlayer(null);
                }
                this.entityData.set(COWER, Courier.COWER_LENGTH);
            }
        }
        return hurt;
    }

    @Override
    public @Nullable Player getTradingPlayer() {
        return this.tradingPlayer;
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        this.tradingPlayer = player;
    }

    public boolean isTrading() {
        return this.tradingPlayer != null;
    }

    @Override
    public @NotNull MerchantOffers getOffers() {
        if (this.level().isClientSide()) {
            throw new IllegalStateException("Cannot load Harrower offers on the client");
        }
        if (this.offers == null) {
            this.offers = new MerchantOffers();
            updateTrades();
        }
        return this.offers;
    }

    @Override
    public void overrideOffers(@NotNull MerchantOffers offers) {
    }

    @Override
    public void notifyTrade(@NotNull MerchantOffer offer) {
        offer.increaseUses();
        this.ambientSoundTime = -this.getAmbientSoundInterval();
        rewardTradeXp(offer);
    }

    @Override
    public void notifyTradeUpdated(@NotNull ItemStack stack) {
        if (!this.level().isClientSide() && this.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundTime = -this.getAmbientSoundInterval();
            this.playSound(getTradeUpdatedSound(!stack.isEmpty()), this.getSoundVolume(), this.getVoicePitch());
        }
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide();
    }

    @Override
    public void die(@NotNull DamageSource source) {
        super.die(source);
        this.setTradingPlayer(null);
    }

    private void updateTrades() {
        MerchantOffers offers = this.getOffers();
        if (this.isTicketSeller()) {
            offers.add(sell(ObjectRegistry.MYSTERIOUS_TICKET.get(), 24, 1, TICKET_USES));
            return;
        }
        switch (getProfession()) {
            case FARMER -> {
                offers.add(sell(Items.WHEAT, 1, 12, 16));
                offers.add(sell(ObjectRegistry.HAY_PILE.get(), 1, 6, 12));
                offers.add(sell(ObjectRegistry.WATER_PUMP.get(), 6, 1, 3));
                offers.add(sell(ObjectRegistry.WATER_TANK.get(), 5, 1, 4));
                offers.add(sell(ObjectRegistry.PIPE.get(), 1, 4, 16));
                offers.add(sell(ObjectRegistry.PIPE_CLAMP.get(), 1, 4, 12));
                offers.add(sell(ObjectRegistry.PIPE_SUPPORT.get(), 1, 4, 12));
            }
            case SHEPHERD -> {
                offers.add(sell(ObjectRegistry.RAIDER_MASK.get(), 8, 1, 2));
                offers.add(sell(Items.BROWN_WOOL, 1, 4, 16));
                offers.add(sell(Items.SHEARS, 2, 1, 6));
            }
            case BUTCHER -> {
                offers.add(sell(ObjectRegistry.HARVESTFALL_STEW.get(), 2, 1, 8));
                offers.add(sell(Items.COOKED_MUTTON, 1, 4, 16));
                offers.add(sell(ObjectRegistry.WEATHERED_SMOKEHOUSE.get(), 4, 1, 4));
            }
            case MASON -> {
                int bricks = 12 + this.random.nextInt(13);
                offers.add(sell(ObjectRegistry.DUSTCLAY_BRICKS.get(), 3 + (bricks - 12) / 4, bricks, 12));
                offers.add(sell(ObjectRegistry.CALICHE_BRICKS.get(), 1, 8, 16));
                offers.add(sell(ObjectRegistry.PARCHED_SHINGLES.get(), 1, 8, 16));
                offers.add(sellRunestone(ObjectRegistry.SUNDERING_RUNESTONE.get(), 1 + this.random.nextInt(3), 12));
                offers.add(sellRunestone(ObjectRegistry.GEARBREAKER_RUNESTONE.get(), 1 + this.random.nextInt(5), 6));
                offers.add(new MerchantOffer(new ItemCost(ObjectRegistry.REAVERS_MARK.get(), 24), new ItemStack(ObjectRegistry.TRUESIGHT_GOGGLES.get()), 1, 15, 0.05F));
                offers.add(sellRunestone(ObjectRegistry.RAIDBREAKER_RUNESTONE.get(), 1 + this.random.nextInt(5), 6));
            }
            case CARTOGRAPHER -> offers.add(sell(ObjectRegistry.MYSTERIOUS_TICKET.get(), 24, 1, 1));
        }
    }

    private MerchantOffer sellRunestone(RunestoneItem runestone, int level, int marksPerLevel) {
        return new MerchantOffer(new ItemCost(ObjectRegistry.REAVERS_MARK.get(), Math.min(64, marksPerLevel * level)), runestone.create(this.level().registryAccess(), level), 1, 15, 0.05F);
    }

    private static MerchantOffer sell(ItemLike item, int marks, int count, int uses) {
        return new MerchantOffer(new ItemCost(ObjectRegistry.REAVERS_MARK.get(), marks), new ItemStack(item, count), uses, 5, 0.05F);
    }

    private void rewardTradeXp(MerchantOffer offer) {
        if (offer.shouldRewardExp()) {
            this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(), 3 + this.random.nextInt(4)));
        }
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public void applyRaidBuffs(@NotNull ServerLevel level, int wave, boolean unused) {
    }

    @Override
    public @NotNull SoundEvent getCelebrateSound() {
        return SoundEvents.VINDICATOR_CELEBRATE;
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
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean isPreventingPlayerRest(@NotNull Player player) {
        return false;
    }

    @Override
    public float getWalkTargetValue(@NotNull BlockPos pos, @NotNull LevelReader level) {
        return 0.0F;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        setProfession(HarrowerProfession.values()[level.getRandom().nextInt(HarrowerProfession.values().length)]);
        if (this.home == null) {
            setHome(this.blockPosition());
        }
        if (spawnType != MobSpawnType.EVENT) {
            this.setPersistenceRequired();
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTicketSeller();
    }

    @Override
    public float getVoicePitch() {
        return 1.9F + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == HORN_EVENT) {
            OccludedSounds.play(this, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(), this.getSoundSource(), HORN_VOLUME, 0.85F);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isTrading() ? SoundEvents.VINDICATOR_AMBIENT : SoundEvents.PILLAGER_AMBIENT;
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
    public @NotNull SoundEvent getNotifyTradeSound() {
        return SoundEvents.VINDICATOR_CELEBRATE;
    }

    private SoundEvent getTradeUpdatedSound(boolean positive) {
        return positive ? SoundEvents.VINDICATOR_CELEBRATE : SoundEvents.VINDICATOR_AMBIENT;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Profession", getProfession().ordinal());
        tag.putInt("AlarmCooldown", this.alarmCooldown);
        tag.putBoolean("Alarmist", this.alarmist);
        tag.putBoolean("TicketSeller", this.isTicketSeller());
        if (this.home != null) {
            tag.put("Home", NbtUtils.writeBlockPos(this.home));
        }
        if (this.offers != null) {
            MerchantOffers.CODEC.encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), this.offers).ifSuccess(offers -> tag.put("Offers", offers));
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setProfession(HarrowerProfession.byId(tag.getInt("Profession")));
        this.alarmCooldown = tag.getInt("AlarmCooldown");
        this.alarmist = !tag.contains("Alarmist") || tag.getBoolean("Alarmist");
        if (tag.contains("Offers")) {
            MerchantOffers.CODEC.parse(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag.get("Offers")).ifSuccess(offers -> this.offers = offers);
        }
        this.setTicketSeller(tag.getBoolean("TicketSeller"));
        NbtUtils.readBlockPos(tag, "Home").ifPresent(this::setHome);
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void pickUpItem(@NotNull ItemEntity item) {
    }

    @Override
    public boolean wantsToPickUp(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return HarvestBrawlStars.isPillager(entity) || super.isAlliedTo(entity);
    }
}
