package net.satisfy.harvestfall.core.entity;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.ai.CourierFollowEscortGoal;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Courier extends PathfinderMob {
    public static final int COWER_LENGTH = 60;
    public static final float COWER_HEIGHT = 0.65F;
    private static final double ALERT_RANGE = 24.0D;
    private static final double PATROL_DESPAWN_DISTANCE = 16384.0D;
    private static final EntityDataAccessor<Integer> COWER = SynchedEntityData.defineId(Courier.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHIELDED = SynchedEntityData.defineId(Courier.class, EntityDataSerializers.BOOLEAN);
    private static final int SHIELD_CHECK_INTERVAL = 10;
    private static final float MAX_RIDING_HEAD_TURN = 75.0F;
    private static final String HORSE_TAG = "harvestfall_courier_horse";
    private static final int ESCORT_MISSING_LIMIT = 20 * 30;
    private static final int CHEST_SEARCH_RANGE = 3;
    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(Registries.LOOT_TABLE, Harvestfall.identifier("chests/courier_chest"));


    @Nullable
    private UUID escortLeaderId;
    private final List<UUID> escortIds = new ArrayList<>();
    private int escortMissingTicks;

    public Courier(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getCourierHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new CourierFollowEscortGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COWER, 0);
        builder.define(SHIELDED, false);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (COWER.equals(accessor)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        EntityDimensions dimensions = super.getDefaultDimensions(pose);
        return isCowering() ? dimensions.scale(1.0F, Courier.COWER_HEIGHT) : dimensions;
    }

    public int getCowerTicks() {
        return this.entityData.get(COWER);
    }

    public boolean isCowering() {
        return getCowerTicks() > 0;
    }

    public static void equipHorse(Horse horse) {
        horse.setTamed(true);
        horse.equipSaddle(new ItemStack(Items.SADDLE), null);
        horse.setBodyArmorItem(new ItemStack(ObjectRegistry.BATTERED_HORSE_ARMOR.get()));
        horse.addTag(HORSE_TAG);
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (reason == RemovalReason.DISCARDED && this.getVehicle() instanceof Horse horse && horse.getTags().contains(HORSE_TAG)) {
            horse.discard();
        }
        super.remove(reason);
    }

    public boolean isShielded() {
        return this.entityData.get(SHIELDED);
    }

    public void addEscort(UUID id) {
        this.escortIds.add(id);
        this.entityData.set(SHIELDED, true);
    }

    public void removeEscort(UUID id) {
        if (this.escortIds.remove(id)) {
            updateShield();
        }
    }

    private void updateShield() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean anyLoaded = false;
        for (UUID id : List.copyOf(this.escortIds)) {
            Entity entity = serverLevel.getEntity(id);
            if (entity == null) {
                continue;
            }
            if (entity instanceof Ironwarden warden && warden.isAlive()) {
                anyLoaded = true;
            } else {
                this.escortIds.remove(id);
            }
        }
        this.escortMissingTicks = anyLoaded || this.escortIds.isEmpty() ? 0 : this.escortMissingTicks + SHIELD_CHECK_INTERVAL;
        if (this.escortMissingTicks >= ESCORT_MISSING_LIMIT) {
            this.escortIds.clear();
        }
        boolean shielded = !this.escortIds.isEmpty();
        if (shielded != isShielded()) {
            this.entityData.set(SHIELDED, shielded);
            if (!shielded) {
                serverLevel.sendParticles(ParticleTypeRegistry.ELECTRIC_SPARK.get(), this.getX(), this.getY() + 1.0D, this.getZ(), 30, 0.5D, 0.8D, 0.5D, 0.1D);
                this.playSound(SoundEvents.SHIELD_BREAK, 1.0F, 1.0F);
            }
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
            return;
        }
        if (this.tickCount % SHIELD_CHECK_INTERVAL == 0) {
            updateShield();
        }
        int cower = getCowerTicks();
        if (cower > 0) {
            this.getNavigation().stop();
            this.entityData.set(COWER, cower - 1);
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        if (this.getVehicle() instanceof LivingEntity mount) {
            this.yBodyRot = mount.yBodyRot;
            this.yBodyRotO = mount.yBodyRotO;
            this.yHeadRot = this.yBodyRot + Mth.clamp(Mth.wrapDegrees(this.yHeadRot - this.yBodyRot), -MAX_RIDING_HEAD_TURN, MAX_RIDING_HEAD_TURN);
            this.setYRot(this.yHeadRot);
        }
    }

    @Override
    public void travel(@NotNull Vec3 movement) {
        super.travel(isCowering() ? new Vec3(0.0D, movement.y, 0.0D) : movement);
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (HarvestBrawlStars.isPillager(source.getEntity())) {
            return false;
        }
        if (isShielded() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (!this.level().isClientSide() && source.getEntity() instanceof LivingEntity attacker) {
                this.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1.0F, 0.6F + this.random.nextFloat() * 0.2F);
                this.entityData.set(COWER, COWER_LENGTH);
                alertEscort(attacker);
            }
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide() && this.isAlive()) {
            this.entityData.set(COWER, COWER_LENGTH);
            if (source.getEntity() instanceof LivingEntity attacker) {
                alertEscort(attacker);
            }
        }
        return hurt;
    }

    private void alertEscort(LivingEntity attacker) {
        if (attacker instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        for (Outlaw raider : this.level().getEntitiesOfClass(Outlaw.class, this.getBoundingBox().inflate(ALERT_RANGE), Outlaw::isAlive)) {
            if (raider.getTarget() == null) {
                raider.setTarget(attacker);
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(@NotNull ServerLevel level, @NotNull DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        BlockPos.findClosestMatch(this.blockPosition(), CHEST_SEARCH_RANGE, CHEST_SEARCH_RANGE, pos -> canPlaceChest(level, pos)).ifPresentOrElse(pos -> {
            BlockState chest = Blocks.CHEST.defaultBlockState()
                    .setValue(ChestBlock.FACING, Direction.fromYRot(this.yBodyRot).getOpposite())
                    .setValue(ChestBlock.WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
            level.setBlock(pos, chest, Block.UPDATE_ALL);
            RandomizableContainer.setBlockEntityLootTable(level, this.random, pos, CHEST_LOOT);
        }, () -> {
            LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, this.position()).create(LootContextParamSets.CHEST);
            level.getServer().reloadableRegistries().getLootTable(CHEST_LOOT).getRandomItems(params, this.random.nextLong()).forEach(this::spawnAtLocation);
        });
    }

    private static boolean canPlaceChest(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        FluidState fluid = level.getFluidState(pos);
        return state.canBeReplaced() && (fluid.isEmpty() || fluid.isSourceOfType(Fluids.WATER)) && !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
    }

    public @Nullable UUID getEscortLeaderId() {
        return this.escortLeaderId;
    }

    public void setEscortLeaderId(@Nullable UUID id) {
        this.escortLeaderId = id;
    }

    public @Nullable Outlaw findEscortLeader() {
        if (this.escortLeaderId == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        if (serverLevel.getEntity(this.escortLeaderId) instanceof Outlaw leader && leader.isAlive()) {
            return leader;
        }
        Outlaw successor = Outlaw.findSuccessor(this, this.escortLeaderId);
        this.escortLeaderId = successor != null ? successor.getUUID() : null;
        return successor;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return this.escortLeaderId == null || distance > PATROL_DESPAWN_DISTANCE;
    }

    @Override
    public float getVoicePitch() {
        return 1.3F + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isCowering() ? null : SoundEvents.PILLAGER_AMBIENT;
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
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.escortLeaderId != null) {
            tag.putUUID("EscortLeaderId", this.escortLeaderId);
        }
        ListTag escorts = new ListTag();
        for (UUID id : this.escortIds) {
            escorts.add(NbtUtils.createUUID(id));
        }
        tag.put("Escorts", escorts);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.escortLeaderId = tag.hasUUID("EscortLeaderId") ? tag.getUUID("EscortLeaderId") : null;
        this.escortIds.clear();
        for (Tag escort : tag.getList("Escorts", Tag.TAG_INT_ARRAY)) {
            this.escortIds.add(NbtUtils.loadUUID(escort));
        }
        this.entityData.set(SHIELDED, !this.escortIds.isEmpty());
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return HarvestBrawlStars.isPillager(entity) || super.isAlliedTo(entity);
    }
}
