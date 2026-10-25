package net.satisfy.harvestfall.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public final class OccludedSounds {
    private static final double[] SIGHT_HEIGHTS = {0.3D, 1.4D, 2.5D};
    private static final float MUFFLED_VOLUME = 0.2F;
    private static final float MUFFLED_PITCH = 0.8F;
    private static final int CROWD_VOICES = 3;
    private static final int CROWD_SPREAD = 6;

    private OccludedSounds() {
    }

    public static boolean canSee(ClientLevel level, Entity camera, Vec3 base) {
        Vec3 eye = camera.getEyePosition();
        for (double height : SIGHT_HEIGHTS) {
            Vec3 target = base.add(0.0D, height, 0.0D);
            if (level.clip(new ClipContext(eye, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, camera)).getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }

    public static void play(Entity source, SoundEvent sound, SoundSource category, float volume, float pitch) {
        play(source, sound, category, volume, pitch, 0);
    }

    public static void cheer(Entity source, float volume) {
        RandomSource random = source.getRandom();
        play(source, SoundEvents.PILLAGER_CELEBRATE, source.getSoundSource(), volume, 0.9F + random.nextFloat() * 0.3F, 0);
        for (int i = 1; i < CROWD_VOICES; i++) {
            SoundEvent voice = random.nextBoolean() ? SoundEvents.VINDICATOR_CELEBRATE : SoundEvents.PILLAGER_CELEBRATE;
            play(source, voice, source.getSoundSource(), volume * 0.7F, 0.75F + random.nextFloat() * 0.5F, 2 + random.nextInt(CROWD_SPREAD));
        }
    }

    private static void play(Entity source, SoundEvent sound, SoundSource category, float volume, float pitch, int delay) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity camera = minecraft.getCameraEntity();
        if (minecraft.level == null || camera == null || source.isSilent()) {
            return;
        }
        boolean open = canSee(minecraft.level, camera, source.position());
        float finalVolume = open ? volume : volume * MUFFLED_VOLUME;
        float finalPitch = open ? pitch : pitch * MUFFLED_PITCH;
        SimpleSoundInstance instance = new SimpleSoundInstance(sound, category, finalVolume, finalPitch, SoundInstance.createUnseededRandom(), source.getX(), source.getY(), source.getZ());
        if (delay > 0) {
            minecraft.getSoundManager().playDelayed(instance, delay);
        } else {
            minecraft.getSoundManager().play(instance);
        }
    }
}
