package net.satisfy.harvestfall.core.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.satisfy.foundation.wood.BoatWood;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public class HarvestfallWoodType {
    public static final ResourceLocation MESQUITE_ID = Harvestfall.identifier("mesquite");
    public static final WoodType MESQUITE = WoodType.register(new WoodType(MESQUITE_ID.toString(), BlockSetType.OAK));
    public static final BoatWood MESQUITE_BOAT = BoatWood.register(MESQUITE_ID, () -> ObjectRegistry.MESQUITE_BOAT.get(), () -> ObjectRegistry.MESQUITE_CHEST_BOAT.get());
}
