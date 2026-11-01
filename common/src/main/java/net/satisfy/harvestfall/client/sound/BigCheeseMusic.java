package net.satisfy.harvestfall.client.sound;

import dev.architectury.event.events.client.ClientTickEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.satisfy.harvestfall.core.block.entity.DiscoBallBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

@Environment(EnvType.CLIENT)
public final class BigCheeseMusic {
    private static final double RANGE = 64.0D;
    private static final float BASS_VOLUME = 0.9F;
    private static final float OPEN_SPEED = 0.12F;
    private static float open;
    private static long startTick;
    private static final float LOOP_BEATS = 320.0F;
    private static final float MOTIF_START = 284.0F;
    private static final float MOTIF_END = 300.0F;
    private static @Nullable Track full;
    private static @Nullable Track bass;
    private static @Nullable Track afterhour;

    private BigCheeseMusic() {
    }

    public static boolean playing() {
        return full != null && !full.isStopped();
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(BigCheeseMusic::tick);
    }

    private static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        Entity camera = minecraft.getCameraEntity();
        if (level == null || camera == null) {
            full = null;
            bass = null;
            afterhour = null;
            return;
        }
        boolean playing = full != null && !full.isStopped();
        if (playing && level.getGameTime() - startTick > 40 && !minecraft.getSoundManager().isActive(full)) {
            minecraft.getSoundManager().stop(full);
            if (bass != null) {
                minecraft.getSoundManager().stop(bass);
            }
            if (afterhour != null) {
                minecraft.getSoundManager().stop(afterhour);
            }
            full = null;
            playing = false;
        }
        boolean motif = false;
        if (playing) {
            float loopBeat = ((level.getGameTime() - startTick) * BigCheese.BEATS_PER_TICK) % LOOP_BEATS;
            motif = loopBeat >= MOTIF_START && loopBeat < MOTIF_END;
        }
        SpotlightBlockEntity.motif = motif;
        DiscoBallBlockEntity.motif = motif;
        if (playing) {
            minecraft.getMusicManager().stopPlaying();
            float wanted = OccludedSounds.canSee(level, camera, full.cheese.position()) ? 1.0F : 0.0F;
            open += (wanted - open) * OPEN_SPEED;
            return;
        }
        BigCheese cheese = level.getEntitiesOfClass(BigCheese.class, camera.getBoundingBox().inflate(RANGE), Entity::isAlive)
                .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(camera))).orElse(null);
        if (cheese == null) {
            full = null;
            bass = null;
            afterhour = null;
            return;
        }
        float beats = BigCheese.beats(level.getGameTime(), 0.0F);
        if (beats - Mth.floor(beats) >= BigCheese.BEATS_PER_TICK) {
            return;
        }
        open = OccludedSounds.canSee(level, camera, cheese.position()) ? 1.0F : 0.0F;
        full = new Track(SoundEventRegistry.MUSIC_BIG_CHEESE.get(), cheese, Layer.FULL);
        bass = new Track(SoundEventRegistry.MUSIC_BIG_CHEESE_BASS.get(), cheese, Layer.BASS);
        afterhour = new Track(SoundEventRegistry.MUSIC_BIG_CHEESE_AFTERHOUR.get(), cheese, Layer.AFTERHOUR);
        startTick = level.getGameTime();
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(full);
        minecraft.getSoundManager().play(bass);
        minecraft.getSoundManager().play(afterhour);
    }

    private static float fade(double distance) {
        return 1.0F - (float) Mth.clamp(distance / RANGE, 0.0D, 1.0D);
    }

    private static final class Track extends AbstractTickableSoundInstance {
        final BigCheese cheese;
        private final Layer layer;

        private Track(SoundEvent sound, BigCheese cheese, Layer layer) {
            super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
            this.cheese = cheese;
            this.layer = layer;
            this.looping = true;
            this.delay = 0;
            this.attenuation = Attenuation.NONE;
            follow();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            if (this.cheese.isRemoved() || this.cheese.deathTime >= BigCheese.DEATH_POINT) {
                this.stop();
                return;
            }
            follow();
            if (this.cheese.isDeadOrDying()) {
                float stop = (float) this.cheese.deathTime / BigCheese.DEATH_POINT;
                this.pitch = Math.max(0.5F, 1.0F - 0.5F * stop);
                this.volume = Math.max(0.001F, this.volume * (1.0F - stop * stop));
            }
        }

        private void follow() {
            this.x = this.cheese.getX();
            this.y = this.cheese.getY();
            this.z = this.cheese.getZ();
            Entity camera = Minecraft.getInstance().getCameraEntity();
            double distance = camera == null ? RANGE : camera.distanceTo(this.cheese);
            float fade = fade(distance);
            float volume;
            if (this.cheese.isAfterhour()) {
                volume = this.layer == Layer.AFTERHOUR ? Math.min(1.0F, fade * 2.0F) : 0.0F;
            } else if (this.layer == Layer.BASS) {
                volume = (1.0F - open) * fade * BASS_VOLUME;
            } else if (this.layer == Layer.FULL) {
                volume = open * Math.min(1.0F, fade * 2.0F);
            } else {
                volume = 0.0F;
            }
            this.volume = Math.max(0.001F, this.cheese.isMusicOn() ? volume : 0.0F);
        }
    }

    private enum Layer {
        FULL, BASS, AFTERHOUR
    }
}
