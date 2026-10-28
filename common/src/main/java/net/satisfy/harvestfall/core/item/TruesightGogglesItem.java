package net.satisfy.harvestfall.core.item;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.armor.TexturedArmorItem;
import net.satisfy.harvestfall.core.registry.EnchantmentRegistry;

public class TruesightGogglesItem extends TexturedArmorItem {
    private static final int NIGHT_VISION_DURATION = 260;

    public TruesightGogglesItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation texture) {
        super(material, Type.HELMET, properties.component(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY), texture);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()) {
            level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(EnchantmentRegistry.TRUESIGHT)
                    .ifPresent(holder -> EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(holder, 1)));
        }
        if (level.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living.getItemBySlot(EquipmentSlot.HEAD) != stack) {
            if (!(living.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof TruesightGogglesItem)) {
                unequip(living);
            }
        } else if (level.getGameTime() % 20 == 0) {
            living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_DURATION, 0, true, false, true));
        }
    }

    private static void unequip(LivingEntity living) {
        MobEffectInstance effect = living.getEffect(MobEffects.NIGHT_VISION);
        if (effect != null && effect.isAmbient() && !effect.isVisible() && effect.getDuration() <= NIGHT_VISION_DURATION) {
            living.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }
}
