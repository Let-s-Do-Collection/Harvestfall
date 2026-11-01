package net.satisfy.harvestfall.core.effect;

import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.ArmorMaterialRegistry;
import net.satisfy.harvestfall.core.registry.ArmorSetRegistry;

public class BleedingEffect extends MobEffect {
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("bleeding"));

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x8C1414);
    }

    public static boolean isProtected(LivingEntity entity) {
        if (ArmorSetRegistry.hasBatteredBonus(entity)) {
            return true;
        }
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof ArmorItem armor)) {
            return false;
        }
        return armor.getMaterial().value() != ArmorMaterialRegistry.BATTERED
                && armor.getDefense() >= ArmorMaterials.DIAMOND.value().getDefense(armor.getType());
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % PlatformHelper.getBleedingEffectInterval() == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (isProtected(entity)) {
            return false;
        }
        if (entity.level() instanceof ServerLevel level) {
            entity.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE_TYPE)), PlatformHelper.getBleedingEffectDamage() + amplifier);
        }
        return true;
    }
}
