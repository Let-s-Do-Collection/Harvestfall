package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class IronwardenSpawnBlockEntity extends BlockEntity {
    private long lastSpawn;

    public IronwardenSpawnBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.IRONWARDEN_SPAWN.get(), pos, state);
    }

    public boolean claim(long time, long cooldown) {
        if (lastSpawn != 0L && time - lastSpawn < cooldown) {
            return false;
        }
        lastSpawn = time;
        setChanged();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("LastSpawn", lastSpawn);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastSpawn = tag.getLong("LastSpawn");
    }
}
