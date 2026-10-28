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
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.block.entity.RaidDeckBlockEntity;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

@Environment(EnvType.CLIENT)
public final class RaidDeckMusic {
    private static final double RANGE = 64.0D;
    private static final float BASS_UNTIL = 0.3F;
    private static final float FULL_FROM = 0.25F;
    private static @Nullable Track bass;
    private static @Nullable Track full;

    private RaidDeckMusic() {
    }

    public static boolean playing() {
        return bass != null && !bass.isStopped() || full != null && !full.isStopped();
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(RaidDeckMusic::tick);
    }

    private static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        Entity camera = minecraft.getCameraEntity();
        if (level == null || camera == null) {
            bass = null;
            full = null;
            return;
        }
        if (bass != null && !bass.isStopped()) {
            minecraft.getMusicManager().stopPlaying();
            return;
        }
        RaidDeckBlockEntity deck = RaidDeckBlockEntity.PLAYING.stream()
                .filter(entity -> entity.getLevel() == level && !entity.isRemoved() && entity.isCountingDown())
                .filter(entity -> entity.getBlockPos().getCenter().distanceTo(camera.position()) < RANGE)
                .min(Comparator.comparingDouble(entity -> entity.getBlockPos().getCenter().distanceToSqr(camera.position())))
                .orElse(null);
        if (deck == null) {
            bass = null;
            full = null;
            return;
        }
        float beats = BigCheese.beats(level.getGameTime(), 0.0F);
        if (beats - Mth.floor(beats) >= BigCheese.BEATS_PER_TICK) {
            return;
        }
        bass = new Track(SoundEventRegistry.MUSIC_BIG_CHEESE_BASS.get(), deck, true);
        full = new Track(SoundEventRegistry.MUSIC_BIG_CHEESE.get(), deck, false);
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(bass);
        minecraft.getSoundManager().play(full);
    }

    private static final class Track extends AbstractTickableSoundInstance {
        private final RaidDeckBlockEntity deck;
        private final boolean bassLayer;

        private Track(SoundEvent sound, RaidDeckBlockEntity deck, boolean bassLayer) {
            super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
            this.deck = deck;
            this.bassLayer = bassLayer;
            this.looping = true;
            this.delay = 0;
            this.attenuation = Attenuation.NONE;
            Vec3 center = deck.getBlockPos().getCenter();
            this.x = center.x;
            this.y = center.y;
            this.z = center.z;
            follow();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            if (this.deck.isRemoved() || !this.deck.isCountingDown()) {
                this.stop();
                return;
            }
            follow();
        }

        private void follow() {
            Entity camera = Minecraft.getInstance().getCameraEntity();
            double distance = camera == null ? RANGE : camera.position().distanceTo(this.deck.getBlockPos().getCenter());
            float fade = 1.0F - (float) Mth.clamp(distance / RANGE, 0.0D, 1.0D);
            float progress = this.deck.progress();
            float rise = Mth.clamp((progress - FULL_FROM) / (1.0F - FULL_FROM), 0.0F, 1.0F);
            float volume;
            if (this.bassLayer) {
                volume = Mth.clamp(progress / BASS_UNTIL, 0.15F, 1.0F) * (1.0F - rise);
            } else {
                volume = rise * rise;
            }
            this.volume = Math.max(0.001F, volume * Math.min(1.0F, fade * 2.0F));
        }
    }
}
