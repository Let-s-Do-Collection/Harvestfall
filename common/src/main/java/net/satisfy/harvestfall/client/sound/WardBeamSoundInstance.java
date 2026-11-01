package net.satisfy.harvestfall.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.core.block.entity.WardBeaconBlockEntity;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;

import java.util.HashMap;
import java.util.Map;

public class WardBeamSoundInstance extends AbstractTickableSoundInstance {
    private static final Map<BlockPos, WardBeamSoundInstance> PLAYING = new HashMap<>();
    private static final double FULL_RANGE = 12.0D;
    private static final double FADE_RANGE = 16.0D;
    private static final float MAX_VOLUME = 1.0F;
    private final WardBeaconBlockEntity beacon;

    private WardBeamSoundInstance(WardBeaconBlockEntity beacon) {
        super(SoundEventRegistry.WARD_BEACON_BEAM.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.beacon = beacon;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        this.attenuation = Attenuation.NONE;
        this.relative = false;
        this.x = beacon.getBlockPos().getX() + 0.5D;
        this.y = beacon.getBlockPos().getY() + 1.0D;
        this.z = beacon.getBlockPos().getZ() + 0.5D;
    }

    public static void clear() {
        PLAYING.clear();
    }

    public static void ensurePlaying(WardBeaconBlockEntity beacon) {
        BlockPos pos = beacon.getBlockPos().immutable();
        WardBeamSoundInstance current = PLAYING.get(pos);
        if (current != null && !current.isStopped() && current.beacon == beacon) {
            return;
        }
        if (distance(beacon) > FADE_RANGE) {
            return;
        }
        WardBeamSoundInstance sound = new WardBeamSoundInstance(beacon);
        PLAYING.put(pos, sound);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    private static double distance(WardBeaconBlockEntity beacon) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return Double.MAX_VALUE;
        }
        BlockPos pos = beacon.getBlockPos();
        double dx = player.getX() - (pos.getX() + 0.5D);
        double dz = player.getZ() - (pos.getZ() + 0.5D);
        double dy = player.getEyeY() < pos.getY() + 1.0D ? pos.getY() + 1.0D - player.getEyeY() : 0.0D;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    @Override
    public void tick() {
        double distance = distance(this.beacon);
        if (this.beacon.isRemoved() || !this.beacon.hasWaterStrand() && !this.beacon.hasPowerStrand() || distance > FADE_RANGE) {
            PLAYING.remove(this.beacon.getBlockPos(), this);
            stop();
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            this.y = Math.max(this.beacon.getBlockPos().getY() + 1.0D, player.getEyeY());
        }
        this.volume = MAX_VOLUME * (float) Mth.clamp((FADE_RANGE - distance) / (FADE_RANGE - FULL_RANGE), 0.0D, 1.0D);
    }
}
