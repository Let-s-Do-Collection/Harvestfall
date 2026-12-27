package net.satisfy.harvestfall.core.world.spawner;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.entity.Courier;
import net.satisfy.harvestfall.core.entity.Harvester;
import net.satisfy.harvestfall.core.entity.Ironwarden;
import net.satisfy.harvestfall.core.entity.Outlaw;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.satisfy.harvestfall.core.world.weather.DustStorm;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RaiderSpawner {
    private static final double PATROL_CHANCE = 0.3075D;
    private static final double NIGHT_PATROL_CHANCE = 0.41D;
    private static final double AMBUSH_CHANCE = 0.205D;
    private static final double HOMESTEAD_CHANCE = 0.5D;
    private static final double PROWLER_CHANCE = 0.1845D;
    private static final double NIGHT_PROWLER_CHANCE = 0.246D;
    private static final double PROWLER_RANGE = 32.0D;
    private static final int PROWLER_MAX_DISTANCE = 48;
    private static final double HOMESTEAD_RANGE = 48.0D;
    private static final double TOWN_CHANCE = 0.6D;
    private static final int TOWN_REACH = 64;
    private static final int TOWN_MAX_HARROWERS = 8;
    private static final double TOWN_ALARMIST_CHANCE = 0.25D;
    private static final int MIN_DISTANCE = 32;
    private static final int MAX_DISTANCE = 64;
    private static final int AMBUSH_MIN_DISTANCE = 24;
    private static final double CROWD_RANGE = 48.0D;
    private static final double NIGHT_SPAWN_RATE = 2.1D;
    private static final double NIGHT_CROWD_FACTOR = 1.4D;
    private static final int ATTEMPTS = 16;
    private static final int REINFORCEMENT_DELAY = 20 * 15;
    private static final int HORN_MIN_DELAY = 20 * 3;
    private static final int HORN_MAX_DELAY = 20 * 5;
    private static final double HORN_DISTANCE = 24.0D;
    private static final int REINFORCEMENT_RAIDERS = 2;
    private static final int COURIER_ESCORTS = 4;
    private static final List<Reinforcement> REINFORCEMENTS = new ArrayList<>();

    private RaiderSpawner() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(RaiderSpawner::tick);
    }

    private static void tick(ServerLevel level) {
        tickReinforcements(level);
        if (level.dimension() != Level.OVERWORLD || level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        boolean night = HarvestBrawlStars.isNight(level) || DustStorm.isRaging(level);
        int interval = Math.max(1, (int) Math.round(PlatformHelper.getRaiderSpawnInterval() / (night ? NIGHT_SPAWN_RATE : 1.0D)));
        if (level.getGameTime() % interval != 0) {
            return;
        }
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !level.getBiome(player.blockPosition()).is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
                continue;
            }
            if (crowded(level, player.blockPosition(), night)) {
                continue;
            }
            RandomSource random = level.getRandom();
            if (PlatformHelper.isRaiderPatrolsEnabled() && random.nextDouble() < (night ? NIGHT_PATROL_CHANCE : PATROL_CHANCE)) {
                spawnPatrol(level, player, random);
            }
            if (PlatformHelper.isRaiderAmbushesEnabled() && random.nextDouble() < AMBUSH_CHANCE) {
                spawnAmbush(level, player, random);
            }
            if (PlatformHelper.isRaiderProwlersEnabled() && random.nextDouble() < (night ? NIGHT_PROWLER_CHANCE : PROWLER_CHANCE)) {
                spawnProwlers(level, player, random);
            }
            if (PlatformHelper.isHarrowerSpawnsEnabled() && random.nextDouble() < HOMESTEAD_CHANCE) {
                spawnHomestead(level, player, random);
            }
            if (PlatformHelper.isHarrowerSpawnsEnabled() && random.nextDouble() < TOWN_CHANCE) {
                spawnTownsfolk(level, player, random);
            }
        }
    }

    private static boolean crowded(ServerLevel level, BlockPos center, boolean night) {
        AABB area = new AABB(center).inflate(CROWD_RANGE);
        long limit = Math.round(PlatformHelper.getRaiderMaxNearby() * (night ? NIGHT_CROWD_FACTOR : 1.0D));
        return level.getEntities((Entity) null, area, entity -> entity instanceof Outlaw || entity instanceof Cinderraider).size() >= limit;
    }

    private static void spawnPatrol(ServerLevel level, ServerPlayer player, RandomSource random) {
        BlockPos origin = findRoad(level, player, random);
        if (origin == null) {
            return;
        }
        if (random.nextDouble() < PlatformHelper.getIronwardenPatrolChance()) {
            spawnCourierEscort(level, origin, random);
            return;
        }
        int size = 2 + random.nextInt(2);
        Outlaw leader = null;
        for (int i = 0; i < size; i++) {
            BlockPos pos = i == 0 ? origin : surface(level, origin.getX() + random.nextInt(5) - 2, origin.getZ() + random.nextInt(5) - 2);
            Outlaw raider = create(level, pos);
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
        if (leader != null && random.nextDouble() < PlatformHelper.getCinderraiderChance()) {
            BlockPos pos = surface(level, origin.getX() + random.nextInt(5) - 2, origin.getZ() + random.nextInt(5) - 2);
            Cinderraider cinderraider = createCinderraider(level, pos);
            if (cinderraider != null) {
                cinderraider.setPatrolLeaderId(leader.getUUID());
                level.addFreshEntityWithPassengers(cinderraider);
            }
        }
    }

    private static void spawnCourierEscort(ServerLevel level, BlockPos origin, RandomSource random) {
        Ironwarden leader = null;
        List<UUID> escorts = new ArrayList<>();
        for (int i = 0; i < COURIER_ESCORTS; i++) {
            BlockPos spot = i == 0 ? origin : surface(level, origin.getX() + random.nextInt(7) - 3, origin.getZ() + random.nextInt(7) - 3);
            if (!canSpawnAt(level, spot)) {
                continue;
            }
            Ironwarden ironwarden = EntityTypeRegistry.IRONWARDEN.get().create(level);
            if (ironwarden == null) {
                continue;
            }
            ironwarden.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            ironwarden.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
            ironwarden.setEscort(true);
            escorts.add(ironwarden.getUUID());
            if (leader == null) {
                leader = ironwarden;
                ironwarden.setPatrolLeader(true);
            } else {
                ironwarden.setPatrolLeaderId(leader.getUUID());
            }
            level.addFreshEntityWithPassengers(ironwarden);
        }
        if (leader == null) {
            return;
        }
        BlockPos pos = surface(level, origin.getX() + random.nextInt(3) - 1, origin.getZ() + random.nextInt(3) - 1);
        if (!canSpawnAt(level, pos)) {
            pos = origin;
        }
        Courier courier = EntityTypeRegistry.COURIER.get().create(level);
        if (courier == null) {
            return;
        }
        courier.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        courier.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        courier.setEscortLeaderId(leader.getUUID());
        escorts.forEach(courier::addEscort);
        Horse horse = EntityType.HORSE.create(level);
        if (horse == null) {
            level.addFreshEntityWithPassengers(courier);
            return;
        }
        horse.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, courier.getYRot(), 0.0F);
        horse.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        Courier.equipHorse(horse);
        courier.startRiding(horse, true);
        level.addFreshEntityWithPassengers(horse);
    }

    private static List<HarvestfallRoadLayer.FarmGate> nearbyGates(ServerPlayer player) {
        int x = player.getBlockX();
        int z = player.getBlockZ();
        List<HarvestfallRoadLayer.FarmGate> gates = HarvestfallRoadLayer.farmGates(x - MAX_DISTANCE, z - MAX_DISTANCE, x + MAX_DISTANCE + 1, z + MAX_DISTANCE + 1);
        gates.removeIf(gate -> {
            double distance = Mth.length(gate.x() - player.getX(), gate.z() - player.getZ());
            return distance < AMBUSH_MIN_DISTANCE || distance > MAX_DISTANCE;
        });
        return gates;
    }

    private static void spawnHomestead(ServerLevel level, ServerPlayer player, RandomSource random) {
        List<HarvestfallRoadLayer.FarmGate> gates = nearbyGates(player);
        if (gates.isEmpty()) {
            return;
        }
        HarvestfallRoadLayer.FarmGate gate = gates.get(random.nextInt(gates.size()));
        if (!level.getEntitiesOfClass(Harrower.class, new AABB(gate.x(), level.getMinBuildHeight(), gate.z(), gate.x() + 1, level.getMaxBuildHeight(), gate.z() + 1).inflate(HOMESTEAD_RANGE, 0.0D, HOMESTEAD_RANGE)).isEmpty()) {
            return;
        }
        int count = 1 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            int back = 6 + random.nextInt(6);
            int side = random.nextInt(7) - 3;
            BlockPos pos = surface(level, gate.x() - gate.roadX() * back + gate.sideX() * side, gate.z() - gate.roadZ() * back + gate.sideZ() * side);
            if (!canSpawnAt(level, pos)) {
                continue;
            }
            Harrower harrower = EntityTypeRegistry.HARROWER.get().create(level);
            if (harrower == null) {
                continue;
            }
            harrower.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            harrower.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            level.addFreshEntityWithPassengers(harrower);
        }
    }

    private static void spawnTownsfolk(ServerLevel level, ServerPlayer player, RandomSource random) {
        List<HarvestfallRoadLayer.FarmMarker> lots = new ArrayList<>();
        int minX = (player.getBlockX() - TOWN_REACH) & ~15;
        int minZ = (player.getBlockZ() - TOWN_REACH) & ~15;
        for (int x = minX; x <= player.getBlockX() + TOWN_REACH; x += 16) {
            for (int z = minZ; z <= player.getBlockZ() + TOWN_REACH; z += 16) {
                lots.addAll(HarvestfallRoadLayer.townMarkers(x, z));
            }
        }
        lots.removeIf(lot -> Mth.length(lot.yardX() - player.getX(), lot.yardZ() - player.getZ()) < AMBUSH_MIN_DISTANCE);
        if (lots.isEmpty()) {
            return;
        }
        HarvestfallRoadLayer.FarmMarker lot = lots.get(random.nextInt(lots.size()));
        if (level.getEntitiesOfClass(Harrower.class, new AABB(lot.yardX(), level.getMinBuildHeight(), lot.yardZ(), lot.yardX() + 1, level.getMaxBuildHeight(), lot.yardZ() + 1).inflate(TOWN_REACH, 0.0D, TOWN_REACH)).size() >= TOWN_MAX_HARROWERS) {
            return;
        }
        int count = 1 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            BlockPos pos = surface(level, lot.yardX() + random.nextInt(7) - 3, lot.yardZ() + random.nextInt(7) - 3);
            if (!canSpawnAt(level, pos)) {
                continue;
            }
            Harrower harrower = EntityTypeRegistry.HARROWER.get().create(level);
            if (harrower == null) {
                continue;
            }
            harrower.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            harrower.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            harrower.setAlarmist(random.nextDouble() < TOWN_ALARMIST_CHANCE);
            level.addFreshEntityWithPassengers(harrower);
        }
    }

    public static void clear() {
        REINFORCEMENTS.clear();
    }

    public static void callReinforcements(ServerLevel level, BlockPos center, @Nullable LivingEntity target) {
        long now = level.getGameTime();
        long horn = now + Mth.nextInt(level.getRandom(), HORN_MIN_DELAY, HORN_MAX_DELAY);
        REINFORCEMENTS.add(new Reinforcement(level, center, target != null ? target.getUUID() : null, horn, now + REINFORCEMENT_DELAY));
    }

    private static void tickReinforcements(ServerLevel level) {
        if (REINFORCEMENTS.isEmpty()) {
            return;
        }
        for (Reinforcement reinforcement : REINFORCEMENTS) {
            if (reinforcement.level() == level && !reinforcement.horned && level.getGameTime() >= reinforcement.hornTime()) {
                reinforcement.horned = true;
                blowHorn(level, reinforcement.center());
            }
        }
        List<Reinforcement> due = new ArrayList<>();
        REINFORCEMENTS.removeIf(reinforcement -> {
            if (reinforcement.level() != level || level.getGameTime() < reinforcement.time()) {
                return false;
            }
            due.add(reinforcement);
            return true;
        });
        for (Reinforcement reinforcement : due) {
            LivingEntity target = reinforcement.target() != null && level.getEntity(reinforcement.target()) instanceof LivingEntity living && living.isAlive() ? living : null;
            if (target == null) {
                target = level.getNearestPlayer(reinforcement.center().getX(), reinforcement.center().getY(), reinforcement.center().getZ(), CROWD_RANGE, true);
            }
            if (target != null && !MineSpawner.summonSquad(level, reinforcement.center(), target)) {
                spawnSquad(level, reinforcement.center(), target, REINFORCEMENT_RAIDERS, true);
            }
        }
    }

    private static void blowHorn(ServerLevel level, BlockPos center) {
        double angle = level.getRandom().nextDouble() * Math.PI * 2.0D;
        double x = center.getX() + Math.cos(angle) * HORN_DISTANCE;
        double z = center.getZ() + Math.sin(angle) * HORN_DISTANCE;
        level.playSound(null, x, center.getY() + 2.0D, z, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), SoundSource.HOSTILE, 16.0F, 0.85F);
    }

    public static boolean hasEnoughHelp(ServerLevel level, BlockPos center) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(PlatformHelper.getRaiderReinforcementRange()), entity -> entity.isAlive() && HarvestBrawlStars.isRaider(entity)).size() >= PlatformHelper.getRaiderReinforcementMaxNearby();
    }

    public static void summonSquad(ServerLevel level, BlockPos center, LivingEntity target) {
        if (MineSpawner.summonSquad(level, center, target)) {
            return;
        }
        RandomSource random = level.getRandom();
        spawnSquad(level, center, target, 2 + random.nextInt(2), random.nextDouble() < PlatformHelper.getCinderraiderChance());
    }

    private static void spawnSquad(ServerLevel level, BlockPos center, LivingEntity target, int size, boolean withCinderraider) {
        if (hasEnoughHelp(level, center)) {
            return;
        }
        RandomSource random = level.getRandom();
        BlockPos origin = null;
        for (int attempt = 0; attempt < ATTEMPTS && origin == null; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 14.0D + random.nextDouble() * 8.0D;
            BlockPos pos = surface(level, Mth.floor(center.getX() + Math.cos(angle) * distance), Mth.floor(center.getZ() + Math.sin(angle) * distance));
            if (canSpawnAt(level, pos)) {
                origin = pos;
            }
        }
        if (origin == null) {
            return;
        }
        for (int i = 0; i < size; i++) {
            BlockPos pos = i == 0 ? origin : surface(level, origin.getX() + random.nextInt(5) - 2, origin.getZ() + random.nextInt(5) - 2);
            Outlaw raider = create(level, pos);
            if (raider != null) {
                raider.setTarget(target);
                level.addFreshEntityWithPassengers(raider);
            }
        }
        if (withCinderraider) {
            Cinderraider cinderraider = createCinderraider(level, surface(level, origin.getX() + random.nextInt(5) - 2, origin.getZ() + random.nextInt(5) - 2));
            if (cinderraider != null) {
                cinderraider.setTarget(target);
                level.addFreshEntityWithPassengers(cinderraider);
            }
        }
    }

    private static void spawnAmbush(ServerLevel level, ServerPlayer player, RandomSource random) {
        List<HarvestfallRoadLayer.FarmGate> gates = nearbyGates(player);
        if (gates.isEmpty()) {
            return;
        }
        HarvestfallRoadLayer.FarmGate gate = gates.get(random.nextInt(gates.size()));
        if (!level.getEntitiesOfClass(Outlaw.class, new AABB(gate.x(), level.getMinBuildHeight(), gate.z(), gate.x() + 1, level.getMaxBuildHeight(), gate.z() + 1).inflate(32.0D, 0.0D, 32.0D)).isEmpty()) {
            return;
        }
        int count = 1 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            int back = 4 + random.nextInt(8);
            int side = random.nextInt(9) - 4;
            int x = gate.x() - gate.roadX() * back + gate.sideX() * side;
            int z = gate.z() - gate.roadZ() * back + gate.sideZ() * side;
            Outlaw raider = create(level, surface(level, x, z));
            if (raider != null) {
                raider.setHidden(true);
                raider.setYRot(random.nextFloat() * 360.0F);
                level.addFreshEntityWithPassengers(raider);
            }
        }
    }

    private static void spawnProwlers(ServerLevel level, ServerPlayer player, RandomSource random) {
        BlockPos origin = findField(level, player, random);
        if (origin == null) {
            return;
        }
        if (level.getEntitiesOfClass(Outlaw.class, new AABB(origin).inflate(PROWLER_RANGE), Outlaw::isProwler).size() >= 2) {
            return;
        }
        int count = 1 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            BlockPos pos = i == 0 ? origin : surface(level, origin.getX() + random.nextInt(7) - 3, origin.getZ() + random.nextInt(7) - 3);
            if (!Harvester.isField(pos)) {
                continue;
            }
            Outlaw raider = create(level, pos);
            if (raider != null) {
                raider.setProwler(true);
                raider.setHidden(true);
                level.addFreshEntityWithPassengers(raider);
            }
        }
    }

    private static @Nullable BlockPos findField(ServerLevel level, ServerPlayer player, RandomSource random) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = AMBUSH_MIN_DISTANCE + random.nextDouble() * (PROWLER_MAX_DISTANCE - AMBUSH_MIN_DISTANCE);
            int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
            if (!Harvester.isField(x, z)) {
                continue;
            }
            BlockPos pos = surface(level, x, z);
            if (canSpawnAt(level, pos)) {
                return pos;
            }
        }
        return null;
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
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = MIN_DISTANCE + random.nextDouble() * (MAX_DISTANCE - MIN_DISTANCE);
            BlockPos pos = surface(level, Mth.floor(player.getX() + Math.cos(angle) * distance), Mth.floor(player.getZ() + Math.sin(angle) * distance));
            if (canSpawnAt(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static BlockPos surface(ServerLevel level, int x, int z) {
        if (!level.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) {
            return new BlockPos(x, level.getMinBuildHeight(), z);
        }
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static @Nullable Cinderraider createCinderraider(ServerLevel level, BlockPos pos) {
        if (!canSpawnAt(level, pos)) {
            return null;
        }
        Cinderraider cinderraider = EntityTypeRegistry.CINDERRAIDER.get().create(level);
        if (cinderraider == null) {
            return null;
        }
        cinderraider.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
        cinderraider.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        return cinderraider;
    }

    private static boolean canSpawnAt(ServerLevel level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBiome(pos).is(HarvestfallBiomeKeys.IS_HARVESTFALL)
                && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos.below()).isSolid() && !isTree(level.getBlockState(pos.below()));
    }

    private static boolean isTree(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES);
    }

    public static boolean isTreeSpawn(LevelAccessor level, double x, double y, double z, MobSpawnType type) {
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
            return false;
        }
        BlockPos below = BlockPos.containing(x, y - 0.5D, z);
        return isTree(level.getBlockState(below)) && level.getBiome(below).is(HarvestfallBiomeKeys.IS_HARVESTFALL);
    }

    private static @Nullable Outlaw create(ServerLevel level, BlockPos pos) {
        if (!canSpawnAt(level, pos)) {
            return null;
        }
        Outlaw raider = EntityTypeRegistry.OUTLAW.get().create(level);
        if (raider == null) {
            return null;
        }
        raider.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
        raider.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        return raider;
    }

    private static final class Reinforcement {
        private final ServerLevel level;
        private final BlockPos center;
        private final @Nullable UUID target;
        private final long hornTime;
        private final long time;
        private boolean horned;

        private Reinforcement(ServerLevel level, BlockPos center, @Nullable UUID target, long hornTime, long time) {
            this.level = level;
            this.center = center;
            this.target = target;
            this.hornTime = hornTime;
            this.time = time;
        }

        private ServerLevel level() {
            return this.level;
        }

        private BlockPos center() {
            return this.center;
        }

        private @Nullable UUID target() {
            return this.target;
        }

        private long hornTime() {
            return this.hornTime;
        }

        private long time() {
            return this.time;
        }
    }
}
