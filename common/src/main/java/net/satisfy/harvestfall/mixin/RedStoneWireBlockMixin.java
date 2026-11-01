package net.satisfy.harvestfall.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.MountedRedstoneCableBlock;
import net.satisfy.harvestfall.core.block.RedstoneCableBlock;
import net.satisfy.harvestfall.core.redstone.RedstoneWires;
import net.satisfy.harvestfall.core.redstone.TransformerField;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RedStoneWireBlock.class)
public abstract class RedStoneWireBlockMixin {
    @WrapOperation(method = "calculateTargetStrength", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldSignal:Z", opcode = Opcodes.PUTFIELD), require = 0)
    private void harvestfall$setSharedSignal(RedStoneWireBlock wire, boolean value, Operation<Void> original) {
        original.call(wire, value);
        RedstoneWires.setShouldSignal(value);
    }

    @WrapOperation(method = {"getDirectSignal", "getSignal", "isSignalSource"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldSignal:Z", opcode = Opcodes.GETFIELD), require = 0)
    private boolean harvestfall$getSharedSignal(RedStoneWireBlock wire, Operation<Boolean> original) {
        return original.call(wire) && RedstoneWires.shouldSignal();
    }

    @WrapMethod(method = "calculateTargetStrength", require = 0)
    private int harvestfall$cableIgnoresField(Level level, BlockPos pos, Operation<Integer> original) {
        if (!((Object) this instanceof RedstoneCableBlock)) {
            return original.call(level, pos);
        }
        TransformerField.suppress(true);
        try {
            return original.call(level, pos);
        } finally {
            TransformerField.suppress(false);
        }
    }

    @Inject(method = "calculateTargetStrength", at = @At("RETURN"), cancellable = true, require = 0)
    private void harvestfall$mountedCableSignal(Level level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (!RedstoneWires.hasMounted(level)) {
            return;
        }
        int strength = cir.getReturnValue();
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            if (level.getBlockState(neighbor).getBlock() instanceof MountedRedstoneCableBlock) {
                strength = Math.max(strength, MountedRedstoneCableBlock.powerAt(level, neighbor) - 1);
            }
        }
        strength = Math.max(strength, MountedRedstoneCableBlock.cornerPower(level, pos, Direction.DOWN) - 1);
        cir.setReturnValue(Math.min(15, strength));
    }

    @Inject(method = "getWireSignal", at = @At("HEAD"), cancellable = true, require = 0)
    private void harvestfall$anyWireSignal(BlockState state, CallbackInfoReturnable<Integer> cir) {
        if (state.getBlock() instanceof RedStoneWireBlock) {
            cir.setReturnValue(state.getValue(RedStoneWireBlock.POWER));
        }
    }

    @WrapOperation(method = {"checkCornerChangeAt", "updateIndirectNeighbourShapes"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"), require = 0)
    private boolean harvestfall$isAnyWire(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || block instanceof RedStoneWireBlock && state.getBlock() instanceof RedStoneWireBlock;
    }

    @Inject(method = "shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void harvestfall$connectAnyWire(BlockState state, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (state.getBlock() instanceof RedStoneWireBlock || state.getBlock() instanceof MountedRedstoneCableBlock) {
            cir.setReturnValue(true);
        }
    }
}
