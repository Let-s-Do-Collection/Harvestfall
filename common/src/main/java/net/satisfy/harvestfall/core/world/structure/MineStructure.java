package net.satisfy.harvestfall.core.world.structure;

import com.mojang.serialization.MapCodec;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;
import net.satisfy.harvestfall.core.world.biome.RegionSlots;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import net.satisfy.harvestfall.Harvestfall;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.Set;

public class MineStructure extends Structure {
    public static final MapCodec<MineStructure> CODEC = simpleCodec(MineStructure::new);

    private static final BlockPos FARMHOUSE_CENTER = new BlockPos(10, 0, 10);
    private static final BlockPos SMALL_SILO_CENTER = new BlockPos(3, 0, 3);
    private static final double SMALL_TOWN_MARGIN = 64.0D;
    private static final double SMALL_MIN_EDGE = 24.0D;
    private static final int SMALL_REACH = 4;
    private static final int SMALL_WINDMILL_DISTANCE = 48;
    private static final int SMALL_SPACING = 96;
    private static final int SMALL_MIN_COUNT = 1;
    private static final int SMALL_MAX_COUNT = 2;
    private static final long SMALL_SALT = 0x7A3D5C1E9B2F4A68L;
    private static final int ENTRANCE_DEPTH = 15;
    private static final int MIN_DEPTH_BELOW = 58;
    private static final int MAX_DISTANCE = 116;
    private static final int MAX_ATTEMPTS = 12000;
    private static final int BRANCH_DEPTH = 3;

    private static final String ENTRANCE_POOL = "harvestfall:mine/entrance";
    private static final String L1_START = "harvestfall:mine/level_1/start";
    private static final String L1_CORRIDORS = "harvestfall:mine/level_1/corridors";
    private static final String L1_SIDE_ROOMS = "harvestfall:mine/level_1/side_rooms";
    private static final String L2_CORRIDORS = "harvestfall:mine/level_2/corridors";
    private static final String L2_SIDE_ROOMS = "harvestfall:mine/level_2/side_rooms";
    private static final String STEAM_ROOM = "harvestfall:mine/steam_room";
    private static final String L3_FLOOR = "harvestfall:mine/level_3/floor";
    private static final String L3_SIDE_ROOMS = "harvestfall:mine/level_3/side_rooms";
    private static final String L3_CHECKROOM = "harvestfall:mine/level_3/checkroom";
    private static final String BOSS_ROOM = "harvestfall:hoedown_showdown";
    private static final String FARMHOUSE_SILO = "harvestfall:mine/farmhouse_silo";
    private static final String SMALL_ENTRANCE_POOL = "harvestfall:small_mine/entrance";

