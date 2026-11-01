package net.satisfy.harvestfall.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.harvestfall.core.entity.Weaknesses;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public class LivingEntityDamageMixin {
    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float harvestfall$weaknesses(float amount, DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        return self.level().isClientSide() ? amount : Weaknesses.scale(self, source, amount);
    }
}
