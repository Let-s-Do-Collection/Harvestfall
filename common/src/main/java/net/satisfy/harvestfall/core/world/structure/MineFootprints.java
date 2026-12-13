package net.satisfy.harvestfall.core.world.structure;

import dev.architectury.event.events.common.ChunkEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MineFootprints {
    private static final Map<Long, List<BoundingBox>> MINES = new ConcurrentHashMap<>();

    private MineFootprints() {
    }

    public static void init() {
        ChunkEvent.LOAD_DATA.register((chunk, level, nbt) -> read(chunk.getPos(), nbt));
        LifecycleEvent.SERVER_STOPPED.register(server -> MINES.clear());
    }

    public static void record(ChunkPos start, List<BoundingBox> pieces) {
        MINES.put(start.toLong(), List.copyOf(pieces));
    }

    public static boolean overlaps(BoundingBox box) {
        for (List<BoundingBox> pieces : MINES.values()) {
            for (BoundingBox piece : pieces) {
                if (piece.intersects(box)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void read(ChunkPos pos, CompoundTag nbt) {
        CompoundTag starts = nbt.getCompound("structures").getCompound("starts");
        String key = MineTracker.MINE.location().toString();
        if (!starts.contains(key, Tag.TAG_COMPOUND)) {
            return;
        }
        ListTag children = starts.getCompound(key).getList("Children", Tag.TAG_COMPOUND);
        List<BoundingBox> pieces = new ArrayList<>(children.size());
        for (int i = 0; i < children.size(); i++) {
            int[] bounds = children.getCompound(i).getIntArray("BB");
            if (bounds.length == 6) {
                pieces.add(new BoundingBox(bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5]));
            }
        }
        if (!pieces.isEmpty()) {
            record(pos, pieces);
        }
    }
}