    private static final StructurePoolElement FARMHOUSE = element("farmhouse");
    private static final List<StructurePoolElement> ENTRANCE = elements("mine_entrance");
    private static final List<StructurePoolElement> SILO = elements("farmhouse_silo");
    private static final StructurePoolElement SMALL_SILO = element("small_mine_silo");
    private static final List<StructurePoolElement> SMALL_ENTRANCE = elements("small_mine_entrance");
    private static final List<StructurePoolElement> L1_STRAIGHT = elements("level_1/level_1_corridor_0", "level_1/level_1_corridor_1", "level_1/level_1_corridor_2", "level_1/level_1_cave_in");
    private static final List<StructurePoolElement> L1_CORNERS = elements("level_1/level_1_corner_0", "level_1/level_1_corner_1");
    private static final List<StructurePoolElement> L1_TURN = concat(L1_CORNERS, elements("level_1/cross_connector_level1"));
    private static final StructurePoolElement L1_DEAD_END = element("level_1/level_1_corridor_dead_end");
    private static final StructurePoolElement L1_DEAD_END_ORE = element("level_1/level_1_dead_end_ore");
    private static final StructurePoolElement L1_DEAD_END_RICH = element("level_1/level_1_dead_end_rich");
    private static final StructurePoolElement L1_SILO_END = element("level_1/level_1_silo_end");
    private static final List<StructurePoolElement> L1_DEAD_ENDS = List.of(L1_DEAD_END, L1_DEAD_END_ORE, L1_DEAD_END_RICH, L1_SILO_END);
    private static final List<StructurePoolElement> L1_STAIRS = elements("level_1/level_1_staircase");
    private static final List<StructurePoolElement> L1_BRANCH = concat(L1_STRAIGHT, L1_CORNERS, L1_DEAD_ENDS, L1_STAIRS);
    private static final List<StructurePoolElement> L1_BRANCH_TURN = concat(L1_CORNERS, L1_DEAD_ENDS, L1_STAIRS);
    private static final List<StructurePoolElement> L1_SMALL_DEAD_ENDS = List.of(L1_DEAD_END, L1_DEAD_END_ORE, L1_DEAD_END_RICH);
    private static final List<StructurePoolElement> L1_SMALL_BRANCH = concat(L1_STRAIGHT, L1_CORNERS, L1_SMALL_DEAD_ENDS, L1_STAIRS);
    private static final List<StructurePoolElement> L1_SMALL_BRANCH_TURN = concat(L1_CORNERS, L1_SMALL_DEAD_ENDS, L1_STAIRS);
    private static final List<StructurePoolElement> L1_END = List.of(L1_DEAD_END, L1_DEAD_END, L1_DEAD_END_ORE, L1_DEAD_END_ORE, L1_DEAD_END_RICH, L1_SILO_END, L1_SILO_END);
    private static final List<StructurePoolElement> L1_CAP = elements("level_1/level_1_cap");
    private static final List<StructurePoolElement> L2_CAP = elements("level_2/level_2_cap");
    private static final List<StructurePoolElement> L1_TO_L2 = elements("level_1/level_1_to_2_connector");
    private static final List<StructurePoolElement> L1_ROOMS = elements("level_1/level_1_sideroom0", "level_1/level_1_sideroom1", "level_1/level_1_sideroom2", "level_1/level_1_sideroom3");
    private static final List<StructurePoolElement> L2_STRAIGHT = elements("level_2/level_2_corridor_0", "level_2/level_2_corridor_1", "level_2/steam_parkour");
    private static final List<StructurePoolElement> L2_TURN = elements("level_2/level_2_corner");
    private static final List<StructurePoolElement> L2_STAIRS = elements("level_2/level_2_staircase");
    private static final Set<StructurePoolElement> STRAIGHTS = Set.copyOf(concat(L1_STRAIGHT, L2_STRAIGHT));
    private static final int MAX_STRAIGHTS = 2;
    private static final List<StructurePoolElement> L2_TO_STEAM = elements("level_2/level_2_steam_room_connector");
    private static final List<StructurePoolElement> L2_ROOMS = elements("level_2/level_2_sideroom0", "level_2/level_2_sideroom1", "level_2/level_2_sideroom2", "level_2/level_2_sideroom3", "level_2/level_2_sideroom4");
    private static final List<StructurePoolElement> STEAM = elements("steam_room");
    private static final List<StructurePoolElement> L3_FLOORS = elements("level_3/level3floor");
    private static final List<StructurePoolElement> L3_CROSSING = elements("level_3/level3floor_connector");
    private static final List<StructurePoolElement> L3_RAPPEL = elements("level_3/rappel_room");
    private static final List<StructurePoolElement> L3_MIDDLE = concat(L3_FLOORS, L3_CROSSING);
    private static final List<StructurePoolElement> L3_ROOMS = elements("level_3/lvl3sideroom0", "level_3/lvl3sideroom1", "level_3/lvl3sideroom2");
    private static final List<StructurePoolElement> CHECKROOM = elements("level_3/checkroom");
    private static final List<StructurePoolElement> BOSS = elements("hoedown_showdown");

    private static final Map<String, List<StructurePoolElement>> ROOMS = Map.of(FARMHOUSE_SILO, SILO, L1_SIDE_ROOMS, L1_ROOMS, L2_SIDE_ROOMS, L2_ROOMS, L3_SIDE_ROOMS, L3_ROOMS);

    public MineStructure(StructureSettings settings) {
        super(settings);
    }

    private static StructurePoolElement element(String path) {
        List<StructureProcessor> processors = new ArrayList<>();
        processors.add(SpotlightAimProcessor.INSTANCE);
        for (int level = 1; level <= 2; level++) {
            if (path.startsWith("level_" + level + "/")) {
                processors.add(new MineLevelProcessor(ResourceKey.create(Registries.PROCESSOR_LIST, Harvestfall.identifier("mine_level_" + level))));
            }
        }
        if (path.equals("mine_entrance") || path.equals("small_mine_entrance")) {
            processors.add(new MineLevelProcessor(ResourceKey.create(Registries.PROCESSOR_LIST, Harvestfall.identifier("mine_level_1"))));
        }
        if (path.equals("small_mine_silo")) {
            processors.add(KeepGroundProcessor.INSTANCE);
        }
        return StructurePoolElement.single("harvestfall:mine/" + path, Holder.direct(new StructureProcessorList(List.copyOf(processors)))).apply(StructureTemplatePool.Projection.RIGID);
    }

