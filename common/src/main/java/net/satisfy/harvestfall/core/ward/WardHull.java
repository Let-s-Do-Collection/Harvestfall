package net.satisfy.harvestfall.core.ward;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.LockedRustBandedDoorBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

public final class WardHull {
    private WardHull() {
    }

    public static List<LockedRustBandedDoorBlockEntity.Face> scan(Level level, AABB area) {
        BlockPos min = BlockPos.containing(area.minX, area.minY, area.minZ);
        BlockPos max = BlockPos.containing(area.maxX - 1, area.maxY - 1, area.maxZ - 1);
        List<LockedRustBandedDoorBlockEntity.Face> faces = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            for (Direction direction : Direction.values()) {
                int coord = pos.get(direction.getAxis());
                int edge = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? max.get(direction.getAxis()) : min.get(direction.getAxis());
                if (coord != edge) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                VoxelShape shape = state.getShape(level, pos);
                if (state.isAir() || shape.isEmpty() || state.is(ObjectRegistry.SLIDING_GLASS_DOOR.get()) || state.getBlock() instanceof DoorBlock) {
                    continue;
                }
                faces.add(new LockedRustBandedDoorBlockEntity.Face(shape.bounds().move(pos), direction));
            }
        }
        return faces;
    }

    public static List<LockedRustBandedDoorBlockEntity.Face> shell(Level level, BoundingBox area) {
        Set<BlockPos> outside = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos pos : BlockPos.betweenClosed(area.minX(), area.minY(), area.minZ(), area.maxX(), area.maxY(), area.maxZ())) {
            boolean edge = pos.getX() == area.minX() || pos.getX() == area.maxX() || pos.getY() == area.maxY() || pos.getZ() == area.minZ() || pos.getZ() == area.maxZ();
            if (edge && open(level, pos) && outside.add(pos.immutable())) {
                queue.add(pos.immutable());
            }
        }
        List<LockedRustBandedDoorBlockEntity.Face> faces = new ArrayList<>();
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!area.isInside(next)) {
                    continue;
                }
                if (open(level, next)) {
                    if (outside.add(next)) {
                        queue.add(next);
                    }
                    continue;
                }
                BlockState state = level.getBlockState(next);
                if (state.is(BlockTags.DIRT) || state.is(ObjectRegistry.TERMINAL.get()) || state.is(ObjectRegistry.WATER_TANK.get()) || state.is(ObjectRegistry.WATER_PUMP.get())) {
                    continue;
                }
                VoxelShape shape = state.getShape(level, next);
                if (!shape.isEmpty()) {
                    faces.add(new LockedRustBandedDoorBlockEntity.Face(shape.bounds().move(next), direction.getOpposite()));
                }
            }
        }
        return faces;
    }

    private static boolean open(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.getCollisionShape(level, pos).isEmpty() && !state.is(BlockTags.DOORS);
    }
}
