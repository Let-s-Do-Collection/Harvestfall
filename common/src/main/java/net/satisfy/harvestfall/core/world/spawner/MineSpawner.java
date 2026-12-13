package net.satisfy.harvestfall.core.world.spawner;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.block.BigRedButtonBlock;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.satisfy.harvestfall.core.world.structure.MineTracker;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;

public final class MineSpawner {
    private static final int INTERVAL = 400;
    private static final double CROWD_RANGE = 40.0D;
    private static final double MIN_DISTANCE = 10.0D;
    private static final double MAX_DISTANCE = 32.0D;
    private static final int ATTEMPTS = 24;
    private static final int BUTTON_RADIUS = 24;
    private static final int BUTTON_HEIGHT = 8;
    private static final int GUARD_RADIUS = 5;
    private static final double GUARD_CHECK_RANGE = 16.0D;
    private static final int REINFORCEMENT_SQUAD = 4;
    private static final double REINFORCEMENT_RANGE = 24.0D;
    private static final int REINFORCEMENT_MAX_NEARBY = 6;
    private static final double REINFORCEMENT_MIN_DISTANCE = 6.0D;
    private static final int NEIGHBOUR_HEIGHT = 4;
    private static final List<Supplier<? extends EntityType<? extends Mob>>> RAIDERS = List.of(
            EntityTypeRegistry.OUTLAW, EntityTypeRegistry.OUTLAW, EntityTypeRegistry.OUTLAW, EntityTypeRegistry.OUTLAW,
            EntityTypeRegistry.CINDERRAIDER,
            EntityTypeRegistry.IRONWARDEN, EntityTypeRegistry.IRONWARDEN);
    private static final Tier FLOOR_1 = new Tier(List.of(EntityTypeRegistry.CINDERRAIDER, EntityTypeRegistry.HARVESTER, EntityTypeRegistry.HARVESTER, EntityTypeRegistry.HARROWER), 1, 2, 3, 0.5F);
    private static final Tier FLOOR_2 = new Tier(RAIDERS, 2, 3, 6, 1.0F);
    private static final Map<ServerLevel, Set<BlockPos>> GUARDED = new WeakHashMap<>();

