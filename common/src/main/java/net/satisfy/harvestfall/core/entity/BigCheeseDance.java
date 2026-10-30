package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock.Tile;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

final class BigCheeseDance {
    private static final int[] GREEN_TILES = {20, 15, 10, 5};
    static final int ROUNDS = GREEN_TILES.length;
    private static final int WAVES = 3;
    private static final int BLINK = 5;
    private static final int ALL_RED = 20;
    private static final int BLINK_TIME = 40;
    private static final int COUNTDOWN = 60;
    private static final int SHOW_STEAM_INTERVAL = 300;
    private static final int SHOW_BEATS = 16;
    private static final int FLOOR_SHOWS = 9;
    private static final int FLASH_BEATS = 32;
    private static final int SECTORS = 8;
    private static final int STEAM_LENGTH = 15;
    private static final int WAVE_PAUSE = 20;
    private static final double STEAM_LAUNCH = 1.1D;

    private final BigCheese boss;
    private final BigCheeseStage stage;
    private final Set<BlockPos> safe = new HashSet<>();
    private boolean dancing;
    private int rounds;
    private int wave;
    private int waveTicks;
    private int lastBeat = -1;

    BigCheeseDance(BigCheese boss, BigCheeseStage stage) {
        this.boss = boss;
        this.stage = stage;
    }

    boolean isDancing() {
        return this.dancing;
    }

    int rounds() {
        return this.rounds;
    }

    void clearSafe() {
        this.safe.clear();
    }

    void stop() {
        this.dancing = false;
    }

    void start() {
        this.dancing = true;
        this.wave = 0;
        this.waveTicks = 0;
        this.stage.collectFloor();
        this.stage.collectSpotlights();
        this.stage.releaseSpotlights();
        this.boss.playSound(SoundEvents.PILLAGER_CELEBRATE, 2.0F, 0.8F);
    }

    void tick(ServerLevel level) {
        if (this.stage.floor().isEmpty()) {
            this.stage.collectFloor();
            this.stage.collectSpotlights();
            if (this.stage.floor().isEmpty()) {
                end(level);
                return;
            }
        }
        BlockPos at = this.boss.blockPosition();
        int choose = ALL_RED + BLINK_TIME;
        int steam = choose + warningTime();
        this.waveTicks++;
        if (this.waveTicks == 1) {
            this.safe.clear();
            this.stage.paintAll(level, Tile.RED, true);
            this.stage.cue(SpotlightBlockEntity.Cue.ALERT);
            level.playSound(null, at, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 2.0F, 0.5F);
        } else if (this.waveTicks < choose) {
            if (this.waveTicks == ALL_RED) {
                this.stage.cue(SpotlightBlockEntity.Cue.STROBE);
            }
            if (this.waveTicks >= ALL_RED && (this.waveTicks - ALL_RED) % BLINK == 0) {
                boolean on = ((this.waveTicks - ALL_RED) / BLINK) % 2 == 1;
                this.stage.paintAll(level, on || PlatformHelper.reduceFlashingLights() ? Tile.RED : Tile.NEUTRAL, false);
                this.stage.vents(level, false);
                level.playSound(null, at, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 1.5F, 1.0F);
            }
        } else if (this.waveTicks == choose) {
            this.stage.paintAll(level, Tile.RED, true);
            this.stage.cue(SpotlightBlockEntity.Cue.NONE);
            layOut(level);
            level.playSound(null, at, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 2.0F, 1.2F);
        } else if (this.waveTicks < steam) {
            if (steam - this.waveTicks <= COUNTDOWN && (steam - this.waveTicks) % 20 == 0) {
                level.playSound(null, at, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 2.0F, 1.5F);
            }
        } else if (this.waveTicks == steam) {
            blast(level);
            this.stage.vents(level, true);
            this.stage.cue(SpotlightBlockEntity.Cue.BLAST);
        } else if (this.waveTicks == steam + STEAM_LENGTH) {
            this.stage.paintAll(level, Tile.NEUTRAL, false);
            this.stage.releaseSpotlights();
            this.stage.cue(SpotlightBlockEntity.Cue.NONE);
        } else if (this.waveTicks >= steam + STEAM_LENGTH + WAVE_PAUSE) {
            this.wave++;
            this.waveTicks = 0;
            if (this.wave >= waves()) {
                end(level);
            }
        }
    }

