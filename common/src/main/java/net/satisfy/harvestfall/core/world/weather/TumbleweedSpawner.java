package net.satisfy.harvestfall.core.world.weather;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.entity.Tumbleweed;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;

public final class TumbleweedSpawner {
    private static final int CHECK_INTERVAL = 100;
    private static final float CHANCE = 0.05F;
    private static final float STORM_CHANCE = 0.15F;
    private static final int MAX_NEARBY = 1;
    private static final int NEARBY_RADIUS = 48;
    private static final int MIN_DISTANCE = 24;
    private static final int MAX_DISTANCE = 40;

    private TumbleweedSpawner() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(TumbleweedSpawner::tick);
    }

    public static float windYaw(Level level) {
        long day = level.getDayTime() / 24000L;
        float base = Mth.wrapDegrees((float) ((day * 137L) % 360L));
        return base + Mth.sin(level.getDayTime() / 3000.0F) * 25.0F;
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % CHECK_INTERVAL != 0 || level.dimension() != Level.OVERWORLD) {
            return;
        }
        RandomSource random = level.getRandom();
        float yaw = windYaw(level);
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !level.getBiome(player.blockPosition()).is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
                continue;
            }
            boolean storm = DustStorm.isRaging(level);
            if (random.nextFloat() >= (storm ? STORM_CHANCE : CHANCE)) {
                continue;
            }
            if (level.getEntities(EntityTypeRegistry.TUMBLEWEED.get(), player.getBoundingBox().inflate(NEARBY_RADIUS), e -> true).size() >= MAX_NEARBY) {
                continue;
            }
            float rad = yaw * Mth.DEG_TO_RAD;
            double windX = -Mth.sin(rad);
            double windZ = Mth.cos(rad);
            int distance = MIN_DISTANCE + random.nextInt(MAX_DISTANCE - MIN_DISTANCE + 1);
            double side = (random.nextDouble() - 0.5D) * 32.0D;
            int x = Mth.floor(player.getX() - windX * distance - windZ * side);
            int z = Mth.floor(player.getZ() - windZ * distance + windX * side);
            BlockPos column = new BlockPos(x, 0, z);
            if (!level.hasChunkAt(column)) {
                continue;
            }
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (!level.getBiome(pos).is(HarvestfallBiomeKeys.IS_HARVESTFALL) || !level.getFluidState(pos.below()).isEmpty() || !level.canSeeSky(pos)) {
                continue;
            }
            Tumbleweed tumbleweed = EntityTypeRegistry.TUMBLEWEED.get().create(level);
            if (tumbleweed == null) {
                continue;
            }
            tumbleweed.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            tumbleweed.setWind(yaw, (storm ? 0.26F : 0.14F) + random.nextFloat() * 0.06F);
            level.addFreshEntity(tumbleweed);
        }
    }
}
