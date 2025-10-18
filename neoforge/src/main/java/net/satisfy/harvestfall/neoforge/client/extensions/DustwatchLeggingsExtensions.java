package net.satisfy.harvestfall.neoforge.client.extensions;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.satisfy.harvestfall.core.item.DustwatchLeggingsItem;
import net.satisfy.harvestfall.core.registry.ArmorRegistry;
import org.jetbrains.annotations.NotNull;

public class DustwatchLeggingsExtensions implements IClientItemExtensions {
    @Override
    public @NotNull Model getGenericArmorModel(@NotNull LivingEntity entity, @NotNull ItemStack stack, @NotNull EquipmentSlot slot, @NotNull HumanoidModel<?> original) {
        if (slot == EquipmentSlot.LEGS && stack.getItem() instanceof DustwatchLeggingsItem dustwatchLeggingsItem) {
            return ArmorRegistry.getLeggingsModel(dustwatchLeggingsItem, original.rightLeg, original.leftLeg);
        }
        return original;
    }
}
