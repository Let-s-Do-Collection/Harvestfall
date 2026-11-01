package net.satisfy.harvestfall.core.ward;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.satisfy.harvestfall.Harvestfall;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WardData extends SavedData {
    private static final String NAME = Harvestfall.MOD_ID + "_wards";
    private final Map<BlockPos, List<BoundingBox>> wards = new HashMap<>();
    private final Map<BlockPos, List<BoundingBox>> barred = new HashMap<>();

    public static WardData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(WardData::new, WardData::load, null), NAME);
    }

    public void put(BlockPos beacon, List<BoundingBox> areas) {
        List<BoundingBox> previous = this.wards.put(beacon.immutable(), List.copyOf(areas));
        if (!areas.equals(previous)) {
            setDirty();
        }
    }

    public void bar(BlockPos beacon, List<BoundingBox> areas) {
        this.barred.put(beacon.immutable(), List.copyOf(areas));
    }

    public boolean bars(BlockPos pos) {
        for (List<BoundingBox> areas : this.barred.values()) {
            for (BoundingBox area : areas) {
                if (area.isInside(pos)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void remove(BlockPos beacon) {
        this.barred.remove(beacon);
        if (this.wards.remove(beacon) != null) {
            setDirty();
        }
    }

    public boolean protects(BlockPos pos) {
        for (List<BoundingBox> areas : this.wards.values()) {
            for (BoundingBox area : areas) {
                if (area.isInside(pos)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return this.wards.isEmpty();
    }

    private static WardData load(CompoundTag tag, HolderLookup.Provider registries) {
        WardData data = new WardData();
        for (Tag entry : tag.getList("Wards", Tag.TAG_COMPOUND)) {
            CompoundTag ward = (CompoundTag) entry;
            NbtUtils.readBlockPos(ward, "Beacon").ifPresent(beacon -> data.wards.put(beacon, readAreas(ward.getList("Areas", Tag.TAG_INT_ARRAY))));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, List<BoundingBox>> entry : this.wards.entrySet()) {
            CompoundTag ward = new CompoundTag();
            ward.put("Beacon", NbtUtils.writeBlockPos(entry.getKey()));
            ward.put("Areas", writeAreas(entry.getValue()));
            list.add(ward);
        }
        tag.put("Wards", list);
        return tag;
    }

    public static List<BoundingBox> readAreas(ListTag list) {
        List<BoundingBox> areas = new ArrayList<>();
        for (Tag entry : list) {
            int[] box = ((IntArrayTag) entry).getAsIntArray();
            if (box.length == 6) {
                areas.add(new BoundingBox(box[0], box[1], box[2], box[3], box[4], box[5]));
            }
        }
        return areas;
    }

    public static ListTag writeAreas(List<BoundingBox> areas) {
        ListTag list = new ListTag();
        for (BoundingBox area : areas) {
            list.add(new IntArrayTag(new int[]{area.minX(), area.minY(), area.minZ(), area.maxX(), area.maxY(), area.maxZ()}));
        }
        return list;
    }
}
