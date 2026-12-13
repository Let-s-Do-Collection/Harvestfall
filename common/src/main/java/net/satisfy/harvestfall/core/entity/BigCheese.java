package net.satisfy.harvestfall.core.entity;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.block.entity.LockedRustBandedDoorBlockEntity;
import net.satisfy.harvestfall.core.ward.WardHull;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock.Tile;
import net.satisfy.harvestfall.core.block.entity.DiscoBallBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.util.PersonalLoot;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BigCheese extends AbstractIllager implements PowerableMob {
    private static volatile boolean motif;
    public static final ResourceKey<DamageType> CHAMPAGNE_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("champagne"));
    public static final ResourceKey<DamageType> STEAM_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("steam"));
    public static final ResourceKey<DamageType> SHOCK_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("shock"));
    public static final float BEATS_PER_TICK = 141.5F / 1200.0F;
    public static final int DEATH_SPIN_END = 40;
    public static final int DEATH_POINT = 52;
    public static final int DEATH_COLLAPSE = 74;
    public static final int DEATH_IMPACT = 86;
    public static final int DEATH_FINALE = 100;
    static final int FLOOR_REFRESH = 100;
    static final double ARENA_RANGE = 24.0D;
    static final double LOOK_RANGE = 32.0D;
    private static final float FIRST_PACK = 0.9F;
    private static final EntityDataAccessor<Boolean> AFTERHOUR = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> MUSIC = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> WAVE = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SPOTTED = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> ARENA = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Boolean> SPRAYING = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceKey<LootTable> REWARD_LOOT = ResourceKey.create(Registries.LOOT_TABLE, Harvestfall.identifier("chests/big_cheese_reward"));
    private static final int ARENA_RADIUS = 10;
    private static final int ARENA_BELOW = 9;
    private static final int ARENA_ABOVE = 7;
    private static final int HULL_REFRESH = 40;
    private static final int SPOT_TICKS = 30;
    private static final float STEAM_BACK_SHARE = 0.075F;
    private static final long BEAT_CYCLE = 19200L;
    private static final double WAKE_RANGE = 12.0D;
    private static final int DEATH_LENGTH = 110;
    private static final double QUIET_RANGE = 48.0D;
    private static final float SPRAY_BLEND = 4.0F;
    private static final float LOOK_SPEED = 30.0F;
    private static final float TURN_SPEED = 12.0F;

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private final BigCheeseStage stage = new BigCheeseStage(this);
    private final BigCheeseCrowd crowd = new BigCheeseCrowd(this, this.stage);
    private final BigCheeseSpray spray = new BigCheeseSpray(this, this.stage);
    private final BigCheeseDance dance = new BigCheeseDance(this, this.stage);
    private final BigCheeseAfterhour finale = new BigCheeseAfterhour(this, this.stage);
    private boolean awake;
    private int spotting = -1;
    private int spotRelease;
    private boolean crowded;
    private int packs;
    private boolean toughened;
    private boolean finished;
    private boolean afterhour;
    private float sprayStart = -100.0F;
    private float sprayEnd = -100.0F;
    private List<LockedRustBandedDoorBlockEntity.Face> hull = List.of();
    private long hullScan = -HULL_REFRESH;

    public BigCheese(EntityType<? extends BigCheese> type, Level level) {
        super(type, level);
        this.xpReward = 100;
        this.setPersistenceRequired();
        this.setCanJoinRaid(false);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ObjectRegistry.CHAMPAGNE_BOTTLE.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getBigCheeseHealth())
                .add(Attributes.ARMOR, PlatformHelper.getBigCheeseArmor())
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public @NotNull IllagerArmPose getArmPose() {
        return IllagerArmPose.CELEBRATING;
    }

    @Override
    protected void customServerAiStep() {
        if (this.tickCount % 10 == 0) {
            updateBossBarViewers();
        }
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level();
        if (this.entityData.get(ARENA).isEmpty()) {
            this.entityData.set(ARENA, Optional.of(this.blockPosition()));
        }
        if (this.afterhour) {
            this.finale.scanSpeakers(level);
        }
        if (this.entityData.get(SHIELD) != shielded()) {
            this.entityData.set(SHIELD, shielded());
        }
        if (this.afterhour) {
            this.finale.tick(level);
            faceNearestPlayer();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            return;
        }
        if (!this.crowded) {
            this.crowded = true;
            if (!this.dance.isDancing()) {
                this.stage.collectSpotlights();
                this.stage.releaseSpotlights();
            }
            if (level.getBlockState(this.blockPosition().below()).is(Blocks.REDSTONE_LAMP)) {
                this.crowd.spawnRavingPillagers(level);
            }
        }
        if (!this.awake) {
            tickSpotting(level);
        } else if (this.spotRelease > 0 && --this.spotRelease == 0 && !this.dance.isDancing()) {
            this.stage.releaseSpotlights();
        }
        if (this.awake && this.packs == 0 && !this.dance.isDancing() && this.getHealth() <= this.getMaxHealth() * FIRST_PACK) {
            callPack(level, 0);
        }
        if (this.dance.isDancing()) {
            this.dance.tick(level);
        } else {
            this.dance.tickBeat(level);
        }
        if (this.awake && !this.dance.isDancing()) {
            this.spray.tick(level);
        }
        faceNearestPlayer();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        boolean bypass = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (shielded() && !bypass) {
            if (source.getEntity() instanceof Player && this.level() instanceof ServerLevel level) {
                level.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 1.2F);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void setHealth(float health) {
        if (this.afterhour || this.dance == null) {
            super.setHealth(health);
            return;
        }
        int rounds = this.dance.rounds();
        if (!this.firstTick && !this.finished && !this.level().isClientSide && rounds < BigCheeseDance.ROUNDS && !this.dance.isDancing()) {
            float threshold = Math.max(1.0F, this.getMaxHealth() * (BigCheeseDance.ROUNDS - 1 - rounds) / BigCheeseDance.ROUNDS);
            if (health <= threshold) {
                super.setHealth(threshold);
                this.awake = true;
                this.dance.start();
                return;
            }
        }
        super.setHealth(health);
    }

    @Override
    public void kill() {
        this.finished = true;
        super.kill();
    }

    public boolean isSpraying() {
        return this.entityData.get(SPRAYING);
    }

    public float sprayWeight(float ageInTicks) {
        float since = ageInTicks - (this.isSpraying() ? this.sprayStart : this.sprayEnd);
        float k = Mth.clamp(since / SPRAY_BLEND, 0.0F, 1.0F);
        k = k * k * (3.0F - 2.0F * k);
        return this.isSpraying() ? k : 1.0F - k;
    }

    public float sprayAim(float ageInTicks) {
        if (!this.isSpraying()) {
            return 1.0F;
        }
        float k = Mth.clamp((ageInTicks - this.sprayStart - BigCheeseSpray.SPRAY_WINDUP) / SPRAY_BLEND, 0.0F, 1.0F);
        return k * k * (3.0F - 2.0F * k);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SPRAYING.equals(key) && this.level().isClientSide) {
            if (this.isSpraying()) {
                this.sprayStart = this.tickCount;
            } else {
                this.sprayEnd = this.tickCount;
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPRAYING, false);
        builder.define(AFTERHOUR, false);
        builder.define(MUSIC, true);
        builder.define(WAVE, 0);
        builder.define(SHIELD, false);
        builder.define(SPOTTED, false);
        builder.define(ARENA, Optional.empty());
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        if (spawnType == MobSpawnType.STRUCTURE) {
            this.entityData.set(ARENA, Optional.of(this.blockPosition()));
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
    }

    void syncSpraying(boolean spraying) {
        this.entityData.set(SPRAYING, spraying);
    }

    void syncWave(int wave) {
        this.entityData.set(WAVE, wave);
    }

    boolean inAfterhour() {
        return this.afterhour;
    }

    private boolean shielded() {
        if (this.finished) {
            return false;
        }
        return this.dance.isDancing() || this.afterhour && (!this.finale.isReady() || this.finale.speakersUp());
    }

    boolean isShieldUp() {
        return shielded();
    }

    @Override
    public boolean isPowered() {
        return this.entityData.get(SHIELD);
    }

    public boolean isSpotted() {
        return this.entityData.get(SPOTTED);
    }

    private void tickSpotting(ServerLevel level) {
        if (this.spotting < 0) {
            if (fighters().isEmpty()) {
                return;
            }
            this.spotting = SPOT_TICKS;
            this.entityData.set(SPOTTED, true);
            toughen();
            this.stage.collectSpotlights();
            Player spotted = fighters().getFirst();
            this.stage.aimAll(spotted.blockPosition().below());
            this.stage.cue(SpotlightBlockEntity.Cue.ALERT);
            this.stage.mood(DiscoBallBlockEntity.Mood.ALERT);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAID_HORN, SoundSource.HOSTILE, 0.8F, 1.0F);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 2.0F, 0.7F);
            return;
        }
        if (--this.spotting > 0) {
            return;
        }
        this.spotting = -1;
        this.entityData.set(SPOTTED, false);
        this.spotRelease = SPOT_TICKS;
        this.awake = true;
    }

    public boolean isAfterhour() {
        return this.entityData.get(AFTERHOUR);
    }

    public boolean isMusicOn() {
        return this.entityData.get(MUSIC);
    }

    void startAfterhour() {
        this.afterhour = true;
        this.finale.begin();
        this.dance.stop();
        this.entityData.set(AFTERHOUR, true);
        this.entityData.set(MUSIC, true);
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(scaledHealth(PlatformHelper.getBigCheeseAfterhourHealth()));
        }
        super.setHealth(this.getMaxHealth());
        this.stage.releaseSpotlights();
    }

    void callPack(ServerLevel level, int pack) {
        this.packs = pack + 1;
        this.crowd.callPack(level, pack);
    }

    float rest() {
        return this.getHealth() / this.getMaxHealth();
    }

    <T> T pick(T easy, T normal, T hard) {
        return DifficultyScale.pick(this.level(), easy, normal, hard);
    }

    private double scaledHealth(double base) {
        double extra = pick(0.0D, 0.0D, 0.25D) * Math.max(0, fighters().size() - 1);
        return Math.max(1.0D, base * (pick(0.75D, 1.0D, 1.25D) + extra));
    }

    private void toughen() {
        if (this.toughened) {
            return;
        }
        this.toughened = true;
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            float share = this.getHealth() / this.getMaxHealth();
            health.setBaseValue(scaledHealth(PlatformHelper.getBigCheeseHealth()));
            super.setHealth(this.getMaxHealth() * share);
        }
    }

    void takeSteamBack(ServerLevel level, DamageSource source) {
        float amount = this.getMaxHealth() * STEAM_BACK_SHARE;
        if (this.getHealth() <= amount) {
            this.finished = true;
            this.hurt(this.damageSources().genericKill(), Float.MAX_VALUE);
            return;
        }
        this.setHealth(this.getHealth() - amount);
        level.broadcastDamageEvent(this, source);
        this.playHurtSound(source);
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        return this.isDeadOrDying() ? animStep : super.tickHeadTurn(yRot, animStep);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this.deathTime > 8 && this.deathTime < DEATH_SPIN_END && this.deathTime % 3 == 0) {
            float angle = this.deathTime * 0.7F;
            level.sendParticles(ParticleTypes.NOTE, x + Mth.cos(angle) * 1.3D, y + 1.6D, z + Mth.sin(angle) * 1.3D, 0, (this.deathTime % 24) / 24.0D, 0.0D, 0.0D, 1.0D);
        }
        if (this.deathTime >= DEATH_POINT && this.deathTime < DEATH_COLLAPSE) {
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            double tipX = x - Mth.cos(yaw) * 0.55D - Mth.sin(yaw) * 0.2D;
            double tipZ = z - Mth.sin(yaw) * 0.55D + Mth.cos(yaw) * 0.2D;
            if (this.deathTime == DEATH_POINT) {
                level.playSound(null, x, y, z, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.5F, 1.6F);
                level.sendParticles(ParticleTypes.END_ROD, tipX, y + 2.1D, tipZ, 12, 0.05D, 0.4D, 0.05D, 0.08D);
            } else if (this.deathTime % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, tipX, y + 2.1D, tipZ, 1, 0.02D, 0.02D, 0.02D, 0.03D);
            }
        }
        if (this.deathTime == DEATH_IMPACT) {
            BlockState ground = level.getBlockState(this.getOnPos());
            if (!ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), x, y + 0.1D, z, 24, 0.7D, 0.05D, 0.7D, 0.05D);
            }
            level.playSound(null, x, y, z, SoundEvents.GENERIC_BIG_FALL, SoundSource.HOSTILE, 1.5F, 0.8F);
        }
        if (this.deathTime == DEATH_FINALE) {
            level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.HOSTILE, 2.5F, 1.0F);
            level.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.HOSTILE, 2.5F, 1.0F);
            level.sendParticles(ParticleTypes.FIREWORK, x, y + 1.0D, z, 60, 0.4D, 0.4D, 0.4D, 0.25D);
            for (int i = 0; i < 12; i++) {
                double angle = i * Mth.TWO_PI / 12.0D;
                level.sendParticles(ParticleTypes.NOTE, x + Math.cos(angle) * 1.5D, y + 1.2D + (i % 3) * 0.4D, z + Math.sin(angle) * 1.5D, 0, i / 12.0D, 0.0D, 0.0D, 1.0D);
            }
        }
        if (this.deathTime >= DEATH_LENGTH && !this.isRemoved()) {
            level.broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void die(@NotNull DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            celebrate(level);
            leaveRewardChest(level);
            for (Speaker speaker : level.getEntitiesOfClass(Speaker.class, this.getBoundingBox().inflate(ARENA_RANGE + 8.0D))) {
                speaker.discard();
            }
        }
    }

    private void leaveRewardChest(ServerLevel level) {
        BlockPos origin = this.blockPosition();
        for (int radius = 0; radius <= 4; radius++) {
            for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -1, -radius), origin.offset(radius, 2, radius))) {
                if (level.getBlockState(pos).canBeReplaced() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                    BlockPos chest = pos.immutable();
                    level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, this.getDirection().getOpposite()), Block.UPDATE_ALL);
                    if (level.getBlockEntity(chest) instanceof PersonalLoot.Holder holder) {
                        holder.harvestfall$personalLoot().setTable(REWARD_LOOT);
                    }
                    level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, chest.getX() + 0.5D, chest.getY() + 1.0D, chest.getZ() + 0.5D, 40, 0.4D, 0.6D, 0.4D, 0.3D);
                    return;
                }
            }
        }
        this.spawnAtLocation(ObjectRegistry.HOMESTONE.get());
    }

    private void celebrate(ServerLevel level) {
        List<BlockPos> floor = this.stage.floor();
        if (floor.isEmpty()) {
            this.stage.collectFloor();
        }
        this.stage.collectSpotlights();
        this.dance.clearSafe();
        this.finale.calm();
        AABB room = this.finale.room();
        Vec3 middle;
        if (room != null) {
            middle = room.getCenter();
        } else if (!floor.isEmpty()) {
            double x = 0.0D;
            double z = 0.0D;
            for (BlockPos pos : floor) {
                x += pos.getX() + 0.5D;
                z += pos.getZ() + 0.5D;
            }
            middle = new Vec3(x / floor.size(), floor.get(0).getY(), z / floor.size());
        } else {
            middle = this.position();
        }
        BlockPos center = BlockPos.containing(middle.x, floor.isEmpty() ? this.getY() - 1.0D : floor.get(0).getY(), middle.z);
        this.stage.finale(center);
        this.stage.paintAll(level, Tile.GREEN, true);
        this.stage.mood(DiscoBallBlockEntity.Mood.WIN);
        this.entityData.set(WAVE, 0);
    }

    DamageSource damage(ServerLevel level, ResourceKey<DamageType> type) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), this);
    }

    public int getWave() {
        return this.entityData.get(WAVE);
    }

    public static boolean keepsQuiet(LevelAccessor level, double x, double y, double z, MobSpawnType type) {
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
            return false;
        }
        AABB area = new AABB(x, y, z, x, y, z).inflate(QUIET_RANGE);
        return !level.getEntitiesOfClass(BigCheese.class, area, BigCheese::isAlive).isEmpty();
    }

    public @Nullable AABB arena() {
        return this.entityData.get(ARENA).map(center -> new AABB(
                center.getX() - ARENA_RADIUS, center.getY() - ARENA_BELOW, center.getZ() - ARENA_RADIUS,
                center.getX() + ARENA_RADIUS + 1, center.getY() + ARENA_ABOVE + 1, center.getZ() + ARENA_RADIUS + 1)).orElse(null);
    }

    public List<LockedRustBandedDoorBlockEntity.Face> hull() {
        long time = this.level().getGameTime();
        if (time - this.hullScan >= HULL_REFRESH) {
            this.hullScan = time;
            this.hull = scanHull();
        }
        return this.hull;
    }

    private List<LockedRustBandedDoorBlockEntity.Face> scanHull() {
        AABB arena = arena();
        return arena == null ? List.of() : List.copyOf(WardHull.scan(this.level(), arena));
    }

    public static List<AABB> arenas(Level level, Vec3 near) {
        List<AABB> arenas = new ArrayList<>();
        for (BigCheese boss : level.getEntitiesOfClass(BigCheese.class, new AABB(near, near).inflate(ARENA_RANGE + ARENA_RADIUS), BigCheese::isAlive)) {
            AABB arena = boss.arena();
            if (arena != null) {
                arenas.add(arena);
            }
        }
        return arenas;
    }

    public static boolean protects(Level level, BlockPos pos) {
        Vec3 center = pos.getCenter();
        return arenas(level, center).stream().anyMatch(arena -> arena.contains(center));
    }

    public static boolean isMotif() {
        return motif;
    }

    public static void setMotif(boolean active) {
        motif = active;
    }

    public static float beats(long gameTime, float partialTick) {
        return (gameTime % BEAT_CYCLE + partialTick) * BEATS_PER_TICK;
    }

    private void faceNearestPlayer() {
        Player target = this.spray.target();
        Player player = target != null ? target : this.level().getNearestPlayer(this, LOOK_RANGE);
        if (player == null) {
            return;
        }
        this.getLookControl().setLookAt(player, LOOK_SPEED, LOOK_SPEED);
        float wanted = (float) (Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), wanted, TURN_SPEED));
        this.yBodyRot = this.getYRot();
    }

    private void updateBossBarViewers() {
        AABB arena = this.getBoundingBox().inflate(ARENA_RANGE);
        for (ServerPlayer player : List.copyOf(this.bossEvent.getPlayers())) {
            if (!player.isAlive() || player.level() != this.level() || !arena.contains(player.position())) {
                this.bossEvent.removePlayer(player);
            }
        }
        if (this.awake) {
            for (Player player : this.level().getEntitiesOfClass(Player.class, arena, Player::isAlive)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    this.bossEvent.addPlayer(serverPlayer);
                }
            }
        }
    }

    List<Player> fighters() {
        AABB area = this.getBoundingBox().inflate(this.awake ? ARENA_RANGE : WAKE_RANGE);
        return this.level().getEntitiesOfClass(Player.class, area, player -> player.isAlive() && !player.isSpectator() && !player.isCreative());
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Awake", this.awake);
        tag.putBoolean("Crowded", this.crowded);
        tag.putInt("Packs", this.packs);
        tag.putBoolean("Toughened", this.toughened);
        tag.putBoolean("Afterhour", this.afterhour);
        this.dance.save(tag);
        this.entityData.get(ARENA).ifPresent(center -> tag.put("Arena", NbtUtils.writeBlockPos(center)));
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.awake = tag.getBoolean("Awake");
        this.crowded = tag.getBoolean("Crowded");
        this.packs = tag.getInt("Packs");
        this.toughened = tag.getBoolean("Toughened");
        this.afterhour = tag.getBoolean("Afterhour");
        this.entityData.set(AFTERHOUR, this.afterhour);
        this.dance.load(tag);
        NbtUtils.readBlockPos(tag, "Arena").ifPresent(center -> this.entityData.set(ARENA, Optional.of(center)));
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (!this.level().isClientSide && !this.isDeadOrDying()) {
            if (this.dance.isDancing()) {
                this.stage.paintAll((ServerLevel) this.level(), Tile.NEUTRAL, false);
            }
            this.stage.releaseSpotlights();
        }
        super.remove(reason);
    }

    @Override
    public void startSeenByPlayer(@NotNull ServerPlayer player) {
        super.startSeenByPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(@NotNull ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void travel(@NotNull Vec3 movement) {
        super.travel(new Vec3(0.0D, movement.y, 0.0D));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(@NotNull Entity entity) {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, @NotNull DamageSource source) {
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
    public boolean canChangeDimensions(@NotNull Level from, @NotNull Level to) {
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
}
