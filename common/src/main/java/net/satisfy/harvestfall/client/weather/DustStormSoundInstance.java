package net.satisfy.harvestfall.client.weather;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;

@Environment(EnvType.CLIENT)
public class DustStormSoundInstance extends AbstractTickableSoundInstance {
    private static final float INDOOR_VOLUME = 0.3F;

    private float shelter = 1.0F;

    public DustStormSoundInstance(RandomSource random) {
        super(SoundEventRegistry.AMBIENT_DUST_STORM.get(), SoundSource.WEATHER, random);
        this.looping = true;
        this.delay = 0;
        this.relative = true;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.volume = 0.01F;
    }

    @Override
    public void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Entity camera = minecraft.getCameraEntity();
        float strength = DustStormClient.strength(1.0F);
        if (level == null || camera == null || strength <= 0.01F) {
            this.stop();
            return;
        }
        float targetShelter = DustStormClient.isOutdoors(level, camera) ? 1.0F : INDOOR_VOLUME;
        this.shelter = Mth.lerp(0.1F, this.shelter, targetShelter);
        float gust = 0.85F + 0.15F * Mth.sin(level.getGameTime() * 0.05F);
        this.volume = Mth.clamp(strength * this.shelter * gust, 0.0F, 1.0F);
        this.pitch = 0.75F + strength * 0.2F;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