    @SafeVarargs
    private static List<StructurePoolElement> concat(List<StructurePoolElement>... lists) {
        List<StructurePoolElement> list = new ArrayList<>();
        for (List<StructurePoolElement> part : lists) {
            list.addAll(part);
        }
        return List.copyOf(list);
    }

    private static List<StructurePoolElement> elements(String... paths) {
        List<StructurePoolElement> list = new ArrayList<>();
        for (String path : paths) {
            list.add(element(path));
        }
        return List.copyOf(list);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        RandomSource random = context.random();
        HarvestfallRoadLayer.FarmMarker marker = Stream.concat(HarvestfallRoadLayer.farmMarkers(context.chunkPos().getMinBlockX(), context.chunkPos().getMinBlockZ()).stream(), HarvestfallRoadLayer.townMarkers(context.chunkPos().getMinBlockX(), context.chunkPos().getMinBlockZ()).stream()).filter(candidate -> candidate.type() == HarvestfallRoadLayer.BranchType.MINE).findFirst().orElse(null);
        if (marker != null) {
            return generate(context, facing(marker), marker.x(), marker.z(), false);
        }
        int chunkX = context.chunkPos().getMinBlockX();
        int chunkZ = context.chunkPos().getMinBlockZ();
        for (BlockPos slot : RegionSlots.slots(chunkX + 8, chunkZ + 8, SMALL_SALT, SMALL_MIN_COUNT, SMALL_MAX_COUNT, SMALL_SPACING, MineStructure::smallMineSite)) {
            if (RegionSlots.inChunk(slot, chunkX, chunkZ)) {
                return generate(context, Rotation.getRandom(random), slot.getX(), slot.getZ(), true);
            }
        }
        return Optional.empty();
    }

