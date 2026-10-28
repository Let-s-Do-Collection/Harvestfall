package net.satisfy.harvestfall.client.sound;

import dev.architectury.event.events.client.ClientTickEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class MineMusic {
    private static final int DEPTH = 10;
    private static final float FADE = 1.0F / 60.0F;
    private static @Nullable Track track;

    private MineMusic() {
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(MineMusic::tick);
    }

    private static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        Entity camera = minecraft.getCameraEntity();
        if (level == null || camera == null) {
            track = null;
            return;
        }
        boolean underground = underground(level, camera);
        if (track != null && !track.isStopped()) {
            track.wanted = underground;
            if (track.audible()) {
                minecraft.getMusicManager().stopPlaying();
            }
            return;
        }
        if (!underground || BigCheeseMusic.playing() || RaidDeckMusic.playing()) {
            track = null;
            return;
        }
        track = new Track();
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(track);
    }

    private static boolean underground(ClientLevel level, Entity camera) {
        BlockPos pos = camera.blockPosition();
        if (pos.getY() > level.getSeaLevel() - DEPTH || level.canSeeSky(pos)) {
            return false;
        }
        Holder<Biome> biome = level.getBiome(pos);
        return biome.is(HarvestfallBiomeKeys.HARVESTFALL) || biome.is(HarvestfallBiomeKeys.HARVESTFALL_RIVER);
    }

    private static final class Track extends AbstractTickableSoundInstance {
        private boolean wanted = true;
        private float fade;

        private Track() {
            super(SoundEventRegistry.MUSIC_MINE.get(), SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.delay = 0;
            this.relative = true;
            this.attenuation = Attenuation.NONE;
            this.volume = 0.001F;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            boolean blocked = BigCheeseMusic.playing() || RaidDeckMusic.playing();
            this.fade = Mth.clamp(this.fade + (this.wanted && !blocked ? FADE : -FADE), 0.0F, 1.0F);
            if (this.fade <= 0.0F && (!this.wanted || blocked)) {
                this.stop();
                return;
            }
            this.volume = Math.max(0.001F, this.fade);
        }

        private boolean audible() {
            return this.fade > 0.0F;
        }
    }
}
