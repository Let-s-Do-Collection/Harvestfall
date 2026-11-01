package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock.Tile;
import net.satisfy.harvestfall.core.block.entity.DiscoBallBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.effect.ShockedEffect;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

final class BigCheeseAfterhour {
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
    private static final int STEAM_BACK_JETS = 8;
    private static final float[] SPEAKER_THRESHOLDS = {0.75F, 0.5F, 0.25F};
    private static final int FRENZY_WAVE = 1;
    private static final int FRENZY_STEPS = 8;
    private static final int FRENZY_LEAD = 30;
    private static final int FRENZY_GAP_START = 20;
    private static final int FRENZY_GAP_END = 4;
    private static final float FRENZY_TEMPO_START = 0.8F;
    private static final float FRENZY_TEMPO_END = 0.35F;
    private static final double ARENA_EDGE = 8.0D;
    private static final int EDGE_GRACE = 20;
    private static final int EDGE_SPARKS = 24;
    private static final double THROW_SCALE = 0.12D;
    private static final double THROW_MIN = 0.6D;
    private static final double THROW_MAX = 1.6D;
    private static final double THROW_LIFT = 0.55D;
    private static final double WAVE_SPEED = 0.45D;
    private static final double WAVE_SPACING = 0.6D;
    private static final double WAVE_LOW = 0.35D;
    private static final double WAVE_HIGH = 1.6D;
    private static final int LANDING_TICKS = 10;
    private static final int SEARCH_RADIUS = 20;
    private static final int SEARCH_DEPTH = 24;
    private static final int LANDING_TIMEOUT = 100;

    private final BigCheese boss;
    private final BigCheeseStage stage;
    private final List<Integer> safeCells = new ArrayList<>();
    private final Set<Integer> electroCells = new HashSet<>();
    private final Set<UUID> waveHit = new HashSet<>();
    private boolean ready;
    private int phaseTicks;
    private double baseY;
    private @Nullable AABB room;
    private int nextAttack;
    private int rotation;
    private boolean speakerPause;
    private boolean speakersUp;
    private int steamTicks;
    private Steam steam = Steam.NONE;
    private Direction patternWall = Direction.NORTH;
    private int electroTicks;
    private Electro electro = Electro.NONE;
    private boolean thrown;
    private int speakerWaves;
    private int frenzy;
    private @Nullable Attack lastFrenzy;
    private @Nullable Double waveFront;
    private boolean waveHigh;
    private Direction waveDirection = Direction.NORTH;

    BigCheeseAfterhour(BigCheese boss, BigCheeseStage stage) {
        this.boss = boss;
        this.stage = stage;
    }

    boolean isReady() {
        return this.ready;
    }

    boolean speakersUp() {
        return this.speakersUp;
    }

    @Nullable AABB room() {
        return this.room;
    }

    void begin() {
        this.ready = false;
        this.phaseTicks = 0;
    }

    void calm() {
        this.electroCells.clear();
        this.steam = Steam.NONE;
        this.electro = Electro.NONE;
    }

    void scanSpeakers(ServerLevel level) {
        if (this.room != null && this.boss.tickCount % 5 == 0) {
            this.speakersUp = !level.getEntitiesOfClass(Speaker.class, this.room.inflate(4.0D), speaker -> !speaker.isRemoved()).isEmpty();
        }
    }

    void tick(ServerLevel level) {
        this.phaseTicks++;
        if (!this.ready) {
            if (this.boss.onGround() && this.phaseTicks > LANDING_TICKS || this.phaseTicks > LANDING_TIMEOUT) {
                setup(level);
            }
            return;
        }
        if (this.boss.tickCount % BigCheese.FLOOR_REFRESH == 0) {
            this.stage.collectSpotlights();
        }
        tickRotation(level);
        tickSteam(level);
        tickElectro(level);
        tickSpeakers(level);
        this.stage.leak(level);
        paint(level);
    }

