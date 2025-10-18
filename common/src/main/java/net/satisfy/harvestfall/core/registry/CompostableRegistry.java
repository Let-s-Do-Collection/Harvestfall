package net.satisfy.harvestfall.core.registry;

import net.minecraft.world.level.block.ComposterBlock;

public class CompostableRegistry {
    public static void init() {
        ComposterBlock.COMPOSTABLES.put(ObjectRegistry.SUNSCORCHED_SAPLING.get().asItem(), 0.25F);
    }
}
