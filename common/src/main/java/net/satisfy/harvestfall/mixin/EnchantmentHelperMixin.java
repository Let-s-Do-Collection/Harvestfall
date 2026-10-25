package net.satisfy.harvestfall.mixin;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.satisfy.harvestfall.core.item.RunestoneItem;
import net.satisfy.harvestfall.core.item.TruesightGogglesItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @Inject(method = "getComponentType", at = @At("HEAD"), cancellable = true)
    private static void harvestfall$runestoneComponent(ItemStack stack, CallbackInfoReturnable<DataComponentType<ItemEnchantments>> cir) {
        if (stack.getItem() instanceof RunestoneItem || stack.getItem() instanceof TruesightGogglesItem) {
            cir.setReturnValue(DataComponents.STORED_ENCHANTMENTS);
        }
    }
}
