package net.satisfy.harvestfall.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.satisfy.harvestfall.core.entity.ThrownRaiderTorch;

import java.util.HashMap;
import java.util.Map;

public class RaiderTorchFlightSoundInstance extends AbstractTickableSoundInstance {
    private static final Map<Integer, RaiderTorchFlightSoundInstance> PLAYING = new HashMap<>();
    private final ThrownRaiderTorch torch;

    private RaiderTorchFlightSoundInstance(ThrownRaiderTorch torch) {
        super(SoundEvents.FIRE_AMBIENT, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.torch = torch;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        this.pitch = 1.3F;
        this.x = torch.getX();
        this.y = torch.getY();
        this.z = torch.getZ();
    }

    public static void clear() {
        PLAYING.clear();
    }

    public static void ensurePlaying(ThrownRaiderTorch torch) {
        RaiderTorchFlightSoundInstance current = PLAYING.get(torch.getId());
        if (current != null && !current.isStopped() && current.torch == torch) {
            return;
        }
        RaiderTorchFlightSoundInstance sound = new RaiderTorchFlightSoundInstance(torch);
        PLAYING.put(torch.getId(), sound);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    @Override
    public void tick() {
        if (torch.isRemoved()) {
            PLAYING.remove(torch.getId(), this);
            stop();
            return;
        }
        this.x = torch.getX();
        this.y = torch.getY();
        this.z = torch.getZ();
        float speed = (float) torch.getDeltaMovement().length();
        this.volume = Math.min(1.0F, 0.25F + speed * 1.2F);
        this.pitch = 1.1F + Math.min(0.6F, speed * 0.6F);
    }
}
