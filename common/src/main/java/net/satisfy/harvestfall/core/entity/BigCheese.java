package net.satisfy.harvestfall.core.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock.Tile;
import net.satisfy.harvestfall.core.block.SteamGrateBlock;
import net.satisfy.harvestfall.core.block.WaterPipeBlock;
import net.satisfy.harvestfall.core.effect.ShockedEffect;
import net.satisfy.harvestfall.core.block.entity.DiscoBallBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.Random;
import java.util.Set;

public class BigCheese extends AbstractIllager implements PowerableMob {
    public static final ResourceKey<DamageType> CHAMPAGNE_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("champagne"));
    public static final ResourceKey<DamageType> STEAM_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("steam"));
    private static final int[] GREEN_TILES = {20, 15, 10, 5};
    private static final float FIRST_PACK = 0.9F;
    private static final EntityDataAccessor<Boolean> AFTERHOUR = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> MUSIC = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> WAVE = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SPOTTED = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final int SPOT_TICKS = 30;
    private static final double SPOT_DISTANCE = 4.0D;
    private static final int ROOM_FALLBACK = 10;
    private static final int WAVE_WARNING = 30;
    private static final int GRID = 4;
    private static final int PATTERN_WARNING = 40;
    private static final int FIRST_ATTACK = 80;
    private static final int PAUSE_SLOW = 70;
    private static final int PAUSE_FAST = 25;
    private static final int SPEAKER_PAUSE = 60;
    private static final int PATTERN_BLAST = 15;
    private static final int ELECTRO_WARNING = 45;
    private static final int ELECTRO_ACTIVE = 70;
    private static final float THROW_CHANCE = 0.5F;
    private static final float STEAM_BACK_SHARE = 0.075F;
    private static final int STEAM_BACK_JETS = 8;
    private static final float[] SPEAKER_THRESHOLDS = {0.75F, 0.5F, 0.25F};
    private static final double ARENA_EDGE = 8.0D;
    private static final int EDGE_GRACE = 20;
    private static final int EDGE_SPARKS = 24;
    private static final double THROW_SCALE = 0.12D;
    private static final double THROW_MIN = 0.6D;
    private static final double THROW_MAX = 1.6D;
    private static final double THROW_LIFT = 0.55D;
    public static final ResourceKey<DamageType> SHOCK_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("shock"));
    private static final double WAVE_SPEED = 0.45D;
    private static final double WAVE_SPACING = 0.6D;
    private static final double WAVE_LOW = 0.35D;
    private static final double WAVE_HIGH = 1.6D;
    private static final int LANDING_TICKS = 10;
    private static final int SEARCH_RADIUS = 20;
    private static final int SEARCH_DEPTH = 24;
    private static final int LANDING_TIMEOUT = 100;
    private static final int PODIUM_RADIUS = 2;
    private static final double CROWD_MIN_DISTANCE = 2.5D;
    private static final double CROWD_MAX_DISTANCE = 7.5D;
    private static final Guard[][] PACKS = {
            {Guard.RAIDER, Guard.RAIDER},
            {Guard.RAIDER, Guard.RAIDER, Guard.MAGE},
            {Guard.RAIDER, Guard.RAIDER},
            {Guard.RAIDER, Guard.RAIDER, Guard.MAGE}
    };
    private static final int ROUNDS = GREEN_TILES.length;
    private static final int WAVES = 3;
    private static final int BLINK = 5;
    private static final int ALL_RED = 20;
    private static final int BLINK_TIME = 40;
    private static final int COUNTDOWN = 60;
    private static final int FLOOR_REFRESH = 100;
    private static final int SHOW_STEAM_INTERVAL = 300;
    private static final int SHOW_BEATS = 16;
    private static final int FLOOR_SHOWS = 9;
    private static final int FLASH_BEATS = 32;
    private static final int SECTORS = 8;
    private static final int LEAKS_PER_TICK = 2;
    private static final int HISS_CHANCE = 30;
    public static final float BEATS_PER_TICK = 141.5F / 1200.0F;
    private static final long BEAT_CYCLE = 19200L;
    private static final int STEAM_LENGTH = 15;
    private static final int WAVE_PAUSE = 20;
    private static final int FLOOR_RADIUS = 9;
    private static final int FLOOR_DEPTH = 4;
    private static final int SPOTLIGHT_RADIUS = 16;
    private static final int SPOTLIGHT_BELOW = 4;
    private static final int SPOTLIGHT_ABOVE = 12;
    private static final double WAKE_RANGE = 12.0D;
    private static final double ARENA_RANGE = 24.0D;
    private static final double STEAM_HEIGHT = 3.0D;
    private static final double STEAM_LAUNCH = 1.1D;
    private static final double LOOK_RANGE = 32.0D;
    private static final double QUIET_RANGE = 48.0D;
    private static final double SPRAY_RANGE = 20.0D;
    private static final double SPRAY_HEIGHT = 1.6D;
    private static final double SPRAY_KNOCKBACK = 0.6D;
    private static final int SPRAY_LENGTH = 14;
    private static final int SPRAY_REACH = 5;
    private static final int SPRAY_PARTICLES = 10;
    private static final int SPRAY_WINDUP = 12;
    private static final float SPRAY_BLEND = 4.0F;
    private static final double SPRAY_SIDE = 0.35D;
    private static final int CHAMPAGNE_COLOR = 0xFFF2C14E;
    private static final EntityDataAccessor<Boolean> SPRAYING = SynchedEntityData.defineId(BigCheese.class, EntityDataSerializers.BOOLEAN);
    private static final float LOOK_SPEED = 30.0F;
    private static final float TURN_SPEED = 12.0F;

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private final List<BlockPos> floor = new ArrayList<>();
    private final Set<BlockPos> safe = new HashSet<>();
    private final List<BlockPos> spotlights = new ArrayList<>();
    private final List<BlockPos> vents = new ArrayList<>();
    private final List<BlockPos> pipes = new ArrayList<>();
    private final List<BlockPos> discoBalls = new ArrayList<>();
    private boolean awake;
    private int spotting = -1;
    private int spotRelease;
    private boolean crowded;
    private int packs;
    private boolean dancing;
    private boolean finished;
    private boolean afterhour;
    private boolean afterhourReady;
    private double baseY;
    private @Nullable AABB room;
    private int nextAttack;
    private int rotation;
    private boolean speakerPause;
    private boolean speakersUp;
    private int steamTicks;
    private Steam steam = Steam.NONE;
    private final List<Integer> safeCells = new ArrayList<>();
    private Direction patternWall = Direction.NORTH;
    private int electroTicks;
    private Electro electro = Electro.NONE;
    private final Set<Integer> electroCells = new HashSet<>();
    private boolean thrown;
    private int speakerWaves;
    private @Nullable Double waveFront;
    private boolean waveHigh;
    private Direction waveDirection = Direction.NORTH;
    private final Set<UUID> waveHit = new HashSet<>();
    private int phaseTicks;
    private int rounds;
    private int wave;
    private int waveTicks;
    private int sprayCooldown = 60;
    private int sprayTicks;
    private @Nullable Player sprayTarget;
    private float sprayStart = -100.0F;
    private float sprayEnd = -100.0F;
    private int lastBeat = -1;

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
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level();
        if (this.afterhour && this.room != null && this.tickCount % 5 == 0) {
            this.speakersUp = !level.getEntitiesOfClass(Speaker.class, this.room.inflate(4.0D), speaker -> !speaker.isRemoved()).isEmpty();
        }
        if (this.entityData.get(SHIELD) != shielded()) {
            this.entityData.set(SHIELD, shielded());
        }
        if (this.afterhour) {
            tickAfterhour(level);
            faceNearestPlayer();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            return;
        }
        if (!this.crowded) {
            this.crowded = true;
            if (level.getBlockState(this.blockPosition().below()).is(Blocks.REDSTONE_LAMP)) {
                spawnCrowd(level);
            }
        }
        if (!this.awake) {
            tickSpotting(level);
        } else if (this.spotRelease > 0 && --this.spotRelease == 0 && !this.dancing) {
            releaseSpotlights();
        }
        if (this.awake && this.packs == 0 && !this.dancing && this.getHealth() <= this.getMaxHealth() * FIRST_PACK) {
            this.packs = 1;
            callPack(level, 0);
        }
        if (this.dancing) {
            tickDance(level);
        } else {
            tickBeat(level);
        }
        if (this.awake && !this.dancing) {
            tickSpray(level);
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
        if (this.afterhour) {
            super.setHealth(health);
            return;
        }
        if (!this.firstTick && !this.finished && !this.level().isClientSide && this.rounds < ROUNDS && !this.dancing) {
            float threshold = Math.max(1.0F, this.getMaxHealth() * (ROUNDS - 1 - this.rounds) / ROUNDS);
            if (health <= threshold) {
                super.setHealth(threshold);
                startDance();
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

    private void tickSpray(ServerLevel level) {
        if (this.sprayTicks > 0) {
            this.sprayTicks--;
            Player target = this.sprayTarget;
            if (target == null || !target.isAlive()) {
                stopSpray();
                return;
            }
            if (this.sprayTicks > SPRAY_LENGTH) {
                if (this.sprayTicks % 4 == 0) {
                    level.playSound(null, this.blockPosition(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 1.0F, 1.6F);
                }
                return;
            }
            if (this.sprayTicks == SPRAY_LENGTH) {
                level.playSound(null, this.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 1.5F, 1.8F);
            }
            Vec3 forward = Vec3.directionFromRotation(0.0F, this.getYRot());
            Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
            Vec3 from = this.position().add(0.0D, SPRAY_HEIGHT, 0.0D).add(forward.scale(0.9D)).add(right.scale(SPRAY_SIDE));
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
            Vec3 path = to.subtract(from);
            Vec3 aim = path.normalize();
            float reach = Math.min(1.0F, (SPRAY_LENGTH - this.sprayTicks + 1) / (float) SPRAY_REACH);
            ColorParticleOption gold = ColorParticleOption.create(FoundationParticles.DYE_SPLASH.get(), CHAMPAGNE_COLOR);
            for (int i = 0; i < SPRAY_PARTICLES; i++) {
                Vec3 at = from.add(path.scale(this.random.nextDouble() * reach));
                level.sendParticles(gold, at.x, at.y, at.z, 0, aim.x, aim.y * 0.2D, aim.z, 0.25D);
            }
            for (int i = 0; i < 3; i++) {
                level.sendParticles(gold, from.x, from.y, from.z, 0, aim.x + (this.random.nextDouble() - 0.5D) * 0.3D, 0.1D, aim.z + (this.random.nextDouble() - 0.5D) * 0.3D, 0.6D);
            }
            if (this.sprayTicks == SPRAY_LENGTH - SPRAY_REACH && this.hasLineOfSight(target)) {
                DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(CHAMPAGNE_DAMAGE), this);
                if (target.hurt(source, PlatformHelper.getBigCheeseSprayDamage())) {
                    target.knockback(SPRAY_KNOCKBACK, this.getX() - target.getX(), this.getZ() - target.getZ());
                    target.hurtMarked = true;
                }
                ColorParticleOption drip = ColorParticleOption.create(FoundationParticles.COLORED_DRIP.get(), CHAMPAGNE_COLOR);
                level.sendParticles(drip, target.getX(), target.getY() + target.getBbHeight() * 0.8D, target.getZ(), 14, 0.3D, 0.4D, 0.3D, 0.0D);
                level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.0F, 1.4F);
            }
            if (this.sprayTicks == 0) {
                stopSpray();
            }
            return;
        }
        if (--this.sprayCooldown > 0) {
            return;
        }
        Player target = fighters().stream().filter(player -> player.distanceTo(this) <= SPRAY_RANGE && this.hasLineOfSight(player)).min(Comparator.comparingDouble(player -> player.distanceToSqr(this))).orElse(null);
        if (target == null) {
            this.sprayCooldown = 20;
            return;
        }
        this.sprayTarget = target;
        this.sprayTicks = SPRAY_WINDUP + SPRAY_LENGTH;
        this.entityData.set(SPRAYING, true);
        if (!this.afterhour) {
            BlockPos stage = this.blockPosition().above();
            for (BlockPos pos : this.spotlights) {
                aim(pos, stage);
            }
            cue(SpotlightBlockEntity.Cue.STAR);
        }
    }

    private void stopSpray() {
        if (!this.afterhour && (this.sprayTicks > 0 || this.sprayTarget != null)) {
            releaseSpotlights();
        }
        this.sprayTicks = 0;
        this.sprayTarget = null;
        this.entityData.set(SPRAYING, false);
        this.sprayCooldown = PlatformHelper.getBigCheeseSprayInterval() / 2 + this.random.nextInt(PlatformHelper.getBigCheeseSprayInterval());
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
        float k = Mth.clamp((ageInTicks - this.sprayStart - SPRAY_WINDUP) / SPRAY_BLEND, 0.0F, 1.0F);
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
    }

    private boolean shielded() {
        if (this.finished) {
            return false;
        }
        return this.dancing || this.afterhour && (!this.afterhourReady || this.speakersUp);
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
            collectSpotlights();
            Player spotted = fighters().getFirst();
            for (BlockPos pos : this.spotlights) {
                aim(pos, spotted.blockPosition().below());
            }
            cue(SpotlightBlockEntity.Cue.ALERT);
            mood(DiscoBallBlockEntity.Mood.ALERT);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAID_HORN, SoundSource.HOSTILE, 0.8F, 1.0F);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 2.0F, 0.7F);
            return;
        }
        if (--this.spotting > 0) {
            return;
        }
        this.spotting = -1;
        this.entityData.set(SPOTTED, false);
        Vec3 front = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(SPOT_DISTANCE));
        for (Player player : fighters()) {
            if (player instanceof ServerPlayer serverPlayer) {
                float yaw = (float) (Mth.atan2(this.getZ() - front.z, this.getX() - front.x) * Mth.RAD_TO_DEG) - 90.0F;
                serverPlayer.teleportTo(level, front.x, front.y, front.z, yaw, 0.0F);
                level.sendParticles(ParticleTypes.POOF, front.x, front.y + 1.0D, front.z, 12, 0.3D, 0.6D, 0.3D, 0.02D);
            }
        }
        level.playSound(null, front.x, front.y, front.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
        for (BlockPos pos : this.spotlights) {
            aim(pos, BlockPos.containing(front).below());
        }
        this.spotRelease = SPOT_TICKS;
        this.awake = true;
    }

    public boolean isAfterhour() {
        return this.entityData.get(AFTERHOUR);
    }

    public boolean isMusicOn() {
        return this.entityData.get(MUSIC);
    }

    private void startAfterhour() {
        this.afterhour = true;
        this.afterhourReady = false;
        this.dancing = false;
        this.phaseTicks = 0;
        this.entityData.set(AFTERHOUR, true);
        this.entityData.set(MUSIC, true);
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(PlatformHelper.getBigCheeseAfterhourHealth());
        }
        super.setHealth(this.getMaxHealth());
        releaseSpotlights();
    }

    private void tickAfterhour(ServerLevel level) {
        this.phaseTicks++;
        if (!this.afterhourReady) {
            if (this.onGround() && this.phaseTicks > LANDING_TICKS || this.phaseTicks > LANDING_TIMEOUT) {
                setupAfterhour(level);
            }
            return;
        }
        if (this.tickCount % FLOOR_REFRESH == 0) {
            collectSpotlights();
        }
        tickRotation(level);
        tickSteam(level);
        tickElectro(level);
        tickSpeakers(level);
        leak(level);
        paintAfterhour(level);
    }

    private void setupAfterhour(ServerLevel level) {
        this.afterhourReady = true;
        BlockPos center = this.blockPosition();
        BlockPos booth = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-SEARCH_RADIUS, -SEARCH_DEPTH, -SEARCH_RADIUS), center.offset(SEARCH_RADIUS, 4, SEARCH_RADIUS))) {
            if (level.getBlockState(pos).is(Blocks.JUKEBOX) && pos.distSqr(center) < best) {
                best = pos.distSqr(center);
                booth = pos.immutable();
            }
        }
        if (booth != null) {
            Vec3 stand = Vec3.atBottomCenterOf(booth).add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(-1.0D));
            this.teleportTo(stand.x, booth.getY(), stand.z);
        }
        this.floor.clear();
        collectFloor();
        collectSpotlights();
        this.baseY = this.floor.isEmpty() ? this.getY() : this.floor.get(0).getY() + 1.0D;
        int minX = this.blockPosition().getX() - ROOM_FALLBACK;
        int maxX = this.blockPosition().getX() + ROOM_FALLBACK;
        int minZ = this.blockPosition().getZ() - ROOM_FALLBACK;
        int maxZ = this.blockPosition().getZ() + ROOM_FALLBACK;
        if (!this.floor.isEmpty()) {
            minX = Integer.MAX_VALUE;
            maxX = Integer.MIN_VALUE;
            minZ = Integer.MAX_VALUE;
            maxZ = Integer.MIN_VALUE;
            for (BlockPos pos : this.floor) {
                minX = Math.min(minX, pos.getX());
                maxX = Math.max(maxX, pos.getX());
                minZ = Math.min(minZ, pos.getZ());
                maxZ = Math.max(maxZ, pos.getZ());
            }
        }
        this.room = new AABB(minX, this.baseY, minZ, maxX + 1, this.baseY + 3.0D, maxZ + 1);
        paintAll(level, Tile.NEUTRAL, false);
        releaseSpotlights();
        this.nextAttack = FIRST_ATTACK;
        this.rotation = 0;
        this.speakerWaves = 0;
        level.playSound(null, this.blockPosition(), SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 2.0F, 0.8F);
    }

    private float rest() {
        return this.getHealth() / this.getMaxHealth();
    }

    private int cellOf(double x, double z) {
        int column = Mth.clamp((int) ((x - this.room.minX) / (this.room.getXsize() / GRID)), 0, GRID - 1);
        int row = Mth.clamp((int) ((z - this.room.minZ) / (this.room.getZsize() / GRID)), 0, GRID - 1);
        return row * GRID + column;
    }

    private Vec3 cellCenter(int cell) {
        double width = this.room.getXsize() / GRID;
        double depth = this.room.getZsize() / GRID;
        return new Vec3(this.room.minX + (cell % GRID + 0.5D) * width, this.baseY, this.room.minZ + (cell / GRID + 0.5D) * depth);
    }

    private void tickSteam(ServerLevel level) {
        if (this.room == null) {
            return;
        }
        if (this.steam == Steam.WAVE) {
            tickWave(level);
            return;
        }
        if (this.steam == Steam.PATTERN) {
            tickPattern(level);
            return;
        }
    }

    private void tickRotation(ServerLevel level) {
        if (this.room == null || this.steam != Steam.NONE || this.electro != Electro.NONE || --this.nextAttack > 0) {
            return;
        }
        boolean speakers = !level.getEntitiesOfClass(Speaker.class, this.room.inflate(4.0D)).isEmpty();
        Attack attack = speakers ? Attack.PATTERN : Attack.values()[this.rotation % Attack.values().length];
        if (!speakers) {
            this.rotation++;
        }
        this.speakerPause = speakers;
        switch (attack) {
            case PATTERN -> startPattern(level);
            case ELECTRO -> startElectro(level);
            case WAVE -> startWave(level);
        }
    }

    private void restAfterAttack() {
        this.nextAttack = (int) Mth.lerp(rest(), PAUSE_FAST, PAUSE_SLOW) + (this.speakerPause ? SPEAKER_PAUSE : 0);
    }

    private void startWave(ServerLevel level) {
        this.steamTicks = 0;
        this.steam = Steam.WAVE;
        this.waveHigh = this.random.nextBoolean();
        this.waveDirection = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
        this.waveFront = null;
        this.entityData.set(WAVE, this.waveHigh ? 2 : 1);
        vents(level, false);
        level.playSound(null, this.blockPosition(), this.waveHigh ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 2.0F, this.waveHigh ? 1.6F : 0.5F);
    }

    private void startPattern(ServerLevel level) {
        this.steamTicks = 0;
        this.steam = Steam.PATTERN;
        this.safeCells.clear();
        List<Integer> open = new ArrayList<>();
        for (int cell = 0; cell < GRID * GRID; cell++) {
            if (!this.electroCells.contains(cell)) {
                open.add(cell);
            }
        }
        Collections.shuffle(open, new Random(this.random.nextLong()));
        int free = rest() > 0.5F ? 2 : 1;
        this.safeCells.addAll(open.subList(0, Math.min(free, open.size())));
        this.patternWall = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
        this.entityData.set(WAVE, 3);
        for (int i = 0; i < this.spotlights.size() && !this.safeCells.isEmpty(); i++) {
            Vec3 spot = cellCenter(this.safeCells.get(i % this.safeCells.size()));
            aim(this.spotlights.get(i), BlockPos.containing(spot.x, this.baseY - 1.0D, spot.z));
        }
        vents(level, false);
        level.playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 2.0F, 1.2F);
    }

    private void endSteam() {
        this.steam = Steam.NONE;
        this.entityData.set(WAVE, 0);
        this.safeCells.clear();
        releaseSpotlights();
        restAfterAttack();
    }

    private void tickWave(ServerLevel level) {
        this.steamTicks++;
        if (this.waveFront == null) {
            if (this.steamTicks >= WAVE_WARNING) {
                this.waveFront = start(this.waveDirection);
                this.waveHit.clear();
                level.playSound(null, this.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.6F);
            }
            return;
        }
        this.waveFront += WAVE_SPEED;
        boolean xAxis = this.waveDirection.getAxis() == Direction.Axis.X;
        int sign = this.waveDirection.getAxisDirection().getStep();
        double coordinate = sign > 0 ? this.waveFront : -this.waveFront;
        double height = this.baseY + (this.waveHigh ? WAVE_HIGH : WAVE_LOW);
        double from = xAxis ? this.room.minZ : this.room.minX;
        double to = xAxis ? this.room.maxZ : this.room.maxX;
        for (double side = from; side <= to; side += WAVE_SPACING) {
            double x = xAxis ? coordinate : side;
            double z = xAxis ? side : coordinate;
            level.sendParticles(ParticleTypes.CLOUD, x, height, z, 1, 0.1D, 0.12D, 0.1D, 0.01D);
        }
        DamageSource source = damage(level, STEAM_DAMAGE);
        for (Player player : fighters()) {
            if (this.waveHit.contains(player.getUUID())) {
                continue;
            }
            double position = xAxis ? player.getX() : player.getZ();
            if (Math.abs(position - coordinate) > WAVE_SPEED) {
                continue;
            }
            boolean dodged = this.waveHigh ? player.isCrouching() : !player.onGround() && player.getY() > this.baseY + 0.3D;
            this.waveHit.add(player.getUUID());
            if (!dodged && player.hurt(source, PlatformHelper.getBigCheeseSteamDamage())) {
                player.knockback(0.8D, -this.waveDirection.getStepX(), -this.waveDirection.getStepZ());
                player.hurtMarked = true;
            }
        }
        double end = sign > 0 ? (xAxis ? this.room.maxX : this.room.maxZ) : -(xAxis ? this.room.minX : this.room.minZ);
        if (this.waveFront > end) {
            this.waveFront = null;
            endSteam();
        }
    }

    private void tickPattern(ServerLevel level) {
        this.steamTicks++;
        shrinkArena(level);
        if (this.steamTicks < PATTERN_WARNING) {
            if (this.steamTicks % 10 == 0) {
                vents(level, false);
            }
            return;
        }
        if (this.steamTicks == PATTERN_WARNING) {
            vents(level, true);
            DamageSource source = damage(level, STEAM_DAMAGE);
            boolean played = false;
            for (Player player : fighters()) {
                boolean safe = this.safeCells.contains(cellOf(player.getX(), player.getZ())) && level.getBlockState(player.blockPosition().below()).is(ObjectRegistry.HOEDOWN_FLOOR.get());
                if (safe) {
                    played = true;
                } else if (player.hurt(source, PlatformHelper.getBigCheeseSteamDamage())) {
                    player.knockback(0.6D, -this.patternWall.getStepX(), -this.patternWall.getStepZ());
                    player.hurtMarked = true;
                }
            }
            if (played) {
                steamBack(level, source);
            }
        }
        if (this.steamTicks <= PATTERN_WARNING + PATTERN_BLAST) {
            for (int cell = 0; cell < GRID * GRID; cell++) {
                if (this.safeCells.contains(cell)) {
                    continue;
                }
                Vec3 middle = cellCenter(cell);
                double width = this.room.getXsize() / GRID;
                double depth = this.room.getZsize() / GRID;
                for (int i = 0; i < 4; i++) {
                    double x = middle.x + (this.random.nextDouble() - 0.5D) * width;
                    double z = middle.z + (this.random.nextDouble() - 0.5D) * depth;
                    double y = this.baseY - 0.25D + this.random.nextDouble() * 1.5D;
                    level.sendParticles(FoundationParticles.SOUP_STEAM.get(), x, y, z, 0, this.patternWall.getStepX(), 0.0D, this.patternWall.getStepZ(), 1.5D);
                }
            }
            return;
        }
        endSteam();
    }

    private void steamBack(ServerLevel level, DamageSource source) {
        if (shielded()) {
            level.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.5F, 0.8F);
            return;
        }
        Vec3 target = this.position().add(0.0D, 1.4D, 0.0D);
        for (int i = 0; i < STEAM_BACK_JETS; i++) {
            double angle = Mth.TWO_PI * i / STEAM_BACK_JETS;
            Vec3 from = target.add(Math.cos(angle) * 4.0D, -0.6D, Math.sin(angle) * 4.0D);
            Vec3 aim = target.subtract(from).normalize();
            for (int k = 0; k < 4; k++) {
                Vec3 at = from.add(aim.scale(k * 0.9D));
                level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0, aim.x, aim.y, aim.z, 0.35D);
            }
        }
        level.sendParticles(ParticleTypes.CLOUD, target.x, target.y, target.z, 30, 0.4D, 0.6D, 0.4D, 0.05D);
        level.playSound(null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.6F);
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

    private void shrinkArena(ServerLevel level) {
        AABB edge = this.room.inflate(ARENA_EDGE, 0.0D, ARENA_EDGE);
        for (int i = 0; i < EDGE_SPARKS; i++) {
            double x = edge.minX + this.random.nextDouble() * edge.getXsize();
            double z = edge.minZ + this.random.nextDouble() * edge.getZsize();
            BlockPos ground = BlockPos.containing(x, this.baseY - 1.0D, z);
            if (level.getBlockState(ground).is(ObjectRegistry.HOEDOWN_FLOOR.get()) || level.getBlockState(ground).isAir() || !level.getBlockState(ground.above()).isAir()) {
                continue;
            }
            ShockedEffect.spark(level, x, this.baseY + 0.15D, z, 1, 0.05D, 0.15D);
        }
        if (this.steamTicks < EDGE_GRACE) {
            return;
        }
        DamageSource source = damage(level, SHOCK_DAMAGE);
        for (Player player : fighters()) {
            if (!player.onGround() || player.hasEffect(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED)) || !edge.contains(player.getX(), this.baseY + 0.5D, player.getZ())) {
                continue;
            }
            if (!level.getBlockState(player.blockPosition().below()).is(ObjectRegistry.HOEDOWN_FLOOR.get())) {
                player.hurt(source, PlatformHelper.getBigCheeseShockDamage());
                player.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED), PlatformHelper.getBigCheeseShockDuration()), this);
                level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.4F, 2.0F);
            }
        }
    }

    private void tickElectro(ServerLevel level) {
        if (this.room == null) {
            return;
        }
        if (this.electro == Electro.NONE) {
            return;
        }
        this.electroTicks++;
        boolean active = this.electro == Electro.ACTIVE;
        double width = this.room.getXsize() / GRID;
        double depth = this.room.getZsize() / GRID;
        for (int cell : this.electroCells) {
            Vec3 middle = cellCenter(cell);
            int sparks = active ? 4 : (this.random.nextInt(3) == 0 ? 1 : 0);
            for (int i = 0; i < sparks; i++) {
                ShockedEffect.spark(level, middle.x + (this.random.nextDouble() - 0.5D) * width, this.baseY + 0.15D, middle.z + (this.random.nextDouble() - 0.5D) * depth, 1, 0.05D, 0.15D);
            }
        }
        if (!active) {
            if (!this.thrown && this.electroTicks == ELECTRO_WARNING / 2 && this.random.nextFloat() < THROW_CHANCE) {
                throwIntoSparks(level);
            }
            if (this.electroTicks >= ELECTRO_WARNING) {
                this.electro = Electro.ACTIVE;
                this.electroTicks = 0;
                level.playSound(null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.0F, 1.6F);
            }
            return;
        }
        if (this.electroTicks % 10 == 0) {
            level.playSound(null, this.blockPosition(), SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.HOSTILE, 0.6F, 2.0F);
        }
        DamageSource source = damage(level, SHOCK_DAMAGE);
        for (Player player : fighters()) {
            if (!player.onGround() || player.hasEffect(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED))) {
                continue;
            }
            if (this.electroCells.contains(cellOf(player.getX(), player.getZ())) && Math.abs(player.getY() - this.baseY) < 1.0D) {
                player.hurt(source, PlatformHelper.getBigCheeseShockDamage());
                player.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED), PlatformHelper.getBigCheeseShockDuration()), this);
                level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.4F, 2.0F);
            }
        }
        if (this.electroTicks >= ELECTRO_ACTIVE) {
            this.electro = Electro.NONE;
            this.electroCells.clear();
            restAfterAttack();
        }
    }

    private void tickSpeakers(ServerLevel level) {
        if (this.speakerWaves >= SPEAKER_THRESHOLDS.length || rest() > SPEAKER_THRESHOLDS[this.speakerWaves] || this.room == null) {
            return;
        }
        boolean flip = this.speakerWaves % 2 == 1;
        this.speakerWaves++;
        placeSpeaker(level, flip ? this.room.maxX - 1.5D : this.room.minX + 1.5D, this.room.minZ + 1.5D);
        placeSpeaker(level, flip ? this.room.minX + 1.5D : this.room.maxX - 1.5D, this.room.maxZ - 1.5D);
        level.playSound(null, this.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.0F, 1.4F);
    }

    private void placeSpeaker(ServerLevel level, double x, double z) {
        BlockPos spot = BlockPos.containing(x, this.baseY, z);
        Speaker speaker = EntityTypeRegistry.SPEAKER.get().create(level);
        if (speaker == null) {
            return;
        }
        speaker.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, this.random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(speaker);
        level.sendParticles(ParticleTypes.POOF, speaker.getX(), speaker.getY() + 1.0D, speaker.getZ(), 16, 0.4D, 0.8D, 0.4D, 0.02D);
        level.playSound(null, spot, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    @Override
    public void die(@NotNull DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            celebrate(level);
            for (Speaker speaker : level.getEntitiesOfClass(Speaker.class, this.getBoundingBox().inflate(ARENA_RANGE + 8.0D))) {
                speaker.discard();
            }
        }
    }

    private void startElectro(ServerLevel level) {
        this.electro = Electro.WARN;
        this.electroTicks = 0;
        this.electroCells.clear();
        this.electroCells.addAll(electroPattern());
        this.thrown = false;
        level.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5F, 1.8F);
    }

    private void celebrate(ServerLevel level) {
        if (this.floor.isEmpty()) {
            collectFloor();
        }
        collectSpotlights();
        this.safe.clear();
        this.electroCells.clear();
        this.steam = Steam.NONE;
        this.electro = Electro.NONE;
        Vec3 middle;
        if (this.room != null) {
            middle = this.room.getCenter();
        } else if (!this.floor.isEmpty()) {
            double x = 0.0D;
            double z = 0.0D;
            for (BlockPos pos : this.floor) {
                x += pos.getX() + 0.5D;
                z += pos.getZ() + 0.5D;
            }
            middle = new Vec3(x / this.floor.size(), this.floor.get(0).getY(), z / this.floor.size());
        } else {
            middle = this.position();
        }
        BlockPos center = BlockPos.containing(middle.x, this.floor.isEmpty() ? this.getY() - 1.0D : this.floor.get(0).getY(), middle.z);
        for (BlockPos pos : this.spotlights) {
            if (level.getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
                spotlight.setCue(SpotlightBlockEntity.Cue.NONE);
                spotlight.setTarget(center);
            }
        }
        paintAll(level, Tile.GREEN, true);
        mood(DiscoBallBlockEntity.Mood.WIN);
        this.entityData.set(WAVE, 0);
    }

    private Set<Integer> electroPattern() {
        Set<Integer> cells = new HashSet<>();
        int last = GRID - 1;
        int half = GRID / 2;
        switch (this.random.nextInt(rest() > 0.5F ? 4 : 6)) {
            case 0 -> quadrant(cells, this.random.nextInt(2) * half, this.random.nextInt(2) * half);
            case 1 -> {
                boolean flip = this.random.nextBoolean();
                quadrant(cells, 0, flip ? 0 : half);
                quadrant(cells, half, flip ? half : 0);
            }
            case 2 -> {
                int line = this.random.nextInt(GRID);
                boolean rows = this.random.nextBoolean();
                for (int i = 0; i < GRID; i++) {
                    cells.add(rows ? line * GRID + i : i * GRID + line);
                }
            }
            case 3 -> {
                for (int i = 0; i < GRID * GRID; i++) {
                    int column = i % GRID;
                    int row = i / GRID;
                    if (column == 0 || row == 0 || column == last || row == last) {
                        cells.add(i);
                    }
                }
            }
            case 4 -> {
                boolean rows = this.random.nextBoolean();
                for (int i = 0; i < GRID * GRID; i++) {
                    int line = rows ? i / GRID : i % GRID;
                    if (line % 2 == 0) {
                        cells.add(i);
                    }
                }
            }
            default -> {
                boolean axis = this.random.nextBoolean();
                boolean side = this.random.nextBoolean();
                for (int i = 0; i < GRID * GRID; i++) {
                    int line = axis ? i / GRID : i % GRID;
                    if (side ? line < half : line >= half) {
                        cells.add(i);
                    }
                }
            }
        }
        return cells;
    }

    private static void quadrant(Set<Integer> cells, int column, int row) {
        int half = GRID / 2;
        for (int r = row; r < row + half; r++) {
            for (int c = column; c < column + half; c++) {
                cells.add(r * GRID + c);
            }
        }
    }

    private void throwIntoSparks(ServerLevel level) {
        List<Player> candidates = fighters().stream().filter(player -> player.onGround() && !this.electroCells.contains(cellOf(player.getX(), player.getZ()))).toList();
        if (candidates.isEmpty() || this.electroCells.isEmpty()) {
            return;
        }
        this.thrown = true;
        Player player = candidates.get(this.random.nextInt(candidates.size()));
        Vec3 target = Vec3.ZERO;
        for (int cell : this.electroCells) {
            target = target.add(cellCenter(cell));
        }
        target = target.scale(1.0D / this.electroCells.size());
        Vec3 push = target.subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
        double strength = Mth.clamp(push.length() * THROW_SCALE, THROW_MIN, THROW_MAX);
        push = push.normalize().scale(strength);
        player.setDeltaMovement(push.x, THROW_LIFT, push.z);
        player.hurtMarked = true;
        level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.5D, player.getZ(), 12, 0.3D, 0.3D, 0.3D, 0.05D);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.5F, 0.7F);
        level.playSound(null, this.blockPosition(), SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 1.5F, 1.2F);
    }

    private void paintAfterhour(ServerLevel level) {
        boolean blink = this.electro == Electro.WARN && (this.electroTicks / 5) % 2 == 0;
        for (BlockPos pos : this.floor) {
            int cell = cellOf(pos.getX() + 0.5D, pos.getZ() + 0.5D);
            if (this.electroCells.contains(cell) && (this.electro == Electro.ACTIVE || blink)) {
                setTile(level, pos, Tile.BLUE, true);
            } else if (this.steam == Steam.PATTERN) {
                setTile(level, pos, this.safeCells.contains(cell) ? Tile.GREEN : Tile.RED, true);
            } else {
                setTile(level, pos, Tile.NEUTRAL, false);
            }
        }
    }

    private DamageSource damage(ServerLevel level, ResourceKey<DamageType> type) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), this);
    }

    private double start(Direction direction) {
        return switch (direction) {
            case EAST -> this.room.minX;
            case WEST -> -this.room.maxX;
            case SOUTH -> this.room.minZ;
            default -> -this.room.maxZ;
        };
    }

    public int getWave() {
        return this.entityData.get(WAVE);
    }

    private enum Attack {
        PATTERN, ELECTRO, WAVE
    }

    private enum Steam {
        NONE, WAVE, PATTERN
    }

    private enum Electro {
        NONE, WARN, ACTIVE
    }

    public static boolean keepsQuiet(LevelAccessor level, double x, double y, double z, MobSpawnType type) {
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
            return false;
        }
        AABB area = new AABB(x, y, z, x, y, z).inflate(QUIET_RANGE);
        return !level.getEntitiesOfClass(BigCheese.class, area, BigCheese::isAlive).isEmpty();
    }

    public static float beats(long gameTime, float partialTick) {
        return (gameTime % BEAT_CYCLE + partialTick) * BEATS_PER_TICK;
    }

    private void faceNearestPlayer() {
        Player player = this.sprayTarget != null ? this.sprayTarget : this.level().getNearestPlayer(this, LOOK_RANGE);
        if (player == null) {
            return;
        }
        this.getLookControl().setLookAt(player, LOOK_SPEED, LOOK_SPEED);
        float wanted = (float) (Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), wanted, TURN_SPEED));
        this.yBodyRot = this.getYRot();
    }

    private void startDance() {
        this.awake = true;
        this.dancing = true;
        this.wave = 0;
        this.waveTicks = 0;
        collectFloor();
        collectSpotlights();
        this.playSound(SoundEvents.PILLAGER_CELEBRATE, 2.0F, 0.8F);
    }

    private void tickDance(ServerLevel level) {
        if (this.floor.isEmpty()) {
            collectFloor();
            collectSpotlights();
            if (this.floor.isEmpty()) {
                endDance(level);
                return;
            }
        }
        int choose = ALL_RED + BLINK_TIME;
        int steam = choose + PlatformHelper.getBigCheeseWarningTime();
        this.waveTicks++;
        if (this.waveTicks == 1) {
            this.safe.clear();
            paintAll(level, Tile.RED, true);
            cue(SpotlightBlockEntity.Cue.ALERT);
            level.playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 2.0F, 0.5F);
        } else if (this.waveTicks < choose) {
            if (this.waveTicks == ALL_RED) {
                cue(SpotlightBlockEntity.Cue.STROBE);
            }
            if (this.waveTicks >= ALL_RED && (this.waveTicks - ALL_RED) % BLINK == 0) {
                boolean on = ((this.waveTicks - ALL_RED) / BLINK) % 2 == 1;
                paintAll(level, on ? Tile.RED : Tile.NEUTRAL, false);
                vents(level, false);
                level.playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 1.5F, 1.0F);
            }
        } else if (this.waveTicks == choose) {
            paintAll(level, Tile.RED, true);
            cue(SpotlightBlockEntity.Cue.NONE);
            layOut();
            level.playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 2.0F, 1.2F);
        } else if (this.waveTicks < steam) {
            if (steam - this.waveTicks <= COUNTDOWN && (steam - this.waveTicks) % 20 == 0) {
                level.playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 2.0F, 1.5F);
            }
        } else if (this.waveTicks == steam) {
            blast(level);
            vents(level, true);
            cue(SpotlightBlockEntity.Cue.BLAST);
        } else if (this.waveTicks == steam + STEAM_LENGTH) {
            paintAll(level, Tile.NEUTRAL, false);
            releaseSpotlights();
            cue(SpotlightBlockEntity.Cue.NONE);
        } else if (this.waveTicks >= steam + STEAM_LENGTH + WAVE_PAUSE) {
            this.wave++;
            this.waveTicks = 0;
            if (this.wave >= WAVES) {
                endDance(level);
            }
        }
    }

    private void tickBeat(ServerLevel level) {
        if (this.tickCount % FLOOR_REFRESH == 0 || this.floor.isEmpty() && this.tickCount % 20 == 0) {
            collectFloor();
            collectSpotlights();
        }
        if (level.getGameTime() % SHOW_STEAM_INTERVAL == 0) {
            vents(level, true);
        }
        leak(level);
        if (this.floor.isEmpty() || level.getNearestPlayer(this, LOOK_RANGE) == null) {
            return;
        }
        int beat = Mth.floor(beats(level.getGameTime(), 0.0F));
        if (beat == this.lastBeat) {
            return;
        }
        this.lastBeat = beat;
        BlockPos center = this.blockPosition();
        int show = Math.floorMod(beat / SHOW_BEATS, FLOOR_SHOWS);
        boolean flash = beat % FLASH_BEATS == 0;
        for (BlockPos pos : this.floor) {
            int dx = pos.getX() - center.getX();
            int dz = pos.getZ() - center.getZ();
            setTile(level, pos, Tile.NEUTRAL, flash || floorShow(show, dx, dz, beat, pos));
        }
    }

    private static boolean floorShow(int show, int dx, int dz, int beat, BlockPos pos) {
        double distance = Math.sqrt(dx * dx + dz * dz);
        int ring = Mth.floor(distance);
        int sector = Math.floorMod(Mth.floor((Mth.atan2(dz, dx) + Math.PI) / (Math.PI * 2.0D) * SECTORS), SECTORS);
        return switch (show) {
            case 1 -> Math.floorMod(ring - beat, 4) == 0;
            case 2 -> {
                int sweep = Math.floorMod(beat, SECTORS);
                yield sector == sweep || sector == Math.floorMod(sweep - 1, SECTORS);
            }
            case 3 -> Math.floorMod(dx + beat, 3) == 0;
            case 4 -> Math.floorMod(dx + dz + beat, 4) < 2;
            case 5 -> Math.floorMod(Mth.murmurHash3Mixer((int) pos.asLong() * 31 + beat), 4) == 0;
            case 6 -> Math.floorMod(ring + beat, 4) == 0;
            case 7 -> Math.floorMod(sector + ring - beat, SECTORS) < 2;
            case 8 -> (beat & 1) == 0 ? dx == 0 || dz == 0 : Math.abs(dx) == Math.abs(dz);
            default -> ((dx + dz + beat) & 1) == 0;
        };
    }

    private void layOut() {
        List<BlockPos> shuffled = new ArrayList<>(this.floor);
        Collections.shuffle(shuffled, new Random(this.random.nextLong()));
        int green = Math.min(shuffled.size(), GREEN_TILES[Math.min(this.rounds, ROUNDS - 1)] + Math.max(0, fighters().size() - 1));
        this.safe.clear();
        this.safe.addAll(shuffled.subList(0, green));
        for (BlockPos pos : this.safe) {
            setTile((ServerLevel) this.level(), pos, Tile.GREEN, true);
        }
        List<BlockPos> marks = new ArrayList<>(this.safe);
        Collections.shuffle(marks, new Random(this.random.nextLong()));
        for (int i = 0; i < this.spotlights.size(); i++) {
            aim(this.spotlights.get(i), marks.isEmpty() ? null : marks.get(i % marks.size()));
        }
    }

    private void aim(BlockPos pos, @Nullable BlockPos target) {
        if (this.level().getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
            spotlight.setTarget(target);
        }
    }

    private void releaseSpotlights() {
        for (BlockPos pos : this.spotlights) {
            aim(pos, null);
            if (this.level().getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
                spotlight.setCue(SpotlightBlockEntity.Cue.NONE);
            }
        }
        mood(DiscoBallBlockEntity.Mood.PARTY);
    }

    private void cue(SpotlightBlockEntity.Cue cue) {
        for (BlockPos pos : this.spotlights) {
            if (this.level().getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
                spotlight.setCue(cue);
            }
        }
        mood(switch (cue) {
            case ALERT, STROBE -> DiscoBallBlockEntity.Mood.ALERT;
            case STAR -> DiscoBallBlockEntity.Mood.STAR;
            default -> DiscoBallBlockEntity.Mood.PARTY;
        });
    }

    private void mood(DiscoBallBlockEntity.Mood mood) {
        for (BlockPos pos : this.discoBalls) {
            if (this.level().getBlockEntity(pos) instanceof DiscoBallBlockEntity disco) {
                disco.setMood(mood);
            }
        }
    }

    private void collectSpotlights() {
        this.spotlights.clear();
        this.vents.clear();
        this.pipes.clear();
        this.discoBalls.clear();
        BlockPos center = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-SPOTLIGHT_RADIUS, -SPOTLIGHT_BELOW, -SPOTLIGHT_RADIUS), center.offset(SPOTLIGHT_RADIUS, SPOTLIGHT_ABOVE, SPOTLIGHT_RADIUS))) {
            BlockState state = this.level().getBlockState(pos);
            if (state.is(ObjectRegistry.SPOTLIGHT.get())) {
                this.spotlights.add(pos.immutable());
            } else if (state.is(ObjectRegistry.STEAM_GRATE.get()) || state.is(ObjectRegistry.PIPE.get()) && openEnd(pos, state) != null) {
                this.vents.add(pos.immutable());
            }
            if (state.is(ObjectRegistry.PIPE.get())) {
                this.pipes.add(pos.immutable());
            }
            if (state.is(ObjectRegistry.DISCO_BALL.get())) {
                this.discoBalls.add(pos.immutable());
            }
        }
    }

    private @Nullable Direction openEnd(BlockPos pos, BlockState state) {
        Direction connection = null;
        for (Direction direction : Direction.values()) {
            if (WaterPipeBlock.connected(state, direction)) {
                if (connection != null) {
                    return null;
                }
                connection = direction;
            }
        }
        if (connection == null) {
            return null;
        }
        Direction open = connection.getOpposite();
        return this.level().getBlockState(pos.relative(open)).isAir() ? open : null;
    }

    private void leak(ServerLevel level) {
        if (this.pipes.isEmpty() || level.getNearestPlayer(this, LOOK_RANGE) == null) {
            return;
        }
        for (int i = 0; i < LEAKS_PER_TICK; i++) {
            BlockPos pipe = this.pipes.get(this.random.nextInt(this.pipes.size()));
            Direction side = Direction.getRandom(this.random);
            if (!level.getBlockState(pipe.relative(side)).isAir()) {
                continue;
            }
            Vec3 at = Vec3.atCenterOf(pipe).add(side.getStepX() * 0.3D, side.getStepY() * 0.3D, side.getStepZ() * 0.3D);
            level.sendParticles(FoundationParticles.SOUP_STEAM.get(), at.x, at.y - 0.25D, at.z, 0, side.getStepX() + (this.random.nextDouble() - 0.5D) * 0.4D, 0.0D, side.getStepZ() + (this.random.nextDouble() - 0.5D) * 0.4D, 0.4D);
        }
        if (this.random.nextInt(HISS_CHANCE) == 0) {
            BlockPos pipe = this.pipes.get(this.random.nextInt(this.pipes.size()));
            level.playSound(null, pipe, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.15F, 1.6F + this.random.nextFloat() * 0.3F);
        }
    }

    private void vents(ServerLevel level, boolean blast) {
        for (BlockPos pos : this.vents) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ObjectRegistry.STEAM_GRATE.get())) {
                if (blast) {
                    SteamGrateBlock.blast(level, pos, state);
                } else {
                    SteamGrateBlock.hiss(level, pos, state);
                }
                continue;
            }
            Direction open = state.is(ObjectRegistry.PIPE.get()) ? openEnd(pos, state) : null;
            if (open == null) {
                continue;
            }
            Vec3 nozzle = Vec3.atCenterOf(pos).add(open.getStepX() * 0.55D, open.getStepY() * 0.55D, open.getStepZ() * 0.55D);
            if (blast) {
                puff(level, nozzle, open, ParticleTypes.CLOUD, 24, 0.35D);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.2F, 0.6F + this.random.nextFloat() * 0.2F);
            } else {
                puff(level, nozzle, open, ParticleTypes.WHITE_SMOKE, 6, 0.08D);
            }
        }
    }

    private void puff(ServerLevel level, Vec3 nozzle, Direction direction, ParticleOptions particle, int count, double speed) {
        for (int i = 0; i < count; i++) {
            double vx = direction.getStepX() + (this.random.nextDouble() - 0.5D) * 0.25D;
            double vy = direction.getStepY() + (this.random.nextDouble() - 0.5D) * 0.25D;
            double vz = direction.getStepZ() + (this.random.nextDouble() - 0.5D) * 0.25D;
            level.sendParticles(particle, nozzle.x, nozzle.y, nozzle.z, 0, vx, vy, vz, speed * (0.6D + this.random.nextDouble() * 0.6D));
        }
    }

    private void blast(ServerLevel level) {
        DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(STEAM_DAMAGE), this);
        for (BlockPos pos : this.floor) {
            if (this.safe.contains(pos)) {
                continue;
            }
            level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 4, 0.25D, 0.6D, 0.25D, 0.05D);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.7F);
        for (Player player : fighters()) {
            BlockPos tile = tileBelow(player);
            if (tile == null || this.safe.contains(tile)) {
                continue;
            }
            if (player.hurt(source, PlatformHelper.getBigCheeseSteamDamage())) {
                player.setDeltaMovement(player.getDeltaMovement().x, STEAM_LAUNCH, player.getDeltaMovement().z);
                player.hurtMarked = true;
            }
        }
    }

    private @Nullable BlockPos tileBelow(Player player) {
        BlockPos feet = player.blockPosition();
        for (int depth = 0; depth <= STEAM_HEIGHT; depth++) {
            BlockPos pos = feet.below(depth);
            if (this.floor.contains(pos)) {
                return pos;
            }
        }
        return null;
    }

    private void endDance(ServerLevel level) {
        this.dancing = false;
        this.rounds++;
        paintAll(level, Tile.NEUTRAL, false);
        releaseSpotlights();
        this.safe.clear();
        if (this.rounds >= ROUNDS) {
            shatterFloor(level);
            startAfterhour();
            return;
        }
        this.packs = this.rounds + 1;
        callPack(level, this.rounds);
    }

    private void shatterFloor(ServerLevel level) {
        if (!this.floor.isEmpty()) {
            BlockPos feet = this.blockPosition();
            int bottom = this.floor.get(0).getY();
            for (BlockPos pos : BlockPos.betweenClosed(feet.getX() - PODIUM_RADIUS, bottom, feet.getZ() - PODIUM_RADIUS, feet.getX() + PODIUM_RADIUS, feet.getY() - 1, feet.getZ() + PODIUM_RADIUS)) {
                if (!level.getBlockState(pos).isAir()) {
                    level.destroyBlock(pos, false);
                }
            }
        }
        for (BlockPos pos : this.floor) {
            level.destroyBlock(pos, false);
        }
        for (Raver raver : level.getEntitiesOfClass(Raver.class, this.getBoundingBox().inflate(ARENA_RANGE))) {
            raver.kill();
        }
        this.floor.clear();
    }

    private void spawnCrowd(ServerLevel level) {
        if (this.floor.isEmpty()) {
            collectFloor();
        }
        int min = Math.min(PlatformHelper.getBigCheeseMinRavers(), PlatformHelper.getBigCheeseMaxRavers());
        int max = Math.max(PlatformHelper.getBigCheeseMinRavers(), PlatformHelper.getBigCheeseMaxRavers());
        int count = min + this.random.nextInt(max - min + 1);
        List<BlockPos> spots = new ArrayList<>();
        for (BlockPos tile : this.floor) {
            double distance = Math.sqrt(tile.distToCenterSqr(this.getX(), tile.getY() + 0.5D, this.getZ()));
            BlockPos above = tile.above();
            if (distance >= CROWD_MIN_DISTANCE && distance <= CROWD_MAX_DISTANCE
                    && level.getBlockState(above).getCollisionShape(level, above).isEmpty()
                    && level.getBlockState(above.above()).getCollisionShape(level, above.above()).isEmpty()) {
                spots.add(above);
            }
        }
        Collections.shuffle(spots, new Random(this.random.nextLong()));
        for (int i = 0; i < Math.min(count, spots.size()); i++) {
            BlockPos spot = spots.get(i);
            Raver raver = EntityTypeRegistry.RAVER.get().create(level);
            if (raver == null) {
                continue;
            }
            float yaw = (float) (Mth.atan2(this.getZ() - spot.getZ() - 0.5D, this.getX() - spot.getX() - 0.5D) * Mth.RAD_TO_DEG) - 90.0F;
            raver.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, yaw, 0.0F);
            raver.setYHeadRot(yaw);
            raver.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.MOB_SUMMONED, null);
            level.addFreshEntity(raver);
        }
    }

    private void callPack(ServerLevel level, int pack) {
        if (this.floor.isEmpty()) {
            collectFloor();
        }
        Guard[] guards = PACKS[Math.min(pack, PACKS.length - 1)];
        List<BlockPos> corners = corners();
        List<Player> fighters = fighters();
        level.playSound(null, this.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.0F, 1.2F);
        for (int i = 0; i < guards.length; i++) {
            BlockPos spot = corners.get(i % corners.size());
            Mob guard = summon(level, guards[i], spot);
            if (guard == null) {
                continue;
            }
            if (!fighters.isEmpty()) {
                guard.setTarget(fighters.get(this.random.nextInt(fighters.size())));
            }
            level.addFreshEntity(guard);
            level.sendParticles(ParticleTypes.POOF, guard.getX(), guard.getY() + 1.0D, guard.getZ(), 12, 0.3D, 0.6D, 0.3D, 0.02D);
        }
    }

    private @Nullable Mob summon(ServerLevel level, Guard type, BlockPos spot) {
        Mob guard = type == Guard.MAGE ? EntityTypeRegistry.CINDERRAIDER.get().create(level) : EntityTypeRegistry.RAIDER.get().create(level);
        if (guard == null) {
            return null;
        }
        float yaw = (float) (Mth.atan2(this.getZ() - spot.getZ() - 0.5D, this.getX() - spot.getX() - 0.5D) * Mth.RAD_TO_DEG) - 90.0F;
        guard.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, yaw, 0.0F);
        guard.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.MOB_SUMMONED, null);
        if (guard instanceof Cinderraider mage) {
            mage.setHealer(false);
            mage.setBouncer();
        } else if (guard instanceof Raider raider) {
            raider.setBouncer(true);
        }
        return guard;
    }

    private List<BlockPos> corners() {
        List<BlockPos> corners = new ArrayList<>();
        if (this.floor.isEmpty()) {
            corners.add(this.blockPosition().relative(this.getDirection(), 3));
            return corners;
        }
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : this.floor) {
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minZ = Math.min(minZ, pos.getZ());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        corners.add(freeTileNear(minX, minZ));
        corners.add(freeTileNear(maxX, maxZ));
        corners.add(freeTileNear(maxX, minZ));
        corners.add(freeTileNear(minX, maxZ));
        return corners;
    }

    private BlockPos freeTileNear(int x, int z) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos tile : this.floor) {
            BlockPos above = tile.above();
            if (!this.level().getBlockState(above).getCollisionShape(this.level(), above).isEmpty() || !this.level().getBlockState(above.above()).getCollisionShape(this.level(), above.above()).isEmpty()) {
                continue;
            }
            double distance = (tile.getX() - x) * (tile.getX() - x) + (tile.getZ() - z) * (tile.getZ() - z);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = above;
            }
        }
        return best != null ? best : new BlockPos(x, this.floor.get(0).getY() + 1, z);
    }

    private enum Guard {
        RAIDER, MAGE
    }

    private List<BlockPos> collectFloor() {
        this.floor.clear();
        List<BlockPos> layer = new ArrayList<>();
        for (int depth = 1; depth <= FLOOR_DEPTH; depth++) {
            BlockPos center = this.blockPosition().below(depth);
            layer.clear();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-FLOOR_RADIUS, 0, -FLOOR_RADIUS), center.offset(FLOOR_RADIUS, 0, FLOOR_RADIUS))) {
                if (!pos.equals(center) && this.level().getBlockState(pos).is(ObjectRegistry.HOEDOWN_FLOOR.get())) {
                    layer.add(pos.immutable());
                }
            }
            if (layer.size() > this.floor.size()) {
                this.floor.clear();
                this.floor.addAll(layer);
            }
        }
        return this.floor;
    }


    private void paintAll(ServerLevel level, Tile tile, boolean lit) {
        for (BlockPos pos : this.floor) {
            setTile(level, pos, tile, lit);
        }
    }

    private void setTile(ServerLevel level, BlockPos pos, Tile tile, boolean lit) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ObjectRegistry.HOEDOWN_FLOOR.get())) {
            return;
        }
        BlockState next = state.setValue(HoedownFloorBlock.TILE, tile).setValue(HoedownFloorBlock.LIT, lit);
        if (next != state) {
            level.setBlock(pos, next, 2);
        }
    }

    private List<Player> fighters() {
        AABB area = this.getBoundingBox().inflate(this.awake ? ARENA_RANGE : WAKE_RANGE);
        return this.level().getEntitiesOfClass(Player.class, area, player -> player.isAlive() && !player.isSpectator() && !player.isCreative());
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Awake", this.awake);
        tag.putBoolean("Crowded", this.crowded);
        tag.putInt("Packs", this.packs);
        tag.putBoolean("Dancing", this.dancing);
        tag.putInt("Rounds", this.rounds);
        tag.putBoolean("Afterhour", this.afterhour);
        tag.putInt("Wave", this.wave);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.awake = tag.getBoolean("Awake");
        this.crowded = tag.getBoolean("Crowded");
        this.packs = tag.getInt("Packs");
        this.dancing = tag.getBoolean("Dancing");
        this.rounds = tag.getInt("Rounds");
        this.afterhour = tag.getBoolean("Afterhour");
        this.entityData.set(AFTERHOUR, this.afterhour);
        this.wave = tag.getInt("Wave");
        this.waveTicks = 0;
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (!this.level().isClientSide && this.dancing && !this.isDeadOrDying()) {
            paintAll((ServerLevel) this.level(), Tile.NEUTRAL, false);
            releaseSpotlights();
        }
        super.remove(reason);
    }

    @Override
    public void startSeenByPlayer(@NotNull ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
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
