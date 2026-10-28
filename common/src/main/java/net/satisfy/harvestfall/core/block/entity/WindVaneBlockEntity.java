package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WindVaneBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.core.world.weather.TumbleweedSpawner;

public class WindVaneBlockEntity extends BlockEntity {
    public static final int RAIN_POWER = 7;
    public static final int THUNDER_POWER = 15;
    private static final int CHECK_INTERVAL = 20;
    private static final float SHELTERED_STRENGTH = 0.15F;
    private static final String[] DIRECTIONS = {"north", "north_east", "east", "south_east", "south", "south_west", "west", "north_west"};

    private final float phase;
    private float angle = Float.NaN;
    private float previousAngle;
    private float velocity;
    private boolean sheltered;
    private int creakCooldown = 40;

    public WindVaneBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WIND_VANE.get(), pos, state);
        this.phase = (Mth.getSeed(pos) & 0xFFFFL) / 64.0F;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WindVaneBlockEntity vane) {
        if (level.getGameTime() % CHECK_INTERVAL != 0L) {
            return;
        }
        vane.sheltered = !level.canSeeSky(pos.above());
        int power = vane.sheltered ? 0 : level.isThundering() ? THUNDER_POWER : level.isRaining() ? RAIN_POWER : 0;
        if (state.getValue(WindVaneBlock.POWER) != power) {
            level.setBlock(pos, state.setValue(WindVaneBlock.POWER, power), Block.UPDATE_ALL);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, WindVaneBlockEntity vane) {
        if (Float.isNaN(vane.angle) || level.getGameTime() % CHECK_INTERVAL == 0L) {
            vane.sheltered = !level.canSeeSky(pos.above());
        }
        RandomSource random = level.getRandom();
        float strength = vane.sheltered ? SHELTERED_STRENGTH : strength(level, 1.0F);
        float time = level.getGameTime() + vane.phase;
        float gust = (Mth.sin(time * 0.031F) + 0.6F * Mth.sin(time * 0.083F + 1.7F) + 0.3F * Mth.sin(time * 0.21F + 0.4F)) / 1.9F;
        float target = targetAngle(level) + gust * (6.0F + 55.0F * strength * strength);
        if (Float.isNaN(vane.angle)) {
            vane.angle = target;
            vane.previousAngle = target;
        }
        vane.previousAngle = vane.angle;
        vane.velocity += Mth.wrapDegrees(target - vane.angle) * (0.002F + 0.012F * strength);
        if (strength > 0.8F && random.nextFloat() < 0.01F) {
            vane.velocity += (random.nextFloat() - 0.5F) * 25.0F * strength;
        }
        vane.velocity = Mth.clamp(vane.velocity * (0.92F + 0.05F * strength), -25.0F, 25.0F);
        vane.angle += vane.velocity;
        if (vane.angle > 180.0F) {
            vane.angle -= 360.0F;
            vane.previousAngle -= 360.0F;
        } else if (vane.angle < -180.0F) {
            vane.angle += 360.0F;
            vane.previousAngle += 360.0F;
        }
        if (--vane.creakCooldown > 0) {
            return;
        }
        if (random.nextFloat() < 0.004F + 0.03F * strength * strength + Math.abs(vane.velocity) * 0.004F) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D, SoundEventRegistry.WIND_VANE_CREAK.get(), SoundSource.BLOCKS, 0.2F + 0.6F * strength, 0.9F + random.nextFloat() * 0.2F, false);
            vane.creakCooldown = 160 + random.nextInt(vane.sheltered ? 600 : 40 + (int) (600.0F * (1.0F - strength)));
        }
    }

    public static float strength(Level level, float partialTick) {
        return 0.25F + 0.5F * level.getRainLevel(partialTick) + 0.25F * level.getThunderLevel(partialTick);
    }

    public static float targetAngle(Level level) {
        return 90.0F - TumbleweedSpawner.windYaw(level);
    }

    public static String windDirection(Level level) {
        return DIRECTIONS[Math.floorMod(Math.round(TumbleweedSpawner.windYaw(level) / 45.0F), DIRECTIONS.length)];
    }

    public float getAngle(float partialTick) {
        if (Float.isNaN(angle)) {
            return level == null ? 0.0F : targetAngle(level);
        }
        return Mth.lerp(partialTick, previousAngle, angle);
    }

    public boolean isSheltered() {
        return sheltered;
    }
}
