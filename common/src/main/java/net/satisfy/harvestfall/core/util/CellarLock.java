package net.satisfy.harvestfall.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class CellarLock {
    private static final int MAX_BLOCKS = 16384;
    private static Map<Block, Block> unlocked;

    private CellarLock() {
    }

    private static Map<Block, Block> unlocked() {
        if (unlocked == null) {
            unlocked = Map.of(
                    ObjectRegistry.LOCKED_DUSTCLAY_BRICKS.get(), ObjectRegistry.DUSTCLAY_BRICKS.get(),
                    ObjectRegistry.LOCKED_POLISHED_DUSTCLAY_BRICKS.get(), ObjectRegistry.POLISHED_DUSTCLAY_BRICKS.get(),
                    ObjectRegistry.LOCKED_DUSTCLAY_BRICK_SLAB.get(), ObjectRegistry.DUSTCLAY_BRICK_SLAB.get(),
                    ObjectRegistry.LOCKED_DUSTCLAY_BRICK_WALL.get(), ObjectRegistry.DUSTCLAY_BRICK_WALL.get(),
                    ObjectRegistry.LOCKED_POLISHED_DUSTCLAY_BRICK_SLAB.get(), ObjectRegistry.POLISHED_DUSTCLAY_BRICK_SLAB.get(),
                    ObjectRegistry.LOCKED_POLISHED_DUSTCLAY_BRICK_WALL.get(), ObjectRegistry.POLISHED_DUSTCLAY_BRICK_WALL.get(),
                    ObjectRegistry.LOCKED_IRON_BANDED_DOOR.get(), ObjectRegistry.IRON_BANDED_DOOR.get()
            );
        }
        return unlocked;
    }

    public static boolean isLocked(BlockState state) {
        return unlocked().containsKey(state.getBlock());
    }

    public static int unlock(Level level, BlockPos start) {
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());
        visited.add(start.immutable());
        int count = 0;
        while (!queue.isEmpty() && count < MAX_BLOCKS) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);
            Block target = unlocked().get(state.getBlock());
            if (target == null) {
                continue;
            }
            level.setBlock(pos, target.withPropertiesOf(state), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            count++;
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (visited.add(next) && isLocked(level.getBlockState(next))) {
                    queue.add(next);
                }
            }
        }
        return count;
    }
}
