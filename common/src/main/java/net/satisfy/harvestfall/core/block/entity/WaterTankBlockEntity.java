package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WaterTankBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WaterTankBlockEntity extends BlockEntity {
    public static final int BUCKET = 3;
    public static final int CAPACITY = 4 * BUCKET;
    public static final int MAX_GROUP = 64;

    private int water;

    public WaterTankBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WATER_TANK.get(), pos, state);
    }

    public int getWater() {
        return water;
    }

    private void setWater(int water) {
        boolean toggled = (this.water > 0) != (water > 0);
        this.water = water;
        setChanged();
        if (level != null && !level.isClientSide) {
            if (toggled) {
                level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            }
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public static Group group(BlockGetter level, BlockPos start) {
        List<WaterTankBlockEntity> tanks = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        if (WaterTankBlock.isTank(level.getBlockState(start))) {
            queue.add(start);
            visited.add(start);
        }
        while (!queue.isEmpty() && tanks.size() < MAX_GROUP) {
            BlockPos current = queue.poll();
            if (level.getBlockEntity(current) instanceof WaterTankBlockEntity tank) {
                tanks.add(tank);
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (WaterTankBlock.isTank(level.getBlockState(next)) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        tanks.sort(Comparator.comparingInt(tank -> tank.getBlockPos().getY()));
        return new Group(tanks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water = tag.getInt("Water");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Water", water);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public record Group(List<WaterTankBlockEntity> tanks) {
        public int amount() {
            return tanks.stream().mapToInt(WaterTankBlockEntity::getWater).sum();
        }

        public boolean heated(BlockGetter level) {
            return tanks.stream().anyMatch(tank -> WaterTankBlock.isHeatSource(level.getBlockState(tank.getBlockPos().below())));
        }

        public boolean boiling(BlockGetter level) {
            return amount() > 0 && heated(level);
        }

        public int capacity() {
            return tanks.size() * CAPACITY;
        }

        public int space() {
            return capacity() - amount();
        }

        public int fill(int amount) {
            int added = Math.min(amount, space());
            if (added > 0) {
                distribute(amount() + added);
            }
            return added;
        }

        public int drain(int amount) {
            int taken = Math.min(amount, amount());
            if (taken > 0) {
                distribute(amount() - taken);
            }
            return taken;
        }

        public float layerFill(int y) {
            int water = 0, count = 0;
            for (WaterTankBlockEntity tank : tanks) {
                if (tank.getBlockPos().getY() == y) {
                    water += tank.water;
                    count++;
                }
            }
            return count == 0 ? 0.0F : (float) water / (count * CAPACITY);
        }

        public void distribute(int total) {
            int start = 0;
            while (start < tanks.size()) {
                int y = tanks.get(start).getBlockPos().getY();
                int end = start;
                while (end < tanks.size() && tanks.get(end).getBlockPos().getY() == y) {
                    end++;
                }
                int count = end - start;
                int layer = Math.min(total, count * CAPACITY);
                total -= layer;
                for (int i = start; i < end; i++) {
                    int water = layer / count + (i - start < layer % count ? 1 : 0);
                    WaterTankBlockEntity tank = tanks.get(i);
                    if (tank.water != water) {
                        tank.setWater(water);
                    }
                }
                start = end;
            }
        }
    }
}
