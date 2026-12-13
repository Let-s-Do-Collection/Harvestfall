package net.satisfy.harvestfall.core.world.weather;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.entity.DustDevil;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.platform.PlatformHelper;

public final class DustDevilSpawner {
    private static final int CHECK_INTERVAL = 20 * 10;
    private static final int NEARBY_RADIUS = 96;
    private static final int MIN_DISTANCE = 24;
    private static final int MAX_DISTANCE = 48;
    private static final int ATTEMPTS = 24;

    private DustDevilSpawner() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(DustDevilSpawner::tick);
    }

    private static boolean isBarren(BlockState state) {
        return state.is(ObjectRegistry.PARCHED_DIRT.get()) || state.is(ObjectRegistry.COARSE_PARCHED_DIRT.get()) || state.is(ObjectRegistry.PARCHED_LOAM.get()) || state.is(ObjectRegistry.CALICHE.get());
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % CHECK_INTERVAL != 0 || level.dimension() != Level.OVERWORLD || level.getDifficulty() == Difficulty.PEACEFUL || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || !PlatformHelper.isDustDevilsEnabled()) {
            return;
        }
        RandomSource random = level.getRandom();
        boolean storm = DustStorm.isRaging(level);
        float chance = storm ? PlatformHelper.getDustDevilStormSpawnChance() : PlatformHelper.getDustDevilSpawnChance();
        int maxNearby = storm ? PlatformHelper.getDustDevilStormMaxNearby() : level.isNight() ? PlatformHelper.getDustDevilNightMaxNearby() : PlatformHelper.getDustDevilMaxNearby();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !level.getBiome(player.blockPosition()).is(HarvestfallBiomeKeys.IS_HARVESTFALL) || random.nextFloat() >= chance) {
                continue;
            }
            if (level.getEntities(EntityTypeRegistry.DUST_DEVIL.get(), player.getBoundingBox().inflate(NEARBY_RADIUS), e -> true).size() >= maxNearby) {
                continue;
            }
            for (int i = 0; i < ATTEMPTS; i++) {
                float angle = random.nextFloat() * Mth.TWO_PI;
                int distance = MIN_DISTANCE + random.nextInt(MAX_DISTANCE - MIN_DISTANCE + 1);
                BlockPos column = BlockPos.containing(player.getX() + Mth.cos(angle) * distance, 0.0D, player.getZ() + Mth.sin(angle) * distance);
                if (!level.hasChunkAt(column)) {
                    continue;
                }
                BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
                if (!isBarren(level.getBlockState(pos.below())) || !level.getBiome(pos).is(HarvestfallBiomeKeys.IS_HARVESTFALL) || !level.noCollision(EntityTypeRegistry.DUST_DEVIL.get().getSpawnAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D))) {
                    continue;
                }
                DustDevil devil = EntityTypeRegistry.DUST_DEVIL.get().create(level);
                if (devil == null) {
                    break;
                }
                devil.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
                devil.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
                level.addFreshEntity(devil);
                break;
            }
        }
    }
}
