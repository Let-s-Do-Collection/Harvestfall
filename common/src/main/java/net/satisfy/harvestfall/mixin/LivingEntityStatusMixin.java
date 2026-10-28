package net.satisfy.harvestfall.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.network.HarvestfallNetwork;
import net.satisfy.harvestfall.core.network.StatusSyncPayload;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityStatusMixin {
    @Inject(method = "onEffectAdded", at = @At("TAIL"))
    private void harvestfall_syncStatusAdded(MobEffectInstance effect, @Nullable Entity source, CallbackInfo ci) {
        harvestfall_syncStatus(effect, effect.isInfiniteDuration() ? Integer.MAX_VALUE : effect.getDuration());
    }

    @Inject(method = "onEffectUpdated", at = @At("TAIL"))
    private void harvestfall_syncStatusUpdated(MobEffectInstance effect, boolean forced, @Nullable Entity source, CallbackInfo ci) {
        harvestfall_syncStatus(effect, effect.isInfiniteDuration() ? Integer.MAX_VALUE : effect.getDuration());
    }

    @Inject(method = "onEffectRemoved", at = @At("TAIL"))
    private void harvestfall_syncStatusRemoved(MobEffectInstance effect, CallbackInfo ci) {
        harvestfall_syncStatus(effect, 0);
    }

    @Unique
    private void harvestfall_syncStatus(MobEffectInstance effect, int duration) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        byte status = StatusSyncPayload.statusOf(effect.getEffect());
        if (status == StatusSyncPayload.NONE || status == StatusSyncPayload.SHOCKED && self instanceof Player) {
            return;
        }
        HarvestfallNetwork.syncStatus(self, status, duration);
    }
}
