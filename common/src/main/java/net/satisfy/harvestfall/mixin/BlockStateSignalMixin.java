package net.satisfy.harvestfall.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.satisfy.harvestfall.core.redstone.TransformerField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateSignalMixin {
    @Inject(method = "getSignal", at = @At("RETURN"), cancellable = true)
    private void harvestfall_transformerField(BlockGetter level, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValueI() < 15 && level instanceof ServerLevel) {
            int field = TransformerField.strengthAt(level, pos);
            if (field > cir.getReturnValueI()) {
                cir.setReturnValue(field);
            }
        }
    }
}
