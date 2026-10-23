package net.satisfy.harvestfall.core.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class HarvestfallStewItem extends Item {
    public HarvestfallStewItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack remaining = super.finishUsingItem(stack, level, entity);
        ItemStack bowl = new ItemStack(ObjectRegistry.SETTLERS_BOWL.get());
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return remaining;
        }
        if (remaining.isEmpty()) {
            return bowl;
        }
        if (entity instanceof Player player && !player.getInventory().add(bowl)) {
            player.drop(bowl, false);
        }
        return remaining;
    }
}
