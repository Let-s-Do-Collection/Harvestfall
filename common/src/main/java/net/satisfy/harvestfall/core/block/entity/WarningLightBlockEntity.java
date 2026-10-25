package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class WarningLightBlockEntity extends BlockEntity {
    private int flashes;
    private int linger;
    @Nullable
    private UUID owner;

    public WarningLightBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WARNING_LIGHT.get(), pos, state);
    }

    public boolean nextFlash(int alarmFlashes) {
        flashes = (flashes + 1) % alarmFlashes;
        return flashes == 0;
    }

    public void resetFlashes() {
        flashes = 0;
    }

    public void setLinger(int ticks) {
        linger = ticks;
    }

    public boolean countDownLinger(int ticks) {
        linger = Math.max(0, linger - ticks);
        return linger > 0;
    }

    public @Nullable UUID getOwner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
    }
}
