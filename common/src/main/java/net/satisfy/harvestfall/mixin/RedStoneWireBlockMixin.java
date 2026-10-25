package net.satisfy.harvestfall.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.redstone.RedstoneWires;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RedStoneWireBlock.class)
public abstract class RedStoneWireBlockMixin {
    @Redirect(method = "calculateTargetStrength", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldSignal:Z", opcode = org.objectweb.asm.Opcodes.PUTFIELD))
    private void harvestfall_setSharedSignal(RedStoneWireBlock wire, boolean value) {
        RedstoneWires.shouldSignal = value;
    }

    @Redirect(method = {"getDirectSignal", "getSignal", "isSignalSource"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldSignal:Z", opcode = org.objectweb.asm.Opcodes.GETFIELD))
    private boolean harvestfall_getSharedSignal(RedStoneWireBlock wire) {
        return RedstoneWires.shouldSignal;
    }

    @Inject(method = "getWireSignal", at = @At("HEAD"), cancellable = true)
    private void harvestfall_anyWireSignal(BlockState state, CallbackInfoReturnable<Integer> cir) {
        if (state.getBlock() instanceof RedStoneWireBlock) {
            cir.setReturnValue(state.getValue(RedStoneWireBlock.POWER));
        }
    }

    @Redirect(method = {"checkCornerChangeAt", "updateIndirectNeighbourShapes"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean harvestfall_isAnyWire(BlockState state, Block block) {
        if (block instanceof RedStoneWireBlock) {
            return state.getBlock() instanceof RedStoneWireBlock;
        }
        return state.is(block);
    }

    @Inject(method = "shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z", at = @At("HEAD"), cancellable = true)
    private static void harvestfall_connectAnyWire(BlockState state, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (state.getBlock() instanceof RedStoneWireBlock) {
            cir.setReturnValue(true);
        }
    }
}
