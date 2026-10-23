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
import net.satisfy.harvestfall.core.entity.Raider;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.world.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.surface.HarvestfallRoadLayer;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class RaiderSpawner {
    private static final double PATROL_CHANCE = 0.35D;
    private static final double AMBUSH_CHANCE = 0.5D;
    private static final int MIN_DISTANCE = 32;
    private static final int MAX_DISTANCE = 64;
    private static final int AMBUSH_MIN_DISTANCE = 24;
    private static final double CROWD_RANGE = 48.0D;
    private static final int CROWD_LIMIT = 4;
    private static final int ATTEMPTS = 16;

    private RaiderSpawner() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(RaiderSpawner::tick);
    }

    private static void tick(ServerLevel level) {
        int interval = PlatformHelper.getRaiderSpawnInterval();
        if (level.dimension() != Level.OVERWORLD || level.getDifficulty() == Difficulty.PEACEFUL || level.getGameTime() % interval != 0) {
            return;
        }
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !level.getBiome(player.blockPosition()).is(HarvestfallBiomeKeys.HARVESTFALL)) {
                continue;
            }
            if (crowded(level, player.blockPosition())) {
                continue;
            }
            RandomSource random = level.getRandom();
            if (PlatformHelper.isRaiderPatrolsEnabled() && random.nextDouble() < PATROL_CHANCE) {
                spawnPatrol(level, player, random);
            }
            if (PlatformHelper.isRaiderAmbushesEnabled() && random.nextDouble() < AMBUSH_CHANCE) {
                spawnAmbush(level, player, random);
            }
        }
    }

    private static boolean crowded(ServerLevel level, BlockPos center) {
        return level.getEntitiesOfClass(Raider.class, new AABB(center).inflate(CROWD_RANGE)).size() >= CROWD_LIMIT;
    }

    private static void spawnPatrol(ServerLevel level, ServerPlayer player, RandomSource random) {
        BlockPos origin = findRoad(level, player, random);
        if (origin == null) {
            return;
        }
        int size = 2 + random.nextInt(2);
        Raider leader = null;
        for (int i = 0; i < size; i++) {
            BlockPos pos = i == 0 ? origin : surface(level, origin.getX() + random.nextInt(5) - 2, origin.getZ() + random.nextInt(5) - 2);
            Raider raider = create(level, pos);
            if (raider == null) {
                continue;
            }
            if (leader == null) {
                leader = raider;
                raider.setPatrolLeader(true);
            } else {
                raider.setPatrolLeaderId(leader.getUUID());
            }
            level.addFreshEntityWithPassengers(raider);
        }
    }

    private static void spawnAmbush(ServerLevel level, ServerPlayer player, RandomSource random) {
        int chunkX = player.getBlockX() >> 4;
        int chunkZ = player.getBlockZ() >> 4;
        int radius = MAX_DISTANCE >> 4;
        List<HarvestfallRoadLayer.FarmGate> gates = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                gates.addAll(HarvestfallRoadLayer.farmGates((chunkX + dx) << 4, (chunkZ + dz) << 4));
            }
        }
        gates.removeIf(gate -> {
            double distance = Mth.length(gate.x() - player.getX(), gate.z() - player.getZ());
            return distance < AMBUSH_MIN_DISTANCE || distance > MAX_DISTANCE;
        });
        if (gates.isEmpty()) {
            return;
        }
        HarvestfallRoadLayer.FarmGate gate = gates.get(random.nextInt(gates.size()));
        if (!level.getEntitiesOfClass(Raider.class, new AABB(gate.x(), level.getMinBuildHeight(), gate.z(), gate.x() + 1, level.getMaxBuildHeight(), gate.z() + 1).inflate(32.0D, 0.0D, 32.0D)).isEmpty()) {
            return;
        }
        int count = 1 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            int back = 4 + random.nextInt(8);
            int side = random.nextInt(9) - 4;
            int x = gate.x() - gate.roadX() * back + gate.sideX() * side;
            int z = gate.z() - gate.roadZ() * back + gate.sideZ() * side;
            Raider raider = create(level, surface(level, x, z));
            if (raider != null) {
                raider.setHidden(true);
                raider.setYRot(random.nextFloat() * 360.0F);
                level.addFreshEntityWithPassengers(raider);
            }
        }
    }

    private static @Nullable BlockPos findRoad(ServerLevel level, ServerPlayer player, RandomSource random) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = MIN_DISTANCE + random.nextDouble() * (MAX_DISTANCE - MIN_DISTANCE);
            int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
            if (HarvestfallRoadLayer.sample(x, z).ground().isRoad()) {
                return surface(level, x, z);
            }
        }
        return null;
    }

    private static BlockPos surface(ServerLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static @Nullable Raider create(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getBiome(pos).is(HarvestfallBiomeKeys.HARVESTFALL)
                || !level.getBlockState(pos).isAir() || !level.getBlockState(pos.below()).isSolid()) {
            return null;
        }
        Raider raider = EntityTypeRegistry.RAIDER.get().create(level);
        if (raider == null) {
            return null;
        }
        raider.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
        raider.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        return raider;
    }
}
