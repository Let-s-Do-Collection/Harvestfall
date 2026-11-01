package net.satisfy.harvestfall.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.satisfy.harvestfall.Harvestfall;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Inject(method = "promotePendingBlockEntity", at = @At("HEAD"), cancellable = true)
    private void harvestfall$dropEmptyPlaceholder(BlockPos pos, CompoundTag tag, CallbackInfoReturnable<BlockEntity> cir) {
        if (!"DUMMY".equals(tag.getString("id"))) {
            return;
        }
        BlockState state = ((LevelChunk) (Object) this).getBlockState(pos);
        if (state.getBlock() instanceof EntityBlock entityBlock
                && Harvestfall.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace())
                && entityBlock.newBlockEntity(pos, state) == null) {
            cir.setReturnValue(null);
        }
    }
}
