package net.satisfy.harvestfall.core.world.spawner;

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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.entity.Harvester;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public final class HarvesterSpawner {
    private static final int INTERVAL = 400;
    private static final double SPAWN_CHANCE = 0.6D;
    private static final double REMAINS_CHANCE = 0.3D;
    private static final int MIN_DISTANCE = 24;
    private static final int MAX_DISTANCE = 56;
    private static final double LIVING_RANGE = 48.0D;
    private static final double REMAINS_RANGE = 64.0D;
    private static final int ATTEMPTS = 16;
    private static final int MAX_NEARBY = 8;

    private HarvesterSpawner() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(HarvesterSpawner::tick);
    }

    private static void tick(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % INTERVAL != 0 || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !level.getBiome(player.blockPosition()).is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
                continue;
            }
            RandomSource random = level.getRandom();
            if (PlatformHelper.isHarvestersEnabled() && level.getDifficulty() != Difficulty.PEACEFUL && random.nextDouble() < SPAWN_CHANCE
                    && level.getEntitiesOfClass(Harvester.class, new AABB(player.blockPosition()).inflate(LIVING_RANGE), harvester -> !harvester.isRemains()).size() < MAX_NEARBY) {
                BlockPos pos = findField(level, player, random);
                if (pos != null) {
                    spawn(level, pos, false);
                }
            }
            if (PlatformHelper.isHarvesterRemainsEnabled() && random.nextDouble() < REMAINS_CHANCE
                    && level.getEntitiesOfClass(Harvester.class, new AABB(player.blockPosition()).inflate(REMAINS_RANGE), Harvester::isRemains).isEmpty()) {
                BlockPos pos = findField(level, player, random);
                if (pos != null) {
                    spawn(level, pos, true);
                }
            }
        }
    }

    private static @Nullable BlockPos findField(ServerLevel level, ServerPlayer player, RandomSource random) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = MIN_DISTANCE + random.nextDouble() * (MAX_DISTANCE - MIN_DISTANCE);
            int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
            if (!Harvester.isField(x, z) || !Harvester.isField(x + 1, z) || !Harvester.isField(x, z + 1) || !Harvester.isField(x - 1, z - 1)) {
                continue;
            }
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) {
                continue;
            }
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (level.getBiome(pos).is(HarvestfallBiomeKeys.IS_HARVESTFALL) && !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) {
                return pos;
            }
        }
        return null;
    }

    private static void spawn(ServerLevel level, BlockPos pos, boolean remains) {
        Harvester harvester = EntityTypeRegistry.HARVESTER.get().create(level);
        if (harvester == null) {
            return;
        }
        float yaw = level.getRandom().nextFloat() * 360.0F;
        harvester.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        harvester.setYBodyRot(yaw);
        harvester.setYHeadRot(yaw);
        harvester.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        if (remains) {
            harvester.setRemains(true);
        }
        level.addFreshEntity(harvester);
    }
}
