package net.satisfy.harvestfall.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.block.entity.CaveInTriggerBlockEntity;
import net.satisfy.harvestfall.core.block.entity.RappelAnchorBlockEntity;
import net.satisfy.harvestfall.core.block.entity.RappelTriggerBlockEntity;

public final class ChestTrap {
    private ChestTrap() {
    }

    public static void spring(Level level, BlockPos chest) {
        for (BlockPos below : BlockPos.betweenClosed(chest.offset(-1, -1, -1), chest.offset(1, -1, 1))) {
            if (level.getBlockEntity(below) instanceof RappelTriggerBlockEntity trigger) {
                if (trigger.fireAmbush(level.getGameTime())) {
                    RappelAnchorBlockEntity.triggerAround(level, below.immutable(), true);
                }
            } else if (level.getBlockEntity(below) instanceof CaveInTriggerBlockEntity) {
                CaveInTriggerBlockEntity.springAround(level, below.immutable());
            }
        }
    }
}
