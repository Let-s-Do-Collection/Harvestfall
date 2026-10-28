package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class CandlelitLanternBlockEntity extends BlockEntity {
    private final float phase;

    public CandlelitLanternBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.CANDLELIT_LANTERN.get(), pos, state);
        this.phase = (Mth.getSeed(pos) & 0xFFFFL) / 64.0F;
    }

    public float getPhase() {
        return phase;
    }
}
