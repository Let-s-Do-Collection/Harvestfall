package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.util.CellarLock;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LockedRustBandedDoorBlockEntity extends BlockEntity {
    private static final int MAX_BLOCKS = 4096;
    private static final int REFRESH_TICKS = 400;
    private List<Face> faces = List.of();
    private long lastScan;
    private boolean scanned;

    public LockedRustBandedDoorBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.LOCKED_RUST_BANDED_DOOR.get(), pos, state);
    }

    public List<Face> getFaces() {
        if (level != null && (!scanned || level.getGameTime() - lastScan >= REFRESH_TICKS)) {
            scanned = true;
            lastScan = level.getGameTime();
            faces = scan(level, worldPosition);
        }
        return faces;
    }

    private static List<Face> scan(Level level, BlockPos origin) {
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);
        visited.add(origin);
        Map<Long, Set<Long>> planes = new HashMap<>();
        List<Face> result = new ArrayList<>();
        int count = 0;
        while (!queue.isEmpty() && count < MAX_BLOCKS) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);
            if (!CellarLock.isLocked(state)) {
                continue;
            }
            count++;
            BlockPos offset = pos.subtract(origin);
            boolean full = Block.isShapeFullBlock(state.getShape(level, pos));
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                BlockState neighbor = level.getBlockState(next);
                boolean neighborLocked = CellarLock.isLocked(neighbor);
                if (neighborLocked && visited.add(next)) {
                    queue.add(next);
                }
                if (!full) {
                    continue;
                }
                if (neighborLocked && Block.isShapeFullBlock(neighbor.getShape(level, next))) {
                    continue;
                }
                int depth = offset.get(direction.getAxis());
                int[] uv = planeCoords(offset, direction.getAxis());
                planes.computeIfAbsent(planeKey(direction, depth), k -> new HashSet<>()).add(packCell(uv[0], uv[1]));
            }
            if (!full) {
                for (AABB box : state.getShape(level, pos).toAabbs()) {
                    for (Direction direction : Direction.values()) {
                        result.add(new Face(box.move(offset), direction));
                    }
                }
            }
        }
        for (Map.Entry<Long, Set<Long>> entry : planes.entrySet()) {
            Direction direction = Direction.from3DDataValue((int) (entry.getKey() >>> 32));
            int depth = (int) (long) entry.getKey();
            mergePlane(direction, depth, entry.getValue(), result);
        }
        return List.copyOf(result);
    }

    private static void mergePlane(Direction direction, int depth, Set<Long> cells, List<Face> result) {
        Set<Long> remaining = new HashSet<>(cells);
        List<Long> sorted = new ArrayList<>(cells);
        sorted.sort(null);
        for (long start : sorted) {
            if (!remaining.contains(start)) {
                continue;
            }
            int u0 = unpackU(start);
            int v0 = unpackV(start);
            int u1 = u0;
            while (remaining.contains(packCell(u1 + 1, v0))) {
                u1++;
            }
            int v1 = v0;
            outer:
            while (true) {
                for (int u = u0; u <= u1; u++) {
                    if (!remaining.contains(packCell(u, v1 + 1))) {
                        break outer;
                    }
                }
                v1++;
            }
            for (int u = u0; u <= u1; u++) {
                for (int v = v0; v <= v1; v++) {
                    remaining.remove(packCell(u, v));
                }
            }
            result.add(new Face(toBox(direction.getAxis(), depth, u0, v0, u1 + 1, v1 + 1), direction));
        }
    }

    private static AABB toBox(Direction.Axis axis, int depth, int u0, int v0, int u1, int v1) {
        return switch (axis) {
            case X -> new AABB(depth, u0, v0, depth + 1, u1, v1);
            case Y -> new AABB(u0, depth, v0, u1, depth + 1, v1);
            case Z -> new AABB(u0, v0, depth, u1, v1, depth + 1);
        };
    }

    private static int[] planeCoords(BlockPos offset, Direction.Axis axis) {
        return switch (axis) {
            case X -> new int[]{offset.getY(), offset.getZ()};
            case Y -> new int[]{offset.getX(), offset.getZ()};
            case Z -> new int[]{offset.getX(), offset.getY()};
        };
    }

    private static long planeKey(Direction direction, int depth) {
        return ((long) direction.get3DDataValue() << 32) | (depth & 0xFFFFFFFFL);
    }

    private static long packCell(int u, int v) {
        return ((long) u << 32) | (v & 0xFFFFFFFFL);
    }

    private static int unpackU(long cell) {
        return (int) (cell >> 32);
    }

    private static int unpackV(long cell) {
        return (int) cell;
    }

    public record Face(AABB box, Direction direction) {
    }
}
