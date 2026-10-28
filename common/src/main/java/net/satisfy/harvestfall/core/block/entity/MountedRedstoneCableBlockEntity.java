package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class MountedRedstoneCableBlockEntity extends BlockEntity {
    private int power;

    public MountedRedstoneCableBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.MOUNTED_REDSTONE_CABLE.get(), pos, state);
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Power", power);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        power = tag.getInt("Power");
    }
}
