package net.satisfy.harvestfall.core.item;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

public class RunestoneItem extends Item {
    private final ResourceKey<Enchantment> enchantment;

    public RunestoneItem(ResourceKey<Enchantment> enchantment, Properties properties) {
        super(properties.component(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
        this.enchantment = enchantment;
    }

    public ResourceKey<Enchantment> getEnchantment() {
        return enchantment;
    }

    public ItemStack create(HolderLookup.Provider registries, int level) {
        ItemStack stack = new ItemStack(this);
        registries.lookup(Registries.ENCHANTMENT)
                .flatMap(lookup -> lookup.get(enchantment))
                .ifPresent(holder -> EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(holder, level)));
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()) {
            level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(enchantment)
                    .ifPresent(holder -> EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(holder, holder.value().getMaxLevel())));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
