package net.satisfy.harvestfall.mixin;

import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WeatheredSmokehouseBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PoiTypes.class)
public abstract class PoiTypesMixin {
    @ModifyVariable(method = {"forState", "hasPoi"}, at = @At("HEAD"), argsOnly = true)
    private static BlockState harvestfall$smokehouseAsSmoker(BlockState state) {
        return state.getBlock() instanceof WeatheredSmokehouseBlock ? Blocks.SMOKER.defaultBlockState() : state;
    }
}