    private void setup(ServerLevel level) {
        this.ready = true;
        BlockPos center = this.boss.blockPosition();
        BlockPos booth = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-SEARCH_RADIUS, -SEARCH_DEPTH, -SEARCH_RADIUS), center.offset(SEARCH_RADIUS, 4, SEARCH_RADIUS))) {
            if ((level.getBlockState(pos).is(Blocks.JUKEBOX) || level.getBlockState(pos).is(ObjectRegistry.RAID_DECK.get())) && pos.distSqr(center) < best) {
                best = pos.distSqr(center);
                booth = pos.immutable();
            }
        }
        if (booth != null) {
            Vec3 stand = Vec3.atBottomCenterOf(booth).add(Vec3.directionFromRotation(0.0F, this.boss.getYRot()).scale(-1.0D));
            this.boss.teleportTo(stand.x, booth.getY(), stand.z);
        }
        List<BlockPos> floor = this.stage.floor();
        floor.clear();
        this.stage.collectFloor();
        this.stage.collectSpotlights();
        this.baseY = floor.isEmpty() ? this.boss.getY() : floor.get(0).getY() + 1.0D;
        BlockPos at = this.boss.blockPosition();
        int minX = at.getX() - ROOM_FALLBACK;
        int maxX = at.getX() + ROOM_FALLBACK;
        int minZ = at.getZ() - ROOM_FALLBACK;
        int maxZ = at.getZ() + ROOM_FALLBACK;
        if (!floor.isEmpty()) {
            minX = Integer.MAX_VALUE;
            maxX = Integer.MIN_VALUE;
            minZ = Integer.MAX_VALUE;
            maxZ = Integer.MIN_VALUE;
            for (BlockPos pos : floor) {
                minX = Math.min(minX, pos.getX());
                maxX = Math.max(maxX, pos.getX());
                minZ = Math.min(minZ, pos.getZ());
                maxZ = Math.max(maxZ, pos.getZ());
            }
        }
        this.room = new AABB(minX, this.baseY, minZ, maxX + 1, this.baseY + 3.0D, maxZ + 1);
        this.stage.paintAll(level, Tile.NEUTRAL, false);
        this.stage.releaseSpotlights();
        this.nextAttack = FIRST_ATTACK;
        this.rotation = 0;
        this.speakerWaves = 0;
        level.playSound(null, this.boss.blockPosition(), SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 2.0F, 0.8F);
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
        } else if (this.steam == Steam.PATTERN) {
            tickPattern(level);
        }
    }

    private void tickRotation(ServerLevel level) {
        if (this.room == null || this.steam != Steam.NONE || this.electro != Electro.NONE || --this.nextAttack > 0) {
            return;
        }
        RandomSource random = this.boss.getRandom();
        boolean speakers = !level.getEntitiesOfClass(Speaker.class, this.room.inflate(4.0D)).isEmpty();
        Attack attack;
        if (this.frenzy > 0) {
            this.frenzy--;
            do {
                attack = Attack.values()[random.nextInt(Attack.values().length)];
            } while (attack == this.lastFrenzy);
            this.lastFrenzy = attack;
            speakers = false;
            level.playSound(null, this.boss.blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.HOSTILE, 2.0F, 0.8F + 0.15F * (FRENZY_STEPS - this.frenzy));
        } else {
            attack = speakers ? Attack.PATTERN : Attack.values()[this.rotation % Attack.values().length];
            if (!speakers) {
                this.rotation++;
            }
        }
        this.speakerPause = speakers;
        switch (attack) {
            case PATTERN -> startPattern(level);
            case ELECTRO -> startElectro(level);
            case WAVE -> startWave(level);
        }
    }

    private void restAfterAttack() {
        if (this.frenzy > 0) {
            this.nextAttack = Math.max(1, (int) Mth.lerp(frenzyProgress(), FRENZY_GAP_START, FRENZY_GAP_END));
            return;
        }
        if (this.lastFrenzy != null) {
            this.lastFrenzy = null;
            this.nextAttack = FIRST_ATTACK;
            this.stage.mood(DiscoBallBlockEntity.Mood.PARTY);
            this.stage.cue(SpotlightBlockEntity.Cue.NONE);
            return;
        }
        this.nextAttack = (int) (Mth.lerp(this.boss.rest(), PAUSE_FAST, PAUSE_SLOW) * this.boss.pick(1.3D, 1.0D, 0.8D)) + (this.speakerPause ? SPEAKER_PAUSE : 0);
    }

    private int electroWarning() {
        return tempo(this.boss.pick(60, ELECTRO_WARNING, 35));
    }

    private float frenzyProgress() {
        return (float) (FRENZY_STEPS - 1 - this.frenzy) / (FRENZY_STEPS - 1);
    }

    private int tempo(int ticks) {
        if (this.lastFrenzy == null) {
            return ticks;
        }
        return Math.max(6, (int) (ticks * Mth.lerp(frenzyProgress(), FRENZY_TEMPO_START, FRENZY_TEMPO_END)));
    }

    private void startFrenzy(ServerLevel level) {
        this.frenzy = FRENZY_STEPS;
        this.lastFrenzy = null;
        if (this.steam == Steam.NONE && this.electro == Electro.NONE) {
            this.nextAttack = Math.min(this.nextAttack, FRENZY_LEAD);
        }
        this.stage.mood(DiscoBallBlockEntity.Mood.ALERT);
        this.stage.cue(SpotlightBlockEntity.Cue.STROBE);
        level.playSound(null, this.boss.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.0F, 1.8F);
        level.playSound(null, this.boss.blockPosition(), SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 2.0F, 1.2F);
    }

    private int shockDuration() {
        return (int) (PlatformHelper.getBigCheeseShockDuration() * this.boss.pick(0.6D, 1.0D, 1.4D));
    }

    private void startWave(ServerLevel level) {
        RandomSource random = this.boss.getRandom();
        this.steamTicks = 0;
        this.steam = Steam.WAVE;
        this.waveHigh = random.nextBoolean();
        this.waveDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        this.waveFront = null;
        this.boss.syncWave(this.waveHigh ? 2 : 1);
        this.stage.vents(level, false);
        level.playSound(null, this.boss.blockPosition(), this.waveHigh ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 2.0F, this.waveHigh ? 1.6F : 0.5F);
    }

    private void startPattern(ServerLevel level) {
        RandomSource random = this.boss.getRandom();
        this.steamTicks = 0;
        this.steam = Steam.PATTERN;
        this.safeCells.clear();
        List<Integer> open = new ArrayList<>();
        for (int cell = 0; cell < GRID * GRID; cell++) {
            if (!this.electroCells.contains(cell)) {
                open.add(cell);
            }
        }
        Collections.shuffle(open, new Random(random.nextLong()));
        int free = this.boss.rest() > 0.5F ? 2 : 1;
        this.safeCells.addAll(open.subList(0, Math.min(free, open.size())));
        this.patternWall = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        this.boss.syncWave(3);
        List<BlockPos> spotlights = this.stage.spotlights();
        for (int i = 0; i < spotlights.size() && !this.safeCells.isEmpty(); i++) {
            Vec3 spot = cellCenter(this.safeCells.get(i % this.safeCells.size()));
            this.stage.aim(spotlights.get(i), BlockPos.containing(spot.x, this.baseY - 1.0D, spot.z));
        }
        this.stage.vents(level, false);
        level.playSound(null, this.boss.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 2.0F, 1.2F);
    }

    private void endSteam() {
        this.steam = Steam.NONE;
        this.boss.syncWave(0);
        this.safeCells.clear();
        this.stage.releaseSpotlights();
        restAfterAttack();
    }

    private void tickWave(ServerLevel level) {
        this.steamTicks++;
        if (this.waveFront == null) {
            if (this.steamTicks >= tempo(WAVE_WARNING)) {
                this.waveFront = start(this.waveDirection);
                this.waveHit.clear();
                level.playSound(null, this.boss.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.6F);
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
        DamageSource source = this.boss.damage(level, BigCheese.STEAM_DAMAGE);
        for (Player player : this.boss.fighters()) {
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
        int warning = tempo(PATTERN_WARNING);
        if (this.steamTicks < warning) {
            if (this.steamTicks % 10 == 0) {
                this.stage.vents(level, false);
            }
            return;
        }
        if (this.steamTicks == warning) {
            this.stage.vents(level, true);
            DamageSource source = this.boss.damage(level, BigCheese.STEAM_DAMAGE);
            boolean played = false;
            for (Player player : this.boss.fighters()) {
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
        if (this.steamTicks <= warning + PATTERN_BLAST) {
            RandomSource random = this.boss.getRandom();
            double width = this.room.getXsize() / GRID;
            double depth = this.room.getZsize() / GRID;
            for (int cell = 0; cell < GRID * GRID; cell++) {
                if (this.safeCells.contains(cell)) {
                    continue;
                }
                Vec3 middle = cellCenter(cell);
                for (int i = 0; i < 4; i++) {
                    double x = middle.x + (random.nextDouble() - 0.5D) * width;
                    double z = middle.z + (random.nextDouble() - 0.5D) * depth;
                    double y = this.baseY - 0.25D + random.nextDouble() * 1.5D;
                    level.sendParticles(FoundationParticles.SOUP_STEAM.get(), x, y, z, 0, this.patternWall.getStepX(), 0.0D, this.patternWall.getStepZ(), 1.5D);
                }
            }
            return;
        }
        endSteam();
    }

    private void steamBack(ServerLevel level, DamageSource source) {
        if (this.boss.isShieldUp()) {
            level.playSound(null, this.boss.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.5F, 0.8F);
            return;
        }
        Vec3 target = this.boss.position().add(0.0D, 1.4D, 0.0D);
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
        level.playSound(null, this.boss.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.6F);
        this.boss.takeSteamBack(level, source);
    }

    private void shrinkArena(ServerLevel level) {
        RandomSource random = this.boss.getRandom();
        AABB edge = this.room.inflate(ARENA_EDGE, 0.0D, ARENA_EDGE);
        for (int i = 0; i < EDGE_SPARKS; i++) {
            double x = edge.minX + random.nextDouble() * edge.getXsize();
            double z = edge.minZ + random.nextDouble() * edge.getZsize();
            BlockPos ground = BlockPos.containing(x, this.baseY - 1.0D, z);
            if (level.getBlockState(ground).is(ObjectRegistry.HOEDOWN_FLOOR.get()) || level.getBlockState(ground).isAir() || !level.getBlockState(ground.above()).isAir()) {
                continue;
            }
            ShockedEffect.spark(level, x, this.baseY + 0.15D, z, 1, 0.05D, 0.15D);
        }
        if (this.steamTicks < EDGE_GRACE) {
            return;
        }
        DamageSource source = this.boss.damage(level, BigCheese.SHOCK_DAMAGE);
        for (Player player : this.boss.fighters()) {
            if (!player.onGround() || player.hasEffect(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED)) || !edge.contains(player.getX(), this.baseY + 0.5D, player.getZ())) {
                continue;
            }
            if (!level.getBlockState(player.blockPosition().below()).is(ObjectRegistry.HOEDOWN_FLOOR.get())) {
                shock(level, player, source);
            }
        }
    }

    private void shock(ServerLevel level, Player player, DamageSource source) {
        player.hurt(source, PlatformHelper.getBigCheeseShockDamage());
        player.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED), MobEffectRegistry.duration(MobEffectRegistry.SHOCKED, shockDuration()), 0, false, false, true), this.boss);
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.4F, 2.0F);
    }

    private void tickElectro(ServerLevel level) {
        if (this.room == null || this.electro == Electro.NONE) {
            return;
        }
        RandomSource random = this.boss.getRandom();
        this.electroTicks++;
        boolean active = this.electro == Electro.ACTIVE;
        double width = this.room.getXsize() / GRID;
        double depth = this.room.getZsize() / GRID;
        for (int cell : this.electroCells) {
            Vec3 middle = cellCenter(cell);
            int sparks = active ? 4 : (random.nextInt(3) == 0 ? 1 : 0);
            for (int i = 0; i < sparks; i++) {
                ShockedEffect.spark(level, middle.x + (random.nextDouble() - 0.5D) * width, this.baseY + 0.15D, middle.z + (random.nextDouble() - 0.5D) * depth, 1, 0.05D, 0.15D);
            }
        }
        if (!active) {
            if (!this.thrown && this.electroTicks == electroWarning() / 2 && random.nextFloat() < THROW_CHANCE) {
                throwIntoSparks(level);
            }
            if (this.electroTicks >= electroWarning()) {
                this.electro = Electro.ACTIVE;
                this.electroTicks = 0;
                level.playSound(null, this.boss.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.0F, 1.6F);
            }
            return;
        }
        if (this.electroTicks % 10 == 0) {
            level.playSound(null, this.boss.blockPosition(), SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.HOSTILE, 0.6F, 2.0F);
        }
        DamageSource source = this.boss.damage(level, BigCheese.SHOCK_DAMAGE);
        for (Player player : this.boss.fighters()) {
            if (!player.onGround() || player.hasEffect(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED))) {
                continue;
            }
            if (this.electroCells.contains(cellOf(player.getX(), player.getZ())) && Math.abs(player.getY() - this.baseY) < 1.0D) {
                shock(level, player, source);
            }
        }
        if (this.electroTicks >= tempo(ELECTRO_ACTIVE)) {
            this.electro = Electro.NONE;
            this.electroCells.clear();
            restAfterAttack();
        }
    }

    private void tickSpeakers(ServerLevel level) {
        if (this.speakerWaves >= SPEAKER_THRESHOLDS.length || this.boss.rest() > SPEAKER_THRESHOLDS[this.speakerWaves] || this.room == null) {
            return;
        }
        if (this.speakerWaves == FRENZY_WAVE) {
            this.speakerWaves++;
            startFrenzy(level);
            return;
        }
        boolean flip = this.speakerWaves % 2 == 1;
        this.speakerWaves++;
        placeSpeaker(level, flip ? this.room.maxX - 1.5D : this.room.minX + 1.5D, this.room.minZ + 1.5D);
        placeSpeaker(level, flip ? this.room.minX + 1.5D : this.room.maxX - 1.5D, this.room.maxZ - 1.5D);
        level.playSound(null, this.boss.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.0F, 1.4F);
    }

    private void placeSpeaker(ServerLevel level, double x, double z) {
        BlockPos spot = BlockPos.containing(x, this.baseY, z);
        Speaker speaker = EntityTypeRegistry.SPEAKER.get().create(level);
        if (speaker == null) {
            return;
        }
        speaker.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, this.boss.getRandom().nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(speaker);
        level.sendParticles(ParticleTypes.POOF, speaker.getX(), speaker.getY() + 1.0D, speaker.getZ(), 16, 0.4D, 0.8D, 0.4D, 0.02D);
        level.playSound(null, spot, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    private void startElectro(ServerLevel level) {
        this.electro = Electro.WARN;
        this.electroTicks = 0;
        this.electroCells.clear();
        this.electroCells.addAll(electroPattern());
        this.thrown = false;
        level.playSound(null, this.boss.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.5F, 1.8F);
    }

    private Set<Integer> electroPattern() {
        RandomSource random = this.boss.getRandom();
        Set<Integer> cells = new HashSet<>();
        int last = GRID - 1;
        int half = GRID / 2;
        switch (random.nextInt(this.boss.rest() > 0.5F ? 4 : 6)) {
            case 0 -> quadrant(cells, random.nextInt(2) * half, random.nextInt(2) * half);
            case 1 -> {
                boolean flip = random.nextBoolean();
                quadrant(cells, 0, flip ? 0 : half);
                quadrant(cells, half, flip ? half : 0);
            }
            case 2 -> {
                int line = random.nextInt(GRID);
                boolean rows = random.nextBoolean();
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
                boolean rows = random.nextBoolean();
                for (int i = 0; i < GRID * GRID; i++) {
                    int line = rows ? i / GRID : i % GRID;
                    if (line % 2 == 0) {
                        cells.add(i);
                    }
                }
            }
            default -> {
                boolean axis = random.nextBoolean();
                boolean side = random.nextBoolean();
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
        RandomSource random = this.boss.getRandom();
        List<Player> candidates = this.boss.fighters().stream().filter(player -> player.onGround() && !this.electroCells.contains(cellOf(player.getX(), player.getZ()))).toList();
        if (candidates.isEmpty() || this.electroCells.isEmpty()) {
            return;
        }
        this.thrown = true;
        Player player = candidates.get(random.nextInt(candidates.size()));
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
        level.playSound(null, this.boss.blockPosition(), SoundEvents.PILLAGER_CELEBRATE, SoundSource.HOSTILE, 1.5F, 1.2F);
    }

    private void paint(ServerLevel level) {
        boolean blink = this.electro == Electro.WARN && (this.electroTicks / 5) % 2 == 0;
        for (BlockPos pos : this.stage.floor()) {
            int cell = cellOf(pos.getX() + 0.5D, pos.getZ() + 0.5D);
            if (this.electroCells.contains(cell) && (this.electro == Electro.ACTIVE || blink)) {
                this.stage.setTile(level, pos, Tile.BLUE, true);
            } else if (this.steam == Steam.PATTERN) {
                this.stage.setTile(level, pos, this.safeCells.contains(cell) ? Tile.GREEN : Tile.RED, true);
            } else {
                this.stage.setTile(level, pos, Tile.NEUTRAL, false);
            }
        }
    }

    private double start(Direction direction) {
        return switch (direction) {
            case EAST -> this.room.minX;
            case WEST -> -this.room.maxX;
            case SOUTH -> this.room.minZ;
            default -> -this.room.maxZ;
        };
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
}
