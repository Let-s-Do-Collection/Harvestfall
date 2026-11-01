package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

public class DroppedRaiderTorchBlockEntity extends BlockEntity {
    public DroppedRaiderTorchBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.DROPPED_RAIDER_TORCH.get(), pos, state);
    }
}
