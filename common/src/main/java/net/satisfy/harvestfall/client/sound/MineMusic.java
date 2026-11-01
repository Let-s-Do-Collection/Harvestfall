package net.satisfy.harvestfall.client.sound;

import dev.architectury.event.events.client.ClientTickEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.core.network.MineSyncPayload;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class MineMusic {
    private static final float FADE = 1.0F / 60.0F;
    private static final int START_GRACE = 40;
    private static @Nullable Track track;
    private static boolean inside;
    private static final long TITLE_COOLDOWN = 6000L;
    private static long lastTitle = -TITLE_COOLDOWN;

    private MineMusic() {
    }

    public static boolean playing() {
        return track != null && !track.isStopped();
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(MineMusic::tick);
    }

    public static void handle(MineSyncPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (payload.inside() && !inside && minecraft.level != null && minecraft.level.getGameTime() - lastTitle > TITLE_COOLDOWN) {
            lastTitle = minecraft.level.getGameTime();
            minecraft.gui.setTimes(10, 50, 20);
            minecraft.gui.setSubtitle(Component.translatable("structure.harvestfall.the_hollow_seam"));
            minecraft.gui.setTitle(Component.empty());
        }
        inside = payload.inside();
    }

    private static void tick(Minecraft minecraft) {
        if (minecraft.level == null || minecraft.getCameraEntity() == null) {
            track = null;
            inside = false;
            return;
        }
        boolean wanted = inside;
        if (track != null && !track.isStopped() && !minecraft.getSoundManager().isActive(track) && ++track.silentTicks > START_GRACE) {
            minecraft.getSoundManager().stop(track);
            track = null;
        }
        if (track != null && !track.isStopped()) {
            track.wanted = wanted;
            if (track.audible()) {
                minecraft.getMusicManager().stopPlaying();
            }
            return;
        }
        if (!wanted || BigCheeseMusic.playing() || RaidDeckMusic.playing()) {
            track = null;
            return;
        }
        track = new Track();
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(track);
    }

    private static final class Track extends AbstractTickableSoundInstance {
        private boolean wanted = true;
        private int silentTicks;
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
