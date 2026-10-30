package net.satisfy.harvestfall.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.satisfy.harvestfall.core.block.entity.TransformerBlockEntity;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;

import java.util.HashMap;
import java.util.Map;

public class TransformerSoundInstance extends AbstractTickableSoundInstance {
    private static final Map<BlockPos, TransformerSoundInstance> PLAYING = new HashMap<>();
    private final TransformerBlockEntity transformer;

    private TransformerSoundInstance(TransformerBlockEntity transformer) {
        super(SoundEventRegistry.TRANSFORMER_RUN.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.transformer = transformer;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.42F;
        this.x = transformer.getBlockPos().getX() + 0.5;
        this.y = transformer.getBlockPos().getY() + 0.5;
        this.z = transformer.getBlockPos().getZ() + 0.5;
    }

    public static void clear() {
        PLAYING.clear();
    }

    public static void ensurePlaying(TransformerBlockEntity transformer) {
        BlockPos pos = transformer.getBlockPos().immutable();
        TransformerSoundInstance current = PLAYING.get(pos);
        if (current != null && !current.isStopped() && current.transformer == transformer) {
            return;
        }
        TransformerSoundInstance sound = new TransformerSoundInstance(transformer);
        PLAYING.put(pos, sound);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    @Override
    public void tick() {
        if (transformer.isRemoved() || !transformer.isActive()) {
            PLAYING.remove(transformer.getBlockPos(), this);
            stop();
        }
    }
}
