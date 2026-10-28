package net.satisfy.harvestfall.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.satisfy.harvestfall.core.block.entity.WindmillBearingBlockEntity;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;

import java.util.HashMap;
import java.util.Map;

public class WindmillSoundInstance extends AbstractTickableSoundInstance {
    private static final Map<BlockPos, WindmillSoundInstance> PLAYING = new HashMap<>();
    private final WindmillBearingBlockEntity bearing;

    private WindmillSoundInstance(WindmillBearingBlockEntity bearing) {
        super(SoundEventRegistry.WINDMILL_RUN.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.bearing = bearing;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.75F;
        this.x = bearing.getBlockPos().getX() + 0.5;
        this.y = bearing.getBlockPos().getY() + 0.5;
        this.z = bearing.getBlockPos().getZ() + 0.5;
    }

    public static void clear() {
        PLAYING.clear();
    }

    public static void ensurePlaying(WindmillBearingBlockEntity bearing) {
        BlockPos pos = bearing.getBlockPos().immutable();
        WindmillSoundInstance current = PLAYING.get(pos);
        if (current != null && !current.isStopped() && current.bearing == bearing) {
            return;
        }
        WindmillSoundInstance sound = new WindmillSoundInstance(bearing);
        PLAYING.put(pos, sound);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    @Override
    public void tick() {
        if (bearing.isRemoved() || !bearing.isRunning()) {
            PLAYING.remove(bearing.getBlockPos(), this);
            stop();
            return;
        }
        float speed = bearing.getSpeed();
        this.volume = 0.22F + 0.53F * Math.min(1.0F, speed / 3.0F);
        this.pitch = 0.8F + 0.3F * Math.min(1.0F, speed / 6.0F);
    }
}