    private static boolean smallMineSite(int x, int z) {
        if (HarvestfallRegions.edgeDistance(x, z) < SMALL_MIN_EDGE || HarvestfallRoadLayer.inTown(x, z, SMALL_TOWN_MARGIN)) {
            return false;
        }
        for (int offsetX = -SMALL_REACH; offsetX <= SMALL_REACH; offsetX += SMALL_REACH) {
            for (int offsetZ = -SMALL_REACH; offsetZ <= SMALL_REACH; offsetZ += SMALL_REACH) {
                if (!HarvestfallRoadLayer.sample(x + offsetX, z + offsetZ).ground().isField()) {
                    return false;
                }
            }
        }
        for (int chunkX = (x - SMALL_WINDMILL_DISTANCE) & ~15; chunkX <= x + SMALL_WINDMILL_DISTANCE; chunkX += 16) {
            for (int chunkZ = (z - SMALL_WINDMILL_DISTANCE) & ~15; chunkZ <= z + SMALL_WINDMILL_DISTANCE; chunkZ += 16) {
                for (HarvestfallRoadLayer.FarmMarker marker : HarvestfallRoadLayer.farmMarkers(chunkX, chunkZ)) {
                    if (marker.type() == HarvestfallRoadLayer.BranchType.WINDMILL && Math.abs(marker.x() - x) <= SMALL_WINDMILL_DISTANCE && Math.abs(marker.z() - z) <= SMALL_WINDMILL_DISTANCE) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private Optional<GenerationStub> generate(GenerationContext context, Rotation rotation, int markerX, int markerZ, boolean small) {
        BlockPos center = (small ? SMALL_SILO_CENTER : FARMHOUSE_CENTER).rotate(rotation);
        int x = markerX - center.getX();
        int z = markerZ - center.getZ();
        int y = context.chunkGenerator().getBaseHeight(markerX, markerZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState()) - 1;
        y = Math.max(y, context.heightAccessor().getMinBuildHeight() + MIN_DEPTH_BELOW + ENTRANCE_DEPTH);
        Builder builder = new Builder(context.structureTemplateManager(), context.random(), rotation, new BlockPos(x, y, z), context.heightAccessor().getMinBuildHeight(), small);
        if (!builder.build()) {
            return Optional.empty();
        }
        return Optional.of(new GenerationStub(builder.origin, pieces -> {
            builder.placed.forEach(placed -> pieces.addPiece(placed.piece));
            MineFootprints.record(context.chunkPos(), builder.placed.stream().map(placed -> placed.piece.getBoundingBox()).toList());
        }));
    }

    private static Rotation facing(HarvestfallRoadLayer.FarmMarker marker) {
        int dx = marker.yardX() - marker.x();
        int dz = marker.yardZ() - marker.z();
        if (Math.abs(dz) >= Math.abs(dx)) {
            return dz >= 0 ? Rotation.NONE : Rotation.CLOCKWISE_180;
        }
        return dx >= 0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
    }

    @Override
    public StructureType<?> type() {
        return FeatureTypeRegistry.MINE.get();
    }

    private record Step(String pool, List<StructurePoolElement> elements) {
    }

    private static final class Placed {
        private final PoolElementStructurePiece piece;
        private final List<StructureTemplate.StructureBlockInfo> jigsaws;
        private final Set<BlockPos> used = new HashSet<>();
        private final int depth;
        private int straights;

        private Placed(PoolElementStructurePiece piece, List<StructureTemplate.StructureBlockInfo> jigsaws, int depth) {
            this.piece = piece;
            this.jigsaws = jigsaws;
            this.depth = depth;
        }
    }

    private static final class Builder {
        private final StructureTemplateManager manager;
        private final RandomSource random;
        private final Rotation rotation;
        private final BlockPos origin;
        private final int minY;
        private final boolean small;
        private final List<Placed> placed = new ArrayList<>();
        private int attempts;

        private Builder(StructureTemplateManager manager, RandomSource random, Rotation rotation, BlockPos origin, int minY, boolean small) {
            this.manager = manager;
            this.random = random;
            this.rotation = rotation;
            this.origin = origin;
            this.minY = minY;
            this.small = small;
        }

        private boolean build() {
            StructurePoolElement top = small ? SMALL_SILO : FARMHOUSE;
            BoundingBox box = top.getBoundingBox(manager, origin, rotation);
            placed.add(create(top, origin, rotation, box, 0));
            if (!extend(placed.getFirst(), small ? smallPath() : path(), 0)) {
                return false;
            }
            fillBranches();
            return true;
        }

        private List<Step> smallPath() {
            List<Step> steps = new ArrayList<>();
            steps.add(new Step(SMALL_ENTRANCE_POOL, SMALL_ENTRANCE));
            steps.add(new Step(L1_START, L1_STRAIGHT));
            corridors(steps, L1_CORRIDORS, L1_STRAIGHT, L1_TURN, 2 + random.nextInt(2), 1);
            steps.add(new Step(L1_CORRIDORS, L1_STAIRS));
            corridors(steps, L1_CORRIDORS, L1_STRAIGHT, L1_TURN, 1 + random.nextInt(2), 0);
            steps.add(new Step(L1_CORRIDORS, L1_SMALL_DEAD_ENDS));
            return steps;
        }

        private List<Step> path() {
            List<Step> steps = new ArrayList<>();
            steps.add(new Step(ENTRANCE_POOL, ENTRANCE));
            steps.add(new Step(L1_START, L1_STRAIGHT));
            int streak = corridors(steps, L1_CORRIDORS, L1_STRAIGHT, L1_TURN, 2 + random.nextInt(2), 1);
            steps.add(new Step(L1_CORRIDORS, L1_STAIRS));
            corridors(steps, L1_CORRIDORS, L1_STRAIGHT, L1_TURN, 2 + random.nextInt(2), 0);
            steps.add(new Step(L1_CORRIDORS, L1_STAIRS));
            streak = corridors(steps, L1_CORRIDORS, L1_STRAIGHT, L1_TURN, 2 + random.nextInt(3), 0);
            if (streak >= MAX_STRAIGHTS) {
                steps.add(new Step(L1_CORRIDORS, L1_TURN));
            }
            steps.add(new Step(L1_CORRIDORS, L1_STRAIGHT));
            steps.add(new Step(L1_CORRIDORS, L1_TO_L2));
            corridors(steps, L2_CORRIDORS, L2_STRAIGHT, L2_TURN, 2 + random.nextInt(2), 0);
            steps.add(new Step(L2_CORRIDORS, L2_STAIRS));
            corridors(steps, L2_CORRIDORS, L2_STRAIGHT, L2_TURN, 2 + random.nextInt(2), 0);
            steps.add(new Step(L2_CORRIDORS, L2_TO_STEAM));
            steps.add(new Step(STEAM_ROOM, STEAM));
            steps.add(new Step(L3_FLOOR, L3_FLOORS));
            steps.add(new Step(L3_CHECKROOM, L3_CROSSING));
            for (int i = 1 + random.nextInt(2); i > 0; i--) {
                steps.add(new Step(L3_CHECKROOM, L3_MIDDLE));
            }
            steps.add(new Step(L3_CHECKROOM, L3_RAPPEL));
            steps.add(new Step(L3_CHECKROOM, CHECKROOM));
            steps.add(new Step(BOSS_ROOM, BOSS));
            return steps;
        }

        private int corridors(List<Step> steps, String pool, List<StructurePoolElement> straight, List<StructurePoolElement> turn, int count, int streak) {
            for (int i = 0; i < count; i++) {
                if (streak < MAX_STRAIGHTS && random.nextBoolean()) {
                    steps.add(new Step(pool, straight));
                    streak++;
                } else {
                    steps.add(new Step(pool, turn));
                    streak = 0;
                }
            }
            return streak;
        }

        private boolean extend(Placed parent, List<Step> steps, int index) {
            if (index == steps.size()) {
                return true;
            }
            Step step = steps.get(index);
            for (StructureTemplate.StructureBlockInfo exit : openJigsaws(parent, step.pool)) {
                List<StructurePoolElement> candidates = new ArrayList<>(step.elements);
                Util.shuffle(candidates, random);
                for (StructurePoolElement candidate : candidates) {
                    for (Rotation rotation : Rotation.getShuffled(random)) {
                        for (StructureTemplate.StructureBlockInfo entry : candidate.getShuffledJigsawBlocks(manager, BlockPos.ZERO, rotation, random)) {
                            if (++attempts > MAX_ATTEMPTS) {
                                return false;
                            }
                            Placed child = attach(parent, exit, candidate, rotation, entry, 0);
                            if (child == null) {
                                continue;
                            }
                            if (extend(child, steps, index + 1)) {
                                return true;
                            }
                            detach(parent, exit, child);
                        }
                    }
                }
            }
            return false;
        }

        private void fillBranches() {
            Deque<Placed> queue = new ArrayDeque<>(placed);
            while (!queue.isEmpty()) {
                Placed parent = queue.poll();
                for (StructureTemplate.StructureBlockInfo exit : List.copyOf(parent.jigsaws)) {
                    if (parent.used.contains(exit.pos())) {
                        continue;
                    }
                    String pool = exit.nbt() == null ? "" : exit.nbt().getString("pool");
                    List<StructurePoolElement> options = branchOptions(pool, parent.depth, parent.straights);
                    Placed child = options.isEmpty() ? null : tryAny(parent, exit, options, pool.equals(L1_CORRIDORS) ? parent.depth + 1 : parent.depth);
                    if (child != null) {
                        queue.add(child);
                    } else {
                        cap(parent, exit, pool);
                    }
                }
            }
        }

        private void cap(Placed parent, StructureTemplate.StructureBlockInfo exit, String pool) {
            List<StructurePoolElement> caps = pool.equals(L1_CORRIDORS) ? L1_CAP : pool.equals(L2_CORRIDORS) ? L2_CAP : List.of();
            for (StructurePoolElement candidate : caps) {
                for (Rotation rotation : Rotation.values()) {
                    for (StructureTemplate.StructureBlockInfo entry : candidate.getShuffledJigsawBlocks(manager, BlockPos.ZERO, rotation, random)) {
                        if (!JigsawBlock.canAttach(exit, entry) || !sameKind(exit, entry)) {
                            continue;
                        }
                        BlockPos target = exit.pos().relative(JigsawBlock.getFrontFacing(exit.state()));
                        BlockPos position = target.subtract(entry.pos());
                        BoundingBox box = candidate.getBoundingBox(manager, position, rotation);
                        if (placed.stream().anyMatch(other -> other != parent && inner(other.piece.getBoundingBox()) != null && inner(other.piece.getBoundingBox()).intersects(box))) {
                            return;
                        }
                        Placed child = create(candidate, position, rotation, box, parent.depth);
                        child.used.add(target);
                        parent.used.add(exit.pos());
                        placed.add(child);
                        return;
                    }
                }
            }
        }

        private List<StructurePoolElement> branchOptions(String pool, int depth, int straights) {
            if (pool.equals(L1_CORRIDORS) && small) {
                return depth >= BRANCH_DEPTH ? L1_SMALL_DEAD_ENDS : straights >= MAX_STRAIGHTS ? L1_SMALL_BRANCH_TURN : L1_SMALL_BRANCH;
            }
            if (pool.equals(L1_CORRIDORS)) {
                return depth >= BRANCH_DEPTH ? L1_END : straights >= MAX_STRAIGHTS ? L1_BRANCH_TURN : L1_BRANCH;
            }
            return ROOMS.getOrDefault(pool, List.of());
        }

        private Placed tryAny(Placed parent, StructureTemplate.StructureBlockInfo exit, List<StructurePoolElement> options, int depth) {
            List<StructurePoolElement> candidates = new ArrayList<>(options);
            Util.shuffle(candidates, random);
            for (StructurePoolElement candidate : candidates) {
                for (Rotation rotation : Rotation.getShuffled(random)) {
                    for (StructureTemplate.StructureBlockInfo entry : candidate.getShuffledJigsawBlocks(manager, BlockPos.ZERO, rotation, random)) {
                        Placed child = attach(parent, exit, candidate, rotation, entry, depth);
                        if (child != null) {
                            return child;
                        }
                    }
                }
            }
            return null;
        }

        private List<StructureTemplate.StructureBlockInfo> openJigsaws(Placed parent, String pool) {
            List<StructureTemplate.StructureBlockInfo> open = new ArrayList<>();
            for (StructureTemplate.StructureBlockInfo jigsaw : parent.jigsaws) {
                if (!parent.used.contains(jigsaw.pos()) && jigsaw.nbt() != null && jigsaw.nbt().getString("pool").equals(pool)) {
                    open.add(jigsaw);
                }
            }
            return open;
        }

        private Placed attach(Placed parent, StructureTemplate.StructureBlockInfo exit, StructurePoolElement candidate, Rotation rotation, StructureTemplate.StructureBlockInfo entry, int depth) {
            if (!JigsawBlock.canAttach(exit, entry) || !sameKind(exit, entry)) {
                return null;
            }
            BlockPos target = exit.pos().relative(JigsawBlock.getFrontFacing(exit.state()));
            BlockPos position = target.subtract(entry.pos());
            BoundingBox box = candidate.getBoundingBox(manager, position, rotation);
            if (!fits(box)) {
                return null;
            }
            Placed child = create(candidate, position, rotation, box, depth);
            child.straights = STRAIGHTS.contains(candidate) ? parent.straights + 1 : 0;
            child.used.add(target);
            parent.used.add(exit.pos());
            placed.add(child);
            return child;
        }

        private static boolean sameKind(StructureTemplate.StructureBlockInfo exit, StructureTemplate.StructureBlockInfo entry) {
            return isSide(exit) == isSide(entry);
        }

        private static boolean isSide(StructureTemplate.StructureBlockInfo jigsaw) {
            String pool = poolOf(jigsaw);
            return pool.equals(L1_SIDE_ROOMS) || pool.equals(L2_SIDE_ROOMS);
        }

        private static String poolOf(StructureTemplate.StructureBlockInfo jigsaw) {
            return jigsaw.nbt() == null ? "" : jigsaw.nbt().getString("pool");
        }

        private void detach(Placed parent, StructureTemplate.StructureBlockInfo exit, Placed child) {
            placed.remove(child);
            parent.used.remove(exit.pos());
        }

        private static BoundingBox inner(BoundingBox box) {
            if (box.getXSpan() < 3 || box.getZSpan() < 3) {
                return null;
            }
            return new BoundingBox(box.minX() + 1, box.minY(), box.minZ() + 1, box.maxX() - 1, box.maxY(), box.maxZ() - 1);
        }

        private boolean fits(BoundingBox box) {
            if (box.minY() <= minY + 1) {
                return false;
            }
            if (box.minX() < origin.getX() - MAX_DISTANCE || box.maxX() > origin.getX() + MAX_DISTANCE || box.minZ() < origin.getZ() - MAX_DISTANCE || box.maxZ() > origin.getZ() + MAX_DISTANCE) {
                return false;
            }
            BoundingBox inner = inner(box);
            if (inner == null) {
                return true;
            }
            for (Placed other : placed) {
                if (other.piece.getBoundingBox().intersects(inner)) {
                    return false;
                }
            }
            return true;
        }

        private Placed create(StructurePoolElement element, BlockPos position, Rotation rotation, BoundingBox box, int depth) {
            PoolElementStructurePiece piece = new PoolElementStructurePiece(manager, element, position, 0, rotation, box, LiquidSettings.IGNORE_WATERLOGGING);
            return new Placed(piece, element.getShuffledJigsawBlocks(manager, position, rotation, random), depth);
        }
    }
}
