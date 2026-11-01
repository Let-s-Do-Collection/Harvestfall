package net.satisfy.harvestfall.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.satisfy.harvestfall.core.network.HarvestfallNetwork;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "onEffectAdded", at = @At("TAIL"))
    private void harvestfall$syncStaggeredAdded(MobEffectInstance effect, @Nullable Entity source, CallbackInfo ci) {
        harvestfall$sync(effect, effect.isInfiniteDuration() ? Integer.MAX_VALUE : effect.getDuration());
    }

    @Inject(method = "onEffectUpdated", at = @At("TAIL"))
    private void harvestfall$syncStaggeredUpdated(MobEffectInstance effect, boolean forced, @Nullable Entity source, CallbackInfo ci) {
        harvestfall$sync(effect, effect.isInfiniteDuration() ? Integer.MAX_VALUE : effect.getDuration());
    }

    @Inject(method = "onEffectRemoved", at = @At("TAIL"))
    private void harvestfall$syncStaggeredRemoved(MobEffectInstance effect, CallbackInfo ci) {
        harvestfall$sync(effect, 0);
    }

    @Unique
    private void harvestfall$sync(MobEffectInstance effect, int duration) {
        if (effect.getEffect().is(MobEffectRegistry.STAGGERED.getId())) {
            HarvestfallNetwork.syncStaggered((ServerPlayer) (Object) this, duration);
        }
        if (effect.getEffect().is(MobEffectRegistry.SHOCKED.getId())) {
            HarvestfallNetwork.syncShocked((ServerPlayer) (Object) this, duration);
        }
    }
}