    void tickBeat(ServerLevel level) {
        if (this.boss.tickCount % BigCheese.FLOOR_REFRESH == 0 || this.stage.floor().isEmpty() && this.boss.tickCount % 20 == 0) {
            this.stage.collectFloor();
            this.stage.collectSpotlights();
        }
        if (level.getGameTime() % SHOW_STEAM_INTERVAL == 0) {
            this.stage.vents(level, true);
        }
        this.stage.leak(level);
        if (this.stage.floor().isEmpty() || level.getNearestPlayer(this.boss, BigCheese.LOOK_RANGE) == null || PlatformHelper.reduceFlashingLights()) {
            return;
        }
        int beat = Mth.floor(BigCheese.beats(level.getGameTime(), 0.0F));
        if (beat == this.lastBeat) {
            return;
        }
        this.lastBeat = beat;
        BlockPos center = this.boss.blockPosition();
        int show = Math.floorMod(beat / SHOW_BEATS, FLOOR_SHOWS);
        boolean flash = beat % FLASH_BEATS == 0;
        for (BlockPos pos : this.stage.floor()) {
            int dx = pos.getX() - center.getX();
            int dz = pos.getZ() - center.getZ();
            this.stage.setTile(level, pos, Tile.NEUTRAL, flash || floorShow(show, dx, dz, beat, pos));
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

    private void layOut(ServerLevel level) {
        List<BlockPos> shuffled = new ArrayList<>(this.stage.floor());
        Collections.shuffle(shuffled, new Random(this.boss.getRandom().nextLong()));
        int green = Math.min(shuffled.size(), Math.max(3, GREEN_TILES[Math.min(this.rounds, ROUNDS - 1)] + this.boss.pick(5, 0, -3)) + Math.max(0, this.boss.fighters().size() - 1));
        this.safe.clear();
        this.safe.addAll(shuffled.subList(0, green));
        for (BlockPos pos : this.safe) {
            this.stage.setTile(level, pos, Tile.GREEN, true);
        }
        List<BlockPos> marks = new ArrayList<>(this.safe);
        Collections.shuffle(marks, new Random(this.boss.getRandom().nextLong()));
        List<BlockPos> spotlights = this.stage.spotlights();
        for (int i = 0; i < spotlights.size(); i++) {
            this.stage.aim(spotlights.get(i), marks.isEmpty() ? null : marks.get(i % marks.size()));
        }
    }

    private void blast(ServerLevel level) {
        DamageSource source = this.boss.damage(level, BigCheese.STEAM_DAMAGE);
        for (BlockPos pos : this.stage.floor()) {
            if (this.safe.contains(pos)) {
                continue;
            }
            level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 4, 0.25D, 0.6D, 0.25D, 0.05D);
        }
        level.playSound(null, this.boss.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.7F);
        for (Player player : this.boss.fighters()) {
            BlockPos tile = this.stage.tileBelow(player);
            if (tile == null || this.safe.contains(tile)) {
                continue;
            }
            if (player.hurt(source, PlatformHelper.getBigCheeseSteamDamage())) {
                player.setDeltaMovement(player.getDeltaMovement().x, STEAM_LAUNCH, player.getDeltaMovement().z);
                player.hurtMarked = true;
            }
        }
    }

    private void end(ServerLevel level) {
        this.dancing = false;
        this.rounds++;
        this.stage.paintAll(level, Tile.NEUTRAL, false);
        this.stage.releaseSpotlights();
        this.safe.clear();
        if (this.rounds >= ROUNDS) {
            this.stage.shatterFloor(level);
            this.boss.startAfterhour();
            return;
        }
        this.boss.callPack(level, this.rounds);
    }

    private int warningTime() {
        return Math.max(10, PlatformHelper.getBigCheeseWarningTime() + this.boss.pick(20, 0, -15));
    }

    private int waves() {
        return this.boss.pick(2, WAVES, 4);
    }

    void save(CompoundTag tag) {
        tag.putBoolean("Dancing", this.dancing);
        tag.putInt("Rounds", this.rounds);
        tag.putInt("Wave", this.wave);
    }

    void load(CompoundTag tag) {
        this.dancing = tag.getBoolean("Dancing");
        this.rounds = tag.getInt("Rounds");
        this.wave = tag.getInt("Wave");
        this.waveTicks = 0;
    }
}
