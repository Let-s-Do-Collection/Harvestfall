package net.satisfy.harvestfall.core.redstone;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class RedstoneWires {
    private static final ThreadLocal<boolean[]> SILENCED = ThreadLocal.withInitial(() -> new boolean[1]);
    private static final Map<Level, Set<BlockPos>> MOUNTED = new WeakHashMap<>();

    private RedstoneWires() {
    }

    public static boolean shouldSignal() {
        return !SILENCED.get()[0];
    }

    public static void setShouldSignal(boolean signal) {
        SILENCED.get()[0] = !signal;
    }

    public static void trackMounted(Level level, BlockPos pos, boolean present) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        if (present) {
            MOUNTED.computeIfAbsent(level, key -> new HashSet<>()).add(pos.immutable());
            return;
        }
        Set<BlockPos> cables = MOUNTED.get(level);
        if (cables != null && cables.remove(pos) && cables.isEmpty()) {
            MOUNTED.remove(level);
        }
    }

    public static boolean hasMounted(Level level) {
        return !MOUNTED.isEmpty() && MOUNTED.containsKey(level);
    }
}
