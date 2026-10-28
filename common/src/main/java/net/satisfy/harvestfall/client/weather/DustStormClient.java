package net.satisfy.harvestfall.client.weather;

import dev.architectury.event.events.client.ClientTickEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.weather.DustStorm;

@Environment(EnvType.CLIENT)
public final class DustStormClient {
    private static final float FADE_SPEED = 0.01F;
    private static final float MASK_VISIBILITY = 0.45F;
    private static final int MAX_PARTICLES = 14;
    private static final double PARTICLE_RADIUS = 18.0D;

    private static float strength;
    private static float previousStrength;
    private static DustStormSoundInstance sound;

    private DustStormClient() {
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(DustStormClient::tick);
    }

    public static float strength(float partialTick) {
        return Mth.lerp(partialTick, previousStrength, strength);
    }

    public static float fogStrength(float partialTick) {
        float value = strength(partialTick);
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera instanceof LivingEntity living && DustStorm.isShielded(living)) {
            value *= MASK_VISIBILITY;
        }
        return value;
    }

    public static float windAngle(ClientLevel level) {
        return (float) (level.getGameTime() % 96000L) / 96000.0F * Mth.TWO_PI;
    }

    public static boolean isOutdoors(ClientLevel level, Entity entity) {
        return entity.getEyeY() >= level.getHeight(Heightmap.Types.MOTION_BLOCKING, entity.getBlockX(), entity.getBlockZ()) - 1;
    }

    private static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        Entity camera = minecraft.getCameraEntity();
        if (level == null || camera == null) {
            strength = 0.0F;
            previousStrength = 0.0F;
            sound = null;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        previousStrength = strength;
        float target = level.getBiome(camera.blockPosition()).is(HarvestfallBiomeKeys.IS_HARVESTFALL) ? DustStorm.strength(level, 1.0F) : 0.0F;
        strength = target > strength ? Math.min(target, strength + FADE_SPEED) : Math.max(target, strength - FADE_SPEED);
        if (strength <= 0.01F) {
            return;
        }
        spawnParticles(level, camera);
        if (sound == null || sound.isStopped()) {
            sound = new DustStormSoundInstance(level.getRandom());
            minecraft.getSoundManager().play(sound);
        }
    }

    private static void spawnParticles(ClientLevel level, Entity camera) {
        RandomSource random = level.getRandom();
        float angle = windAngle(level);
        double windX = Mth.cos(angle);
        double windZ = Mth.sin(angle);
        double speed = 0.35D + strength * 0.45D;
        int count = Mth.ceil(MAX_PARTICLES * strength);
        for (int i = 0; i < count; i++) {
            double x = camera.getX() + (random.nextDouble() * 2.0D - 1.0D) * PARTICLE_RADIUS - windX * 8.0D;
            double z = camera.getZ() + (random.nextDouble() * 2.0D - 1.0D) * PARTICLE_RADIUS - windZ * 8.0D;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            double y = Math.max(ground, camera.getY() - 4.0D) + random.nextDouble() * 7.0D;
            if (y < ground) {
                continue;
            }
            double jitter = speed * (0.7D + random.nextDouble() * 0.6D);
            level.addParticle(ParticleTypeRegistry.DUST_STORM.get(), x, y, z, windX * jitter, (random.nextDouble() - 0.4D) * 0.04D, windZ * jitter);
        }
    }
}
