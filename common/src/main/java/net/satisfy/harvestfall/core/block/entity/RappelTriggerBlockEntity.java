package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class RappelTriggerBlockEntity extends BlockEntity {
    private boolean armed;
    private static final long AMBUSH_COOLDOWN = 12000L;
    private boolean fired;
    private long lastAmbush;

    public RappelTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.RAPPEL_TRIGGER.get(), pos, state);
    }

    public void arm(boolean armed) {
        this.armed = armed;
        this.fired = false;
        setChanged();
    }

    public boolean fire() {
        if (!armed || fired) {
            return false;
        }
        fired = true;
        setChanged();
        return true;
    }

    public boolean fireAmbush(long time) {
        if (lastAmbush != 0L && time - lastAmbush < AMBUSH_COOLDOWN) {
            return false;
        }
        lastAmbush = time;
        setChanged();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Armed", armed);
        tag.putBoolean("Fired", fired);
        tag.putLong("LastAmbush", lastAmbush);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        armed = tag.getBoolean("Armed");
        fired = tag.getBoolean("Fired");
        lastAmbush = tag.getLong("LastAmbush");
    }
}