    private MineSpawner() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(MineSpawner::tick);
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % INTERVAL != 0 || level.getDifficulty() == Difficulty.PEACEFUL || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || player.isCreative()) {
                continue;
            }
            StructureStart mine = MineTracker.mineAt(level, player.blockPosition());
            if (mine == null) {
                continue;
            }
            guardButtons(level, player, mine);
            int floor = MineTracker.floorAt(level, player.blockPosition());
            Tier tier = floor == 1 ? FLOOR_1 : floor == 2 ? FLOOR_2 : null;
            if (tier == null || level.getRandom().nextFloat() >= tier.chance() || crowded(level, player.blockPosition(), tier)) {
                continue;
            }
            spawnSquad(level, mine, player, tier.min() + level.getRandom().nextInt(tier.max() - tier.min() + 1), tier.types(), floor);
        }
    }

    public static boolean summonSquad(ServerLevel level, BlockPos center, LivingEntity target) {
        StructureStart mine = MineTracker.mineAt(level, center);
        if (mine == null) {
            return false;
        }
        if (level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(REINFORCEMENT_RANGE), entity -> entity.isAlive() && HarvestBrawlStars.isRaider(entity)).size() >= REINFORCEMENT_MAX_NEARBY) {
            return true;
        }
        BlockPos origin = findNeighbourSpot(level, mine, center, target, level.getRandom());
        if (origin != null) {
            spawnSquadAt(level, origin, target, REINFORCEMENT_SQUAD, RAIDERS);
        }
        return true;
    }

    private static @Nullable BlockPos findNeighbourSpot(ServerLevel level, StructureStart mine, BlockPos center, LivingEntity target, RandomSource random) {
        BoundingBox room = null;
        for (StructurePiece piece : mine.getPieces()) {
            if (piece.getBoundingBox().isInside(center)) {
                room = piece.getBoundingBox();
                break;
            }
        }
        if (room == null) {
            return null;
        }
        BoundingBox touching = room.inflatedBy(1);
        List<BoundingBox> rooms = new ArrayList<>();
        for (StructurePiece piece : mine.getPieces()) {
            BoundingBox box = piece.getBoundingBox();
            if (box != room && box.intersects(touching) && Math.abs(box.minY() - room.minY()) <= NEIGHBOUR_HEIGHT) {
                rooms.add(box);
            }
        }
        rooms.add(room);
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BoundingBox box = rooms.get(random.nextInt(rooms.size()));
            int x = box.minX() + random.nextInt(box.getXSpan());
            int z = box.minZ() + random.nextInt(box.getZSpan());
            for (int y = box.maxY(); y > box.minY(); y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (canSpawnAt(level, pos) && pos.distToCenterSqr(target.position()) >= REINFORCEMENT_MIN_DISTANCE * REINFORCEMENT_MIN_DISTANCE) {
                    return pos;
                }
            }
        }
        return null;
    }

    private static boolean crowded(ServerLevel level, BlockPos center, Tier tier) {
        Set<EntityType<?>> types = new HashSet<>();
        tier.types().forEach(type -> types.add(type.get()));
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(CROWD_RANGE), entity -> entity.isAlive() && types.contains(entity.getType())).size() >= tier.maxNearby();
    }

    private static void spawnSquad(ServerLevel level, StructureStart mine, LivingEntity target, int size, List<Supplier<? extends EntityType<? extends Mob>>> types, int floor) {
        RandomSource random = level.getRandom();
        BlockPos origin = findSpot(level, mine, target, random, floor);
        if (origin == null) {
            return;
        }
        spawnSquadAt(level, origin, target, size, types);
    }

    private static void spawnSquadAt(ServerLevel level, BlockPos origin, LivingEntity target, int size, List<Supplier<? extends EntityType<? extends Mob>>> types) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < size; i++) {
            BlockPos pos = i == 0 ? origin : nearby(level, origin, 2, random);
            if (pos == null) {
                continue;
            }
            Mob mob = types.get(random.nextInt(types.size())).get().create(level);
            if (mob == null) {
                continue;
            }
            mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(mob)) {
                continue;
            }
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            mob.setPersistenceRequired();
            mob.setTarget(target);
            level.addFreshEntityWithPassengers(mob);
        }
    }

    private static void guardButtons(ServerLevel level, ServerPlayer player, StructureStart mine) {
        Set<BlockPos> guarded = GUARDED.computeIfAbsent(level, key -> new HashSet<>());
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-BUTTON_RADIUS, -BUTTON_HEIGHT, -BUTTON_RADIUS), origin.offset(BUTTON_RADIUS, BUTTON_HEIGHT, BUTTON_RADIUS))) {
            if (!(level.getBlockState(pos).getBlock() instanceof BigRedButtonBlock) || guarded.contains(pos) || !inside(mine, pos)) {
                continue;
            }
            BlockPos button = pos.immutable();
            guarded.add(button);
            if (!level.getEntitiesOfClass(Harrower.class, new AABB(button).inflate(GUARD_CHECK_RANGE), Harrower::isAlive).isEmpty()) {
                continue;
            }
            BlockPos spot = nearby(level, button, GUARD_RADIUS, level.getRandom());
            if (spot == null) {
                continue;
            }
            Harrower harrower = EntityTypeRegistry.HARROWER.get().create(level);
            if (harrower == null) {
                continue;
            }
            harrower.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
            harrower.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
            harrower.setPersistenceRequired();
            harrower.setHome(button);
            level.addFreshEntityWithPassengers(harrower);
        }
    }

    private static @Nullable BlockPos findSpot(ServerLevel level, StructureStart mine, LivingEntity target, RandomSource random, int floor) {
        List<StructurePiece> pieces = mine.getPieces();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BoundingBox box = pieces.get(random.nextInt(pieces.size())).getBoundingBox();
            int x = box.minX() + random.nextInt(box.getXSpan());
            int z = box.minZ() + random.nextInt(box.getZSpan());
            for (int y = box.maxY(); y > box.minY(); y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!canSpawnAt(level, pos)) {
                    continue;
                }
                double distance = Math.sqrt(pos.distToCenterSqr(target.position()));
                if (distance >= MIN_DISTANCE && distance <= MAX_DISTANCE && MineTracker.floorAt(level, pos) == floor) {
                    return pos;
                }
            }
        }
        return null;
    }

    private static @Nullable BlockPos nearby(ServerLevel level, BlockPos center, int radius, RandomSource random) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos pos = center.offset(random.nextInt(radius * 2 + 1) - radius, random.nextInt(5) - 2, random.nextInt(radius * 2 + 1) - radius);
            if (canSpawnAt(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean inside(StructureStart mine, BlockPos pos) {
        for (StructurePiece piece : mine.getPieces()) {
            if (piece.getBoundingBox().isInside(pos)) {
                return true;
            }
        }
        return false;
    }

    private static boolean canSpawnAt(ServerLevel level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                && level.getBlockState(pos.below()).isSolid() && level.getFluidState(pos).isEmpty();
    }

    private record Tier(List<Supplier<? extends EntityType<? extends Mob>>> types, int min, int max, int maxNearby, float chance) {
    }
}
