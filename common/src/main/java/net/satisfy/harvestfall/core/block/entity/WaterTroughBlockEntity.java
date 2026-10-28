package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WaterTroughBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class WaterTroughBlockEntity extends BlockEntity {
    public static final int BUCKET = 3;
    public static final int CAPACITY = BUCKET;
    public static final int MAX_GROUP = 16;
    public static final int CLEAR = -1;

    private int water;
    private int color = CLEAR;

    public WaterTroughBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WATER_TROUGH.get(), pos, state);
    }

    public int getWater() {
        return water;
    }

    public int getColor() {
        return color;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, WaterTroughBlockEntity trough) {
        if (level.getGameTime() % 20 == 0 && level.random.nextInt(30) == 0 && level.isRainingAt(pos.above())) {
            group(level, pos).add(1);
        }
    }

    private void setWater(int water, int color) {
        this.water = water;
        this.color = water > 0 ? color : CLEAR;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public static Group group(BlockGetter level, BlockPos start) {
        List<WaterTroughBlockEntity> troughs = new ArrayList<>();
        BlockState state = level.getBlockState(start);
        if (!(state.getBlock() instanceof WaterTroughBlock)) {
            return new Group(troughs);
        }
        Direction side = WaterTroughBlock.side(state);
        BlockPos first = start;
        for (int i = 0; i < MAX_GROUP && WaterTroughBlock.connects(state, level.getBlockState(first.relative(side.getOpposite()))); i++) {
            first = first.relative(side.getOpposite());
        }
        BlockPos current = first;
        while (troughs.size() < MAX_GROUP && level.getBlockEntity(current) instanceof WaterTroughBlockEntity trough) {
            troughs.add(trough);
            if (!WaterTroughBlock.connects(state, level.getBlockState(current.relative(side)))) {
                break;
            }
            current = current.relative(side);
        }
        return new Group(troughs);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water = tag.getInt("Water");
        color = tag.contains("Color") ? tag.getInt("Color") : CLEAR;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Water", water);
        tag.putInt("Color", color);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public record Group(List<WaterTroughBlockEntity> troughs) {
        public int amount() {
            return troughs.stream().mapToInt(WaterTroughBlockEntity::getWater).sum();
        }

        public int capacity() {
            return troughs.size() * CAPACITY;
        }

        public int space() {
            return capacity() - amount();
        }

        public int color() {
            for (WaterTroughBlockEntity trough : troughs) {
                if (trough.water > 0) {
                    return trough.color;
                }
            }
            return CLEAR;
        }

        public void tint(int dye) {
            int current = color();
            int mixed = current == CLEAR ? dye : (((current >> 16 & 0xFF) + (dye >> 16 & 0xFF)) / 2) << 16 | (((current >> 8 & 0xFF) + (dye >> 8 & 0xFF)) / 2) << 8 | ((current & 0xFF) + (dye & 0xFF)) / 2;
            for (WaterTroughBlockEntity trough : troughs) {
                trough.setWater(trough.water, mixed);
            }
        }

        public float fill() {
            return troughs.isEmpty() ? 0.0F : (float) amount() / capacity();
        }

        public void add(int amount) {
            distribute(Math.max(0, Math.min(capacity(), amount() + amount)));
        }

        public void distribute(int total) {
            int count = troughs.size();
            int color = color();
            for (int i = 0; i < count; i++) {
                int water = total / count + (i < total % count ? 1 : 0);
                WaterTroughBlockEntity trough = troughs.get(i);
                if (trough.water != water || trough.color != (water > 0 ? color : CLEAR)) {
                    trough.setWater(water, color);
                }
            }
        }
    }
}
