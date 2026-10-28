package net.satisfy.harvestfall.core.ward;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.block.entity.LockedIronBandedDoorBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

import java.util.ArrayList;
import java.util.List;

public final class WardHull {
    private WardHull() {
    }

    public static List<LockedIronBandedDoorBlockEntity.Face> scan(Level level, AABB area) {
        BlockPos min = BlockPos.containing(area.minX, area.minY, area.minZ);
        BlockPos max = BlockPos.containing(area.maxX - 1, area.maxY - 1, area.maxZ - 1);
        List<LockedIronBandedDoorBlockEntity.Face> faces = new ArrayList<>();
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
                faces.add(new LockedIronBandedDoorBlockEntity.Face(shape.bounds().move(pos), direction));
            }
        }
        return faces;
    }
}
