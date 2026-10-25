package net.satisfy.harvestfall.mixin;

import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.block.SagebrushBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "canBeSeenAsEnemy", at = @At("HEAD"), cancellable = true)
    private void harvestfall_hideInSagebrush(CallbackInfoReturnable<Boolean> cir) {
        if (SagebrushBlock.isHidden((Player) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
