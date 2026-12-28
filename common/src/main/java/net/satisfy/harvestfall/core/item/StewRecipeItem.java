package net.satisfy.harvestfall.core.item;

import net.minecraft.Util;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.recipe.GrandmothersRecipeBookItem;
import net.satisfy.foundation.recipe.RecipeUnlockManager;
import net.satisfy.harvestfall.Harvestfall;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public class StewRecipeItem extends GrandmothersRecipeBookItem {
    public static final String REQUIRED_MOD = "farm_and_charm";
    private static final ResourceLocation RECIPE = Harvestfall.identifier("compat/harvestfall_stew_from_pot_cooking");
    private static final ResourceLocation POT_COOKING = ResourceLocation.fromNamespaceAndPath(REQUIRED_MOD, "pot_cooking");

    public StewRecipeItem(Properties properties) {
        super(properties.component(DataComponents.CUSTOM_DATA, CustomData.of(Util.make(new CompoundTag(), tag -> tag.putString("Recipe", RECIPE.toString())))));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
        if (player instanceof ServerPlayer serverPlayer) {
            Set<ResourceLocation> unlocked = RecipeUnlockManager.loadUnlockedRecipes(serverPlayer);
            if (unlocked.contains(RECIPE) && !unlocked.contains(POT_COOKING)) {
                RecipeUnlockManager.unlockRecipeIds(serverPlayer, List.of(POT_COOKING));
            }
        }
        return result;
    }
}
