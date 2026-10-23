package net.satisfy.harvestfall.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.satisfy.harvestfall.core.registry.EnchantmentRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CombatRules.class)
public class CombatRulesMixin {
    @ModifyVariable(method = "getDamageAfterAbsorb", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static float harvestfall$sundering(float armor, LivingEntity entity, float damage, DamageSource source) {
        ItemStack weapon = source.getWeaponItem();
        if (weapon == null || weapon.isEmpty()) {
            return armor;
        }
        int level = entity.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(EnchantmentRegistry.SUNDERING)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, weapon))
                .orElse(0);
        return level > 0 ? armor * Math.max(0.0F, 1.0F - 0.2F * level) : armor;
    }
}
